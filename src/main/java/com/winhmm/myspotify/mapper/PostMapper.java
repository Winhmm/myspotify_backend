package com.winhmm.myspotify.mapper;

/*
    -----------------------------------------------------
    Các dòng import
    -----------------------------------------------------
    - PostResponse : DTO 1 bài đăng trả về frontend.
    - PageResponse : khung phân trang dùng chung (đã có sẵn ở module Song, dùng lại).
    - Post, User   : entity bài đăng và tài khoản.
    - Page         : 1 trang kết quả do repository trả về.
    - ArrayList, List, Set: danh sách, tập hợp.
*/
import com.winhmm.myspotify.dto.post.PostResponse;
import com.winhmm.myspotify.dto.song.PageResponse;
import com.winhmm.myspotify.entity.Post;
import com.winhmm.myspotify.entity.User;
import org.springframework.data.domain.Page;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

/*
    =====================================================================
    POSTMAPPER - CHUYỂN ENTITY Post SANG DTO PostResponse
    =====================================================================

    Mapper là gì?
    - 1 class chỉ làm 1 việc: đổi entity (dữ liệu đọc từ database) sang DTO (dữ liệu trả frontend).
    - Gom việc chuyển đổi về 1 chỗ: Service nào cần PostResponse cũng gọi PostMapper,
      sau này thêm 1 trường mới chỉ sửa 1 chỗ.

    Các hàm đều là static: gọi thẳng PostMapper.toPostResponse(...), không cần tạo object PostMapper.
    Class không chứa dữ liệu gì, chỉ chứa hàm, nên không cần là Spring Bean (không có @Component).

    2 hàm:
        toPostResponse(post, likedByMe)         : 1 bài → 1 PostResponse
        toPageResponse(page, likedPostIds)      : 1 trang bài → PageResponse<PostResponse>

    =====================================================================
    VÌ SAO likedByMe ĐƯỢC TRUYỀN TỪ NGOÀI VÀO?
    =====================================================================

    Cùng 1 bài, mỗi người xem thấy likedByMe khác nhau (người A đã thích, người B chưa).
    Mapper không biết ai đang xem và không được gọi repository (mapper chỉ chuyển đổi dữ liệu).
    → PostService tự tính rồi truyền vào:
        - 1 bài     : truyền thẳng true / false.
        - Cả 1 trang: truyền tập hợp id các bài người xem đã thích
                      (lấy bằng 1 câu SQL: PostLikeRepository.findLikedPostIds).

    =====================================================================
    TẢI LƯỜI (LAZY) KHI GỌI MAPPER
    =====================================================================

    post.getArtist().getArtistName() và post.getImageUrls() đều là dữ liệu LAZY:
    Hibernate chỉ đọc từ database khi gọi tới.
    Đọc được vì Spring Boot mặc định bật spring.jpa.open-in-view: phiên làm việc với database
    còn mở suốt cả request (giải thích chi tiết: xem SongMapper).
*/
public class PostMapper {

    /*
        Constructor private: không ai cần tạo object PostMapper, chỉ gọi các hàm static.
    */
    private PostMapper() {}

    /*
        =====================================================================
        1 BÀI → PostResponse
        =====================================================================

        Đọc từng trường của Post, gán vào Builder.

        - User artist = post.getArtist(): đọc nghệ sĩ 1 lần, dùng 3 lần bên dưới
          (đỡ phải gọi post.getArtist() lặp lại).
        - new ArrayList<>(post.getImageUrls()): chép danh sách ảnh sang 1 List thường.
          Danh sách gốc là của Hibernate (đang gắn với database),
          chép ra để Jackson chuyển sang JSON an toàn, không dính gì tới database nữa.
    */
    public static PostResponse toPostResponse(Post post, boolean likedByMe) {
        User artist = post.getArtist();

        return PostResponse.builder()
                .id(post.getId())
                .content(post.getContent())
                .imageUrls(new ArrayList<>(post.getImageUrls()))
                .artistId(artist.getId())
                .artistName(artist.getArtistName())
                .artistAvatarUrl(artist.getAvatarUrl())
                .likeCount(post.getLikeCount())
                .likedByMe(likedByMe)
                .createdAt(post.getCreatedAt())
                .updatedAt(post.getUpdatedAt())
                .build();
    }

    /*
        =====================================================================
        1 TRANG BÀI → PageResponse<PostResponse>
        =====================================================================

        Tham số:
        - page        : 1 trang bài đăng do repository trả về (Page<Post>).
        - likedPostIds: tập hợp id các bài trong trang mà người đang xem đã thích.
                        Ví dụ {5, 12}: bài 5 và bài 12 có likedByMe = true, các bài khác false.

        Vì sao dùng Set (tập hợp), không dùng List?
        - Hàm cần hỏi "id này có trong danh sách không?" cho từng bài: likedPostIds.contains(...).
        - Set (HashSet) trả lời câu này gần như ngay lập tức,
          List phải dò từng phần tử từ đầu tới cuối.

        Cách làm:
            List<PostResponse> content = new ArrayList<>();      → danh sách rỗng chứa DTO
            for (Post post : page.getContent())                  → duyệt từng bài trong trang
                content.add(toPostResponse(post, likedPostIds.contains(post.getId())));
                                                                 → đổi sang DTO, kèm likedByMe
            return new PageResponse<>(content, số trang, cỡ trang, tổng số bài, tổng số trang);
                → đóng gói danh sách DTO cùng 4 thông tin phân trang
                  (đúng thứ tự tham số constructor của PageResponse, xem SongMapper.toPageResponse).
    */
    public static PageResponse<PostResponse> toPageResponse(Page<Post> page, Set<Long> likedPostIds) {
        List<PostResponse> content = new ArrayList<>();
        for(Post post : page.getContent()) {
            content.add(toPostResponse(post, likedPostIds.contains(post.getId())));
        }
        return new PageResponse<>(
                content,
                page.getNumber(),
                page.getSize(),
                page.getTotalElements(),
                page.getTotalPages()
        );
    }
}