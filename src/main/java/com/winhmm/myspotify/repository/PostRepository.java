package com.winhmm.myspotify.repository;

/*
    -----------------------------------------------------
    Các dòng import
    -----------------------------------------------------
    - Post          : entity bài đăng (bảng posts).
    - Page          : 1 "trang" kết quả, gồm danh sách bài của trang đó + tổng số bài, tổng số trang.
    - Pageable      : yêu cầu phân trang gửi vào: lấy trang số mấy, mỗi trang bao nhiêu bài, sắp xếp thế nào.
    - JpaRepository : interface có sẵn của Spring Data JPA, cho sẵn các hàm save, findById, delete...
    - Modifying     : annotation @Modifying, đánh dấu câu @Query có thay đổi dữ liệu (UPDATE, DELETE).
    - Query         : annotation @Query, tự viết câu truy vấn JPQL.
    - Param         : annotation @Param, nối tham số Java với chỗ :tên trong câu @Query.
    - Transactional : annotation @Transactional, chạy câu lệnh trong 1 transaction.
    - Optional      : hộp có thể chứa 1 bài hoặc rỗng (không tìm thấy), thay cho trả null.
*/
import com.winhmm.myspotify.entity.Post;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

/*
    =====================================================================
    POSTREPOSITORY - ĐỌC / GHI BẢNG posts
    =====================================================================

    Repository là gì?
    - Là lớp duy nhất nói chuyện trực tiếp với database. Service muốn đọc / ghi bài đăng
      thì gọi repository, không tự viết SQL.
    - Mình chỉ khai báo interface (danh sách hàm), Spring tự viết phần thân hàm lúc khởi động.

    extends JpaRepository<Post, Long>:
    - Post: repository này làm việc với entity Post.
    - Long: kiểu của khóa chính (id) của Post.
    - Được cho sẵn, không cần khai báo: save(post), findById(id), delete(post), count()...

    Các hàm tự viết thêm, theo từng API:
        Bảng tin (API 5)           : findVisible
        Trang 1 nghệ sĩ (API 6)    : findVisibleByArtist
        Thích / bỏ thích (API 7, 8): findVisibleById, incrementLikeCount, decrementLikeCount
        Bài của mình (API 2)       : findByArtistId
        Sửa, xóa bài mình (API 3,4): findByIdAndArtistId
        Admin xóa bài (API 9)      : findById (có sẵn)

    Có 2 cách để Spring hiểu 1 hàm cần chạy câu truy vấn nào (giải thích chi tiết: xem SongRepository):
    - Cách 1, đặt tên theo quy ước: findByIdAndArtistId → Spring đọc tên và tự tạo
      "WHERE id = ? AND artist_id = ?".
    - Cách 2, tự viết JPQL bằng @Query: dùng khi điều kiện dài, đặt tên theo quy ước sẽ quá dài.
      JPQL giống SQL nhưng viết theo tên class và tên thuộc tính Java (Post, p.artist),
      không phải tên bảng và tên cột (posts, artist_id).

    =====================================================================
    "BÀI ĐANG HIỂN THỊ" LÀ GÌ? (VISIBLE_CONDITION)
    =====================================================================

    Bài đăng không cần Admin duyệt, đăng là hiện. Chỉ ẩn khi người đăng không còn hợp lệ:
    - Tài khoản nghệ sĩ bị khóa (accountStatus khác ACTIVE) → ẩn toàn bộ bài của họ.
    - Tài khoản không còn là ARTIST (role khác ARTIST) → ẩn toàn bộ bài.
    Nghệ sĩ được mở khóa lại thì bài tự hiện lại, vì bài không bị xóa, chỉ bị lọc khi đọc.
    (Giống cách module Song lọc bài của nghệ sĩ bị khóa trong PUBLISHED_CONDITION.)

    Câu điều kiện dùng chung cho 3 câu truy vấn của người xem, nên viết thành 1 hằng số:
    sau này đổi quy tắc chỉ cần sửa 1 chỗ.
    - Biến khai báo trong interface tự động là hằng số (public static final), không cần ghi ra.
    - Ghi đầy đủ tên enum (com.winhmm.myspotify.enums.AccountStatus.ACTIVE)
      vì JPQL không đọc được các dòng import của file Java.
    - Mỗi đoạn chuỗi kết thúc bằng dấu cách, để khi ghép các từ không dính nhau
      (thiếu dấu cách → "ACTIVEAND" → lỗi cú pháp lúc khởi động app).

    p.artist.accountStatus: đi từ bài đăng (p) sang nghệ sĩ (p.artist) rồi đọc trạng thái.
    Hibernate tự hiểu cần JOIN bảng users, mình không phải viết JOIN.
*/
public interface PostRepository extends JpaRepository<Post, Long> {

    String VISIBLE_CONDITION =
            "p.artist.accountStatus = com.winhmm.myspotify.enums.AccountStatus.ACTIVE "
                    + "AND p.artist.role = com.winhmm.myspotify.enums.Role.ARTIST";

    /*
        =====================================================================
        BẢNG TIN: findVisible (API 5)
        =====================================================================

        Lấy 1 trang bài đang hiển thị của mọi nghệ sĩ.

        Câu JPQL: SELECT p FROM Post p WHERE <VISIBLE_CONDITION>
        - "p" là tên gọi tắt của Post trong câu này (giống alias trong SQL).
        - SELECT p: lấy cả object Post.
        - Không ghi ORDER BY, LIMIT: Pageable lo hết.
          PostService sẽ truyền vào: trang số page, mỗi trang size bài,
          sắp xếp createdAt giảm dần (mới nhất trước), cùng giờ thì id giảm dần.

        Trả về Page<Post> thay vì List<Post>:
        - Page có sẵn danh sách bài của trang + tổng số bài + tổng số trang.
        - Spring tự chạy thêm 1 câu COUNT để biết tổng số bài (frontend cần để biết còn trang sau không).
    */
    @Query("SELECT p FROM Post p WHERE " + VISIBLE_CONDITION)
    Page<Post> findVisible(Pageable pageable);

    /*
        =====================================================================
        TRANG 1 NGHỆ SĨ: findVisibleByArtist (API 6)
        =====================================================================

        Giống bảng tin, thêm điều kiện "chỉ bài của nghệ sĩ có id = artistId".

        :artistId trong câu JPQL là 1 chỗ trống, được điền bằng tham số Java có
        @Param("artistId"). 2 chữ "artistId" (sau dấu hai chấm và trong @Param) phải giống hệt nhau.

        Nghệ sĩ bị khóa → trang của họ trả về trang rỗng (0 bài), không báo lỗi.
    */
    @Query("SELECT p FROM Post p WHERE p.artist.id = :artistId AND " + VISIBLE_CONDITION)
    Page<Post> findVisibleByArtist(@Param("artistId") Long artistId, Pageable pageable);

    /*
        =====================================================================
        1 BÀI ĐANG HIỂN THỊ: findVisibleById (API 7, 8)
        =====================================================================

        Dùng trước khi thích / bỏ thích: chỉ cho thích bài đang hiển thị.
        Bài không tồn tại, hoặc của nghệ sĩ đang bị khóa → Optional rỗng
        → PostService báo lỗi "Post does not exist".

        Optional<Post>: hộp có thể có 1 bài hoặc rỗng.
        Service dùng .orElseThrow(...) để lấy bài ra, rỗng thì ném lỗi.
    */
    @Query("SELECT p FROM Post p WHERE p.id = :postId AND " + VISIBLE_CONDITION)
    Optional<Post> findVisibleById(@Param("postId") Long postId);

    /*
        =====================================================================
        BÀI CỦA MÌNH (NGHỆ SĨ): findByArtistId (API 2)
        =====================================================================

        Cách 1, đặt tên theo quy ước, Spring tự hiểu:
            findBy   → câu SELECT
            ArtistId → WHERE p.artist.id = ?   (đi vào thuộc tính artist, lấy id của nó)
        Không lọc theo trạng thái tài khoản: nghệ sĩ luôn xem được bài của chính mình
        (thật ra nghệ sĩ bị khóa cũng không đăng nhập được).
        Sắp xếp và phân trang: Pageable lo, giống bảng tin.
    */
    Page<Post> findByArtistId(Long artistId, Pageable pageable);

    /*
        =====================================================================
        1 BÀI CỦA ĐÚNG NGHỆ SĨ NÀY: findByIdAndArtistId (API 3, 4)
        =====================================================================

        Đặt tên theo quy ước:
            findBy Id And ArtistId → WHERE p.id = ? AND p.artist.id = ?

        Dùng khi nghệ sĩ sửa / xóa bài: tìm bài theo id, đồng thời bắt buộc phải là bài của mình.
        - Nghệ sĩ A gửi id bài của nghệ sĩ B → không tìm thấy → báo "Post does not exist".
        - Cố ý trả cùng 1 lỗi với "bài không tồn tại", để người khác không dò được
          id nào là bài có thật của người khác.
    */
    Optional<Post> findByIdAndArtistId(Long id, Long artistId);

    /*
        =====================================================================
        TĂNG / GIẢM LƯỢT THÍCH: incrementLikeCount, decrementLikeCount
        =====================================================================

        Vì sao phải là 1 câu UPDATE, không đọc lên cộng 1 rồi lưu? → xem phần likeCount của Post
        (2 người bấm cùng lúc sẽ mất 1 lượt).

        @Query("UPDATE ..."): JPQL viết được cả câu UPDATE, DELETE, không chỉ SELECT.
            p.likeCount = p.likeCount + 1: phép cộng làm ngay trong MySQL,
            MySQL tự xếp hàng các câu UPDATE trên cùng 1 dòng → không mất lượt.

        @Modifying: báo cho Spring "câu này thay đổi dữ liệu, không phải đọc".
            Thiếu @Modifying → lỗi lúc chạy: Spring tưởng đây là câu SELECT.

        @Transactional: câu thay đổi dữ liệu bắt buộc chạy trong 1 transaction.
            Hàm ở PostService gọi tới cũng sẽ có @Transactional;
            ghi thêm ở đây để hàm này tự an toàn kể cả khi được gọi từ chỗ khác.
            Nếu đã có transaction từ Service thì hàm này chạy chung transaction đó, không tạo cái mới.

        int (giá trị trả về): số dòng bị thay đổi. 1 = cập nhật được, 0 = không có bài nào có id đó.

        decrementLikeCount có thêm "AND p.likeCount > 0":
            Lớp bảo vệ để like_count không bao giờ thành số âm,
            kể cả khi có lỗi lạ làm 2 bảng posts và post_likes lệch nhau.

        Câu UPDATE viết tay không đi qua Hibernate → @PreUpdate của Post không chạy
        → updatedAt không đổi khi có người thích. Đúng ý: updatedAt chỉ đổi khi sửa nội dung.
    */
    @Modifying
    @Transactional
    @Query("UPDATE Post p SET p.likeCount = p.likeCount + 1 WHERE p.id = :postId")
    int incrementLikeCount(@Param("postId") Long postId);

    @Modifying
    @Transactional
    @Query("UPDATE Post p SET p.likeCount = p.likeCount - 1 WHERE p.id = :postId AND p.likeCount > 0")
    int decrementLikeCount(@Param("postId") Long postId);
}