package com.winhmm.myspotify.service;

/*
    -----------------------------------------------------
    Các dòng import
    -----------------------------------------------------
    - PostResponse, PageResponse: DTO trả về frontend (PageResponse dùng chung với module Song).
    - Post, PostLike, User      : entity bài đăng, lượt thích, tài khoản.
    - AccountStatus, Role       : enum trạng thái tài khoản và vai trò (kiểm tra nghệ sĩ còn hoạt động).
    - PostMapper                : đổi Post → PostResponse.
    - PostRepository, PostLikeRepository, UserRepository: đọc / ghi database.
    - DataIntegrityViolationException: lỗi MySQL vi phạm ràng buộc (ở đây là trùng lượt thích).
    - Page, PageRequest, Pageable, Sort: phân trang và sắp xếp.
    - Service                   : annotation @Service, đánh dấu class là 1 Spring Bean tầng nghiệp vụ.
    - Transactional             : chạy nhiều câu SQL trong 1 transaction (cùng thành công hoặc cùng hoàn tác).
    - MultipartFile             : 1 file ảnh gửi lên.
    - ArrayList, HashSet, List, Set: danh sách, tập hợp.
*/
import com.winhmm.myspotify.dto.post.PostResponse;
import com.winhmm.myspotify.dto.song.PageResponse;
import com.winhmm.myspotify.entity.Post;
import com.winhmm.myspotify.entity.PostLike;
import com.winhmm.myspotify.entity.User;
import com.winhmm.myspotify.enums.AccountStatus;
import com.winhmm.myspotify.enums.Role;
import com.winhmm.myspotify.mapper.PostMapper;
import com.winhmm.myspotify.repository.PostLikeRepository;
import com.winhmm.myspotify.repository.PostRepository;
import com.winhmm.myspotify.repository.UserRepository;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/*
    =====================================================================
    POSTSERVICE - NGHIỆP VỤ BÀI ĐĂNG
    =====================================================================

    Các hàm:
        Nghệ sĩ   : createPost (API 1), getMyPosts (API 2), updatePost (API 3), deletePost (API 4)
        Người xem : getFeed (API 5), getArtistPosts (API 6), likePost (API 7), unlikePost (API 8)
        Admin     : removePostByAdmin (API 9)

    Được gọi từ 3 controller: ArtistPostController, PostController, AdminPostController.

    =====================================================================
    VÌ SAO SERVICE TRẢ THẲNG DTO (PostResponse)?
    =====================================================================

    Module Song: Service trả entity Song, Controller gọi SongMapper để đổi sang DTO.
    Bài đăng khác ở trường likedByMe ("người đang xem đã thích bài này chưa"):
    - Muốn biết phải hỏi PostLikeRepository.
    - Gọi repository là việc của Service, Controller không được tự gọi repository.
    → Service tính likedByMe rồi gọi PostMapper luôn, trả PostResponse cho Controller.

    =====================================================================
    2 LỚP KIỂM TRA Ở MỌI THAO TÁC CỦA NGHỆ SĨ
    =====================================================================

    1. getArtist(artistId): người đang đăng nhập phải là ARTIST và tài khoản đang ACTIVE.
       Controller đã có @PreAuthorize("hasRole('ARTIST')") nhưng Service vẫn tự kiểm tra lại
       (phòng thủ nhiều lớp, giải thích: xem ArtistSongService).
    2. getMyPost(artistId, postId): bài phải là của chính nghệ sĩ đó
       → nghệ sĩ không sửa / xóa được bài của người khác.

    =====================================================================
    FILE ẢNH: KHÔNG ĐỂ LẠI FILE RÁC
    =====================================================================

    Ảnh nằm trên ổ đĩa (thư mục uploads/posts), database chỉ lưu đường dẫn.
    Ổ đĩa và database không chung 1 transaction:
    - Database lỗi thì không tự xóa được file đã ghi.
    - Xóa file rồi thì không "hoàn tác" được.
    Nên:
    - Đăng bài: lưu ảnh trước, lưu database sau. Database lỗi → tự xóa các ảnh vừa lưu.
    - Xóa bài : xóa database trước, xóa ảnh sau. Database lỗi → ảnh vẫn còn nguyên, bài vẫn hiện đúng.
*/
@Service
public class PostService {

    /*
        MAX_IMAGES   : tối đa 4 ảnh mỗi bài (đã chốt).
        MAX_PAGE_SIZE: mỗi trang tối đa 50 bài, giống module Song.
        IMAGE_FOLDER : ảnh bài đăng lưu ở uploads/posts/ (ảnh bìa bài hát ở uploads/songs/covers/).

        private static final = hằng số của class: không đổi, dùng chung, đặt tên viết hoa.
    */
    private static final int MAX_IMAGES = 4;
    private static final int MAX_PAGE_SIZE = 50;
    private static final String IMAGE_FOLDER = "posts";

    /*
        Các phụ thuộc (dependency), Spring tự truyền vào qua constructor (constructor injection):
        - postRepository, postLikeRepository: đọc / ghi bài đăng và lượt thích.
        - userRepository: đọc tài khoản.
        - fileStorageService: lưu / xóa file ảnh (dùng chung với module Song).
        final: gán 1 lần trong constructor, sau đó không đổi được.
    */
    private final PostRepository postRepository;
    private final PostLikeRepository postLikeRepository;
    private final UserRepository userRepository;
    private final FileStorageService fileStorageService;

    public PostService(PostRepository postRepository,
                       PostLikeRepository postLikeRepository,
                       UserRepository userRepository,
                       FileStorageService fileStorageService) {
        this.postRepository = postRepository;
        this.postLikeRepository = postLikeRepository;
        this.userRepository = userRepository;
        this.fileStorageService = fileStorageService;
    }

    /*
        =====================================================================
        API 1: ĐĂNG BÀI (NGHỆ SĨ)
        =====================================================================

        Các bước:
        1. Kiểm tra nghệ sĩ đang hoạt động.
        2. Bỏ các "file rỗng" (Postman có dòng images nhưng chưa chọn file), kiểm tra tối đa 4 ảnh.
        3. Lưu từng ảnh xuống ổ đĩa, ghi nhớ đường dẫn.
        4. Tạo Post và lưu vào database (Hibernate tự lưu luôn các dòng post_images).
        5. Bất kỳ lỗi nào ở bước 3, 4 (ảnh sai định dạng, ảnh quá 2MB, database lỗi...)
           → xóa các ảnh đã lưu ở bước 3, rồi ném lỗi tiếp ra ngoài.
        6. Trả về PostResponse. likedByMe = false vì bài vừa đăng chưa ai thích.

        Vì sao kiểm tra 4 ảnh ở cả DTO lẫn đây?
        - DTO (@Size(max = 4)) đếm cả file rỗng, Service đếm file thật sau khi lọc.
        - Service tự giữ quy tắc của mình, kể cả khi được gọi từ chỗ khác ngoài Controller.

        content.trim(): bỏ dấu cách, xuống dòng thừa ở đầu và cuối nội dung.

        Không có @Transactional: chỉ có 1 câu save (Hibernate tự gói INSERT posts và INSERT post_images
        vào 1 transaction của chính hàm save).
    */
    public PostResponse createPost(Long artistId, String content, List<MultipartFile> images) {
        User artist = getArtist(artistId);

        List<MultipartFile> realImages = new ArrayList<>();
        if(images != null) {
            for(MultipartFile image : images) {
                if(image != null && !image.isEmpty()) {
                    realImages.add(image);
                }
            }
        }
        if(realImages.size() > MAX_IMAGES) {
            throw new IllegalArgumentException("Maximum " + MAX_IMAGES + " images");
        }

        List<String> savedUrls = new ArrayList<>();
        try {
            for(MultipartFile image : realImages) {
                savedUrls.add(fileStorageService.saveImage(image, IMAGE_FOLDER));
            }
            Post post = postRepository.save(new Post(artist, content.trim(), savedUrls));
            return PostMapper.toPostResponse(post, false);
        } catch(RuntimeException e) {
            /*
                Dọn các ảnh đã lưu trước khi lỗi xảy ra.
                Ví dụ: ảnh 1, 2 lưu xong, ảnh 3 quá 2MB → xóa ảnh 1, 2, báo lỗi của ảnh 3.
                throw e: ném lại đúng lỗi ban đầu → GlobalExceptionHandler trả message gốc cho frontend.
            */
            for(String url : savedUrls) {
                fileStorageService.delete(url);
            }
            throw e;
        }
    }

    /*
        =====================================================================
        API 2: BÀI CỦA MÌNH (NGHỆ SĨ)
        =====================================================================

        Lấy 1 trang bài của chính nghệ sĩ, mới nhất trước.
        likedByMe vẫn tính bình thường (nghệ sĩ có thể tự thích bài của mình).
    */
    public PageResponse<PostResponse> getMyPosts(Long artistId, int page, int size) {
        getArtist(artistId);
        Page<Post> posts = postRepository.findByArtistId(artistId, pageable(page, size));
        return PostMapper.toPageResponse(posts, likedPostIds(artistId, posts));
    }

    /*
        =====================================================================
        API 3: SỬA NỘI DUNG (NGHỆ SĨ)
        =====================================================================

        Chỉ sửa chữ, không sửa ảnh (đã chốt).
        save(post) → Hibernate chạy UPDATE posts SET content = ?, updated_at = ? WHERE id = ?
        (updated_at do @PreUpdate của Post tự gán).

        likedByMe: hỏi xem chính nghệ sĩ này đã thích bài của mình chưa.
    */
    public PostResponse updatePost(Long artistId, Long postId, String content) {
        getArtist(artistId);
        Post post = getMyPost(artistId, postId);

        post.setContent(content.trim());
        Post saved = postRepository.save(post);

        boolean likedByMe = postLikeRepository.existsByPostIdAndUserId(postId, artistId);
        return PostMapper.toPostResponse(saved, likedByMe);
    }

    /*
        =====================================================================
        API 4: XÓA BÀI CỦA MÌNH (NGHỆ SĨ)
        =====================================================================

        Xóa hẳn (không xóa mềm, đã chốt). Phần xóa dùng chung với Admin: hàm removePost bên dưới.
        @Transactional: xóa lượt thích và xóa bài chạy chung 1 transaction (xem removePost).
    */
    @Transactional
    public void deletePost(Long artistId, Long postId) {
        getArtist(artistId);
        Post post = getMyPost(artistId, postId);
        removePost(post);
    }

    /*
        =====================================================================
        API 5: BẢNG TIN (NGƯỜI XEM)
        =====================================================================

        Lấy 1 trang bài đang hiển thị của mọi nghệ sĩ, mới nhất trước.
        userId: người đang xem, dùng để tính likedByMe cho từng bài.

        Ai xem cũng được (USER, ARTIST, ADMIN), chỉ cần đã đăng nhập.
        Bài của nghệ sĩ bị khóa tự bị lọc bỏ (VISIBLE_CONDITION trong PostRepository).
    */
    public PageResponse<PostResponse> getFeed(Long userId, int page, int size) {
        Page<Post> posts = postRepository.findVisible(pageable(page, size));
        return PostMapper.toPageResponse(posts, likedPostIds(userId, posts));
    }

    /*
        =====================================================================
        API 6: BÀI CỦA 1 NGHỆ SĨ (NGƯỜI XEM)
        =====================================================================

        Giống bảng tin, chỉ lấy bài của 1 nghệ sĩ.
        artistId không tồn tại, không phải nghệ sĩ, hoặc đang bị khóa
        → trang rỗng (content: []), không báo lỗi.
        Frontend dùng chung với trang nghệ sĩ của module Song (GET /api/songs/artists/{artistId}):
        API đó đã báo lỗi nếu nghệ sĩ không tồn tại, nên ở đây không cần báo lại.
    */
    public PageResponse<PostResponse> getArtistPosts(Long userId, Long artistId, int page, int size) {
        Page<Post> posts = postRepository.findVisibleByArtist(artistId, pageable(page, size));
        return PostMapper.toPageResponse(posts, likedPostIds(userId, posts));
    }

    /*
        =====================================================================
        API 7: THÍCH 1 BÀI (NGƯỜI XEM)
        =====================================================================

        Các bước:
        1. Lấy người đang xem.
        2. Bài phải đang hiển thị. Không thì "Post does not exist".
        3. Đã thích rồi → dừng luôn, không làm gì (bấm thích lần 2 không phải lỗi, vẫn trả 200).
        4. Thêm 1 dòng vào post_likes.
           Nếu 2 request thích tới cùng lúc (bấm đúp), cả 2 đều qua bước 3,
           request thứ hai bị ràng buộc UNIQUE (post_id, user_id) chặn
           → DataIntegrityViolationException → coi như đã thích rồi, dừng, không cộng thêm.
        5. Cộng like_count lên 1 bằng 1 câu UPDATE (không bị mất lượt khi nhiều người bấm cùng lúc).

        Vì sao hàm này cố ý không có @Transactional?
        - Trong 1 transaction, nếu MySQL báo lỗi trùng ở bước 4 thì cả transaction bị đánh dấu
          "phải hoàn tác". Bắt lỗi bằng catch cũng không cứu được: cuối hàm Spring vẫn hoàn tác
          và ném lỗi khác (UnexpectedRollbackException) → frontend nhận 500.
        - Không có @Transactional ở đây: save (bước 4) và incrementLikeCount (bước 5)
          mỗi câu tự chạy trong transaction riêng của nó, lỗi trùng ở bước 4 bắt được bình thường.
        - Đổi lại: nếu bước 4 thành công mà bước 5 lỗi (rất hiếm, ví dụ mất kết nối database đúng lúc đó)
          thì like_count bị thiếu 1. Chấp nhận được với 1 con số hiển thị.

        Trả về void: Controller trả { "message": "Post liked" }.
        Frontend tự cộng 1 vào số lượt thích đang hiện và tô đỏ nút tim,
        không cần chờ server trả lại cả bài đăng.
    */
    public void likePost(Long userId, Long postId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("User does not exist"));
        Post post = postRepository.findVisibleById(postId)
                .orElseThrow(() -> new IllegalArgumentException("Post does not exist"));

        if(postLikeRepository.existsByPostIdAndUserId(postId, userId)) {
            return;
        }

        try {
            postLikeRepository.save(new PostLike(post, user));
        } catch(DataIntegrityViolationException e) {
            return;
        }

        postRepository.incrementLikeCount(postId);
    }

    /*
        =====================================================================
        API 8: BỎ THÍCH 1 BÀI (NGƯỜI XEM)
        =====================================================================

        Các bước:
        1. Bài phải đang hiển thị. Không thì "Post does not exist".
        2. Xóa dòng (bài này, người này) trong post_likes, xem xóa được mấy dòng:
           - 1 dòng → đúng là vừa bỏ thích → trừ like_count đi 1.
           - 0 dòng → người này vốn chưa thích → không trừ, vẫn trả 200.
           2 request bỏ thích tới cùng lúc: MySQL chỉ cho 1 request xóa được dòng đó,
           request kia xóa được 0 dòng → like_count chỉ bị trừ đúng 1 lần.

        Không có @Transactional, lý do giống likePost:
        2 câu (DELETE và UPDATE) mỗi câu tự chạy transaction riêng ở repository.
    */
    public void unlikePost(Long userId, Long postId) {
        postRepository.findVisibleById(postId)
                .orElseThrow(() -> new IllegalArgumentException("Post does not exist"));

        int deleted = postLikeRepository.deleteByPostIdAndUser(postId, userId);
        if(deleted > 0) {
            postRepository.decrementLikeCount(postId);
        }
    }

    /*
        =====================================================================
        API 9: ADMIN XÓA BÀI VI PHẠM
        =====================================================================

        Admin xóa được bài của bất kỳ nghệ sĩ nào, kể cả bài của nghệ sĩ đang bị khóa
        → dùng findById (có sẵn), không dùng findVisibleById.
        Xóa hẳn giống nghệ sĩ tự xóa (dùng chung removePost), không lưu lý do (đã chốt).
    */
    @Transactional
    public void removePostByAdmin(Long postId) {
        Post post = postRepository.findById(postId)
                .orElseThrow(() -> new IllegalArgumentException("Post does not exist"));
        removePost(post);
    }

    /*
        =====================================================================
        HÀM HỖ TRỢ: XÓA 1 BÀI (DÙNG CHUNG CHO NGHỆ SĨ VÀ ADMIN)
        =====================================================================

        Thứ tự bắt buộc:
        1. Xóa hết lượt thích của bài (post_likes trỏ tới posts bằng khóa ngoại,
           còn dòng nào trỏ tới thì MySQL không cho xóa bài).
        2. Xóa bài. Hibernate tự xóa các dòng post_images trước, rồi mới xóa dòng posts.
        3. flush(): ép Hibernate chạy ngay các câu DELETE xuống MySQL.
           Bình thường Hibernate gom câu lệnh lại, cuối hàm mới chạy.
           Chạy ngay ở đây để nếu MySQL báo lỗi thì lỗi xảy ra trước bước 4,
           ảnh trên ổ đĩa chưa bị xóa.
        4. Xóa file ảnh trên ổ đĩa (database đã xóa thành công).

        List<String> imageUrls = new ArrayList<>(post.getImageUrls()):
        chép danh sách ảnh ra trước khi xóa bài, vì sau khi xóa thì danh sách gốc không dùng được nữa.

        Hàm gọi tới (deletePost, removePostByAdmin) có @Transactional,
        nên bước 1, 2 chạy chung 1 transaction: cùng thành công hoặc cùng hoàn tác.
    */
    private void removePost(Post post) {
        List<String> imageUrls = new ArrayList<>(post.getImageUrls());

        postLikeRepository.deleteAllByPostId(post.getId());
        postRepository.delete(post);
        postRepository.flush();

        for(String url : imageUrls) {
            fileStorageService.delete(url);
        }
    }

    /*
        =====================================================================
        HÀM HỖ TRỢ: KIỂM TRA NGHỆ SĨ ĐANG HOẠT ĐỘNG
        =====================================================================

        - Không tìm thấy tài khoản → "User does not exist".
        - Không phải ARTIST, hoặc tài khoản không ACTIVE → "Only active artists can manage posts".
        Trả về User để hàm gọi dùng luôn (createPost cần User để gán người đăng).
    */
    private User getArtist(Long artistId) {
        User artist = userRepository.findById(artistId)
                .orElseThrow(() -> new IllegalArgumentException("User does not exist"));

        if(artist.getRole() != Role.ARTIST || artist.getAccountStatus() != AccountStatus.ACTIVE) {
            throw new IllegalArgumentException("Only active artists can manage posts");
        }
        return artist;
    }

    /*
        =====================================================================
        HÀM HỖ TRỢ: LẤY 1 BÀI CỦA CHÍNH NGHỆ SĨ
        =====================================================================

        Bài không tồn tại, hoặc là bài của người khác → cùng 1 lỗi "Post does not exist"
        (không cho người khác dò được id nào là bài có thật, xem findByIdAndArtistId).
    */
    private Post getMyPost(Long artistId, Long postId) {
        return postRepository.findByIdAndArtistId(postId, artistId)
                .orElseThrow(() -> new IllegalArgumentException("Post does not exist"));
    }

    /*
        =====================================================================
        HÀM HỖ TRỢ: TẠO YÊU CẦU PHÂN TRANG
        =====================================================================

        - page < 0 → 0; size ngoài khoảng 1 – 50 → tự chỉnh lại (giống module Song).
        - Sắp xếp createdAt giảm dần (mới nhất trước).
          2 bài đăng cùng 1 thời điểm thì xếp tiếp theo id giảm dần,
          để thứ tự luôn cố định, chuyển trang không bị lặp hay sót bài.

        Sort.by(Sort.Order.desc("createdAt"), Sort.Order.desc("id")):
        ghi tên thuộc tính Java (createdAt), không phải tên cột (created_at).
    */
    private Pageable pageable(int page, int size) {
        int safePage = Math.max(page, 0);
        int safeSize = Math.min(Math.max(size, 1), MAX_PAGE_SIZE);
        return PageRequest.of(safePage, safeSize,
                Sort.by(Sort.Order.desc("createdAt"), Sort.Order.desc("id")));
    }

    /*
        =====================================================================
        HÀM HỖ TRỢ: NGƯỜI XEM ĐÃ THÍCH NHỮNG BÀI NÀO TRONG TRANG NÀY?
        =====================================================================

        1. Gom id các bài trong trang.
        2. Trang rỗng → trả tập rỗng luôn, không hỏi database
           (câu "IN ()" với danh sách rỗng có thể gây lỗi ở 1 số database).
        3. Hỏi 1 câu SQL cho cả trang (PostLikeRepository.findLikedPostIds).
        4. Bỏ kết quả vào HashSet để PostMapper tra "id này có trong tập không" thật nhanh.

        Dùng chung cho bài của mình (API 2), bảng tin (API 5) và trang nghệ sĩ (API 6).
    */
    private Set<Long> likedPostIds(Long userId, Page<Post> posts) {
        List<Long> postIds = new ArrayList<>();
        for(Post post : posts.getContent()) {
            postIds.add(post.getId());
        }
        if(postIds.isEmpty()) {
            return new HashSet<>();
        }
        return new HashSet<>(postLikeRepository.findLikedPostIds(userId, postIds));
    }
}