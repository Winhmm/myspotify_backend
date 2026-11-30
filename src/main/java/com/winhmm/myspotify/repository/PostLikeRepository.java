package com.winhmm.myspotify.repository;

/*
    -----------------------------------------------------
    Các dòng import
    -----------------------------------------------------
    - PostLike      : entity lượt thích (bảng post_likes).
    - JpaRepository : cho sẵn save, findById, delete...
    - Modifying, Query, Param, Transactional: giống PostRepository.
    - Collection    : kiểu "tập hợp" chung (List, Set đều là Collection), dùng cho danh sách id bài.
    - List          : danh sách kết quả trả về.
*/
import com.winhmm.myspotify.entity.PostLike;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collection;
import java.util.List;

/*
    =====================================================================
    POSTLIKEREPOSITORY - ĐỌC / GHI BẢNG post_likes
    =====================================================================

    Các hàm tự viết thêm, theo từng việc:
        Đã thích chưa (khi bấm thích)       : existsByPostIdAndUserId
        Bỏ thích                            : deleteByPostIdAndUser
        Tô tim cho cả 1 trang bảng tin      : findLikedPostIds
        Xóa bài → xóa hết lượt thích của nó : deleteAllByPostId

    Thêm 1 lượt thích dùng save(new PostLike(post, user)) có sẵn của JpaRepository.
*/
public interface PostLikeRepository extends JpaRepository<PostLike, Long> {

    /*
        =====================================================================
        ĐÃ THÍCH CHƯA: existsByPostIdAndUserId
        =====================================================================

        Đặt tên theo quy ước:
            existsBy           → Spring tạo câu kiểm tra "có dòng nào thỏa không", trả true / false
            PostId And UserId  → WHERE post_id = ? AND user_id = ?

        Dùng khi bấm thích (API 7): đã thích rồi thì không thêm dòng, không cộng like_count,
        vẫn trả 200 (bấm thích lần 2 không phải lỗi).

        Chạy rất nhanh nhờ index của ràng buộc UNIQUE (post_id, user_id) (xem PostLike).
    */
    boolean existsByPostIdAndUserId(Long postId, Long userId);

    /*
        =====================================================================
        BỎ THÍCH: deleteByPostIdAndUser
        =====================================================================

        Câu DELETE viết bằng JPQL: xóa đúng dòng (bài này, người này).

        int (giá trị trả về): số dòng đã xóa. PostService dùng con số này để quyết định:
        - 1 → đúng là vừa bỏ thích → giảm like_count đi 1.
        - 0 → người này vốn chưa thích bài này → không giảm like_count, vẫn trả 200.

        Vì sao không kiểm tra existsBy... trước rồi mới xóa?
        - 2 request bỏ thích tới cùng lúc: cả 2 đều thấy "đã thích", cả 2 đều giảm like_count
          → giảm 2 lần cho 1 lượt thích (race condition).
        - Xóa trước, xem số dòng xóa được sau: MySQL đảm bảo chỉ 1 request xóa được dòng đó (trả 1),
          request kia trả 0 → like_count chỉ giảm đúng 1 lần.

        @Modifying, @Transactional: giải thích ở incrementLikeCount của PostRepository.
    */
    @Modifying
    @Transactional
    @Query("DELETE FROM PostLike pl WHERE pl.post.id = :postId AND pl.user.id = :userId")
    int deleteByPostIdAndUser(@Param("postId") Long postId, @Param("userId") Long userId);

    /*
        =====================================================================
        TÔ TIM CHO CẢ 1 TRANG: findLikedPostIds
        =====================================================================

        Mỗi bài trả về cho frontend có trường likedByMe (người đang xem đã thích bài này chưa),
        để biết nút tim tô đỏ hay để trống.

        Cách chậm: với mỗi bài trong trang gọi existsByPostIdAndUserId → 20 bài = 20 câu SQL.
        Cách nhanh (hàm này): hỏi 1 lần cho cả trang:
            "Trong các bài 5, 6, 9, 12..., người 7 đã thích những bài nào?"
            → trả về [5, 12] → bài 5 và 12 có likedByMe = true, còn lại false.

        SELECT pl.post.id: chỉ lấy id bài (kiểu Long), không lấy cả object PostLike.
        pl.post.id IN :postIds: post_id nằm trong danh sách truyền vào.
            Collection<Long>: truyền List hay Set đều được.

        Lưu ý: danh sách postIds rỗng thì Service không gọi hàm này
        (trang rỗng thì không cần hỏi gì cả).
    */
    @Query("SELECT pl.post.id FROM PostLike pl WHERE pl.user.id = :userId AND pl.post.id IN :postIds")
    List<Long> findLikedPostIds(@Param("userId") Long userId, @Param("postIds") Collection<Long> postIds);

    /*
        =====================================================================
        XÓA HẾT LƯỢT THÍCH CỦA 1 BÀI: deleteAllByPostId
        =====================================================================

        Dùng khi nghệ sĩ xóa bài (API 4) hoặc Admin xóa bài (API 9).
        Phải chạy hàm này trước khi xóa bài, vì cột post_id là khóa ngoại:
        còn dòng post_likes trỏ tới bài thì MySQL không cho xóa bài.

        Viết 1 câu DELETE thay vì đọc từng lượt thích lên rồi xóa từng cái:
        bài có 500 lượt thích vẫn chỉ chạy 1 câu SQL.

        int: số lượt thích đã xóa (không dùng tới, chỉ để biết khi cần debug).
        Không có @Transactional: hàm xóa bài trong PostService đã có sẵn @Transactional,
        hàm này chạy chung transaction đó. Nhờ vậy xóa lượt thích và xóa bài
        thành công cùng nhau, hoặc lỗi thì cùng hoàn tác.
    */
    @Modifying
    @Query("DELETE FROM PostLike pl WHERE pl.post.id = :postId")
    int deleteAllByPostId(@Param("postId") Long postId);
}