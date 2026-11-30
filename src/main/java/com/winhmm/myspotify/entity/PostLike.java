package com.winhmm.myspotify.entity;

/*
    -----------------------------------------------------
    Các dòng import
    -----------------------------------------------------
    - jakarta.persistence.*: mượn tất cả annotation của JPA (@Entity, @Table, @Id, @ManyToOne...).
      (Giải thích JPA, Hibernate: xem phần import của Post.)
    - java.time.LocalDateTime: kiểu ngày giờ, dùng cho createdAt (thời điểm bấm thích).
*/
import jakarta.persistence.*;

import java.time.LocalDateTime;

/*
    =====================================================================
    POSTLIKE - ENTITY ÁNH XẠ BẢNG post_likes (MYSQL)
    =====================================================================

    Mỗi dòng của bảng = 1 người đã thích 1 bài đăng.
    - Bấm thích   = thêm 1 dòng.
    - Bỏ thích    = xóa dòng đó.
    - "Mình đã thích bài này chưa?" = kiểm tra có dòng (post_id, user_id) hay không.
      Frontend cần câu trả lời này để tô đỏ hay để trống nút tim (trường likedByMe).

    Các cột:
        id         : khóa chính, tự tăng
        post_id    : bài đăng được thích (khóa ngoại trỏ tới posts.id)
        user_id    : người thích (khóa ngoại trỏ tới users.id)
        created_at : thời điểm bấm thích

    Ví dụ bài 5 được 2 người thích:
        ┌────┬─────────┬─────────┬─────────────────────┐
        │ id │ post_id │ user_id │ created_at          │
        ├────┼─────────┼─────────┼─────────────────────┤
        │ 1  │ 5       │ 7       │ 2026-11-30 09:10:00 │  ← user 7 thích bài 5
        │ 2  │ 5       │ 12      │ 2026-11-30 09:12:00 │  ← user 12 thích bài 5
        └────┴─────────┴─────────┴─────────────────────┘
        Khi đó posts.like_count của bài 5 = 2 (2 bảng luôn được cập nhật cùng nhau trong PostService).

    Bảng tương đương trong MySQL (gần đúng):
        CREATE TABLE post_likes (
            id         BIGINT      NOT NULL AUTO_INCREMENT PRIMARY KEY,
            post_id    BIGINT      NOT NULL,
            user_id    BIGINT      NOT NULL,
            created_at DATETIME(6) NOT NULL,
            CONSTRAINT uk_post_likes_post_user UNIQUE (post_id, user_id),
            FOREIGN KEY (post_id) REFERENCES posts (id),
            FOREIGN KEY (user_id) REFERENCES users (id)
        );

    =====================================================================
    VÌ SAO KHÔNG DÙNG @ManyToMany GIỮA Post VÀ User?
    =====================================================================

    Bài đăng và người thích là quan hệ nhiều - nhiều:
    1 bài được nhiều người thích, 1 người thích nhiều bài.

    @ManyToMany chỉ tạo được bảng trung gian có đúng 2 cột (post_id, user_id).
    Ở đây cần thêm cột created_at (biết ai thích lúc nào), và cần thêm / xóa
    từng lượt thích riêng lẻ, nên viết bảng trung gian thành 1 entity riêng
    gồm 2 quan hệ @ManyToOne (giống cách làm của PlaylistSong).

        posts                 post_likes (entity này)                  users
        ┌────┐  1     nhiều   ┌─────────┬─────────┬────────────┐ nhiều    1  ┌────┐
        │ id │◄───────────────│ post_id │ user_id │ created_at │────────────►│ id │
        └────┘                └─────────┴─────────┴────────────┘             └────┘

    =====================================================================
    UNIQUE (post_id, user_id): 1 NGƯỜI CHỈ THÍCH 1 BÀI 1 LẦN
    =====================================================================

    @UniqueConstraint(name = "uk_post_likes_post_user", columnNames = {"post_id", "user_id"}):
    - UNIQUE trên cặp 2 cột cùng lúc, không phải từng cột riêng lẻ:
        (5, 7) và (5, 12): được (cùng bài, khác người).
        (5, 7) và (6, 7) : được (cùng người, khác bài).
        (5, 7) và (5, 7) : không được, MySQL báo lỗi trùng.
    - columnNames ghi tên cột trong database (post_id), không phải tên thuộc tính Java (post).
    - name: tên của ràng buộc, đặt rõ ràng để dễ nhận ra khi xem SHOW CREATE TABLE
      hoặc khi đọc thông báo lỗi.

    Có 2 lớp bảo vệ:
    - Lớp 1, PostService: kiểm tra trước "đã thích chưa", đã thích rồi thì trả 200 luôn,
      không thêm dòng, không cộng like_count.
    - Lớp 2, ràng buộc UNIQUE: người dùng bấm đúp, hoặc mạng chậm làm 2 request tới đúng cùng lúc.
      Cả 2 request đều qua lớp 1 (lúc kiểm tra thì chưa có dòng nào).
      Request thứ nhất thêm dòng thành công. Request thứ hai bị MySQL chặn
      (DataIntegrityViolationException) → không có dòng thứ hai, like_count không bị cộng 2 lần.
      Đây cũng là kiểu race condition giống phần likeCount của Post.

    Ràng buộc UNIQUE còn tự tạo 1 index bắt đầu bằng post_id
    → câu kiểm tra "user 7 đã thích bài 5 chưa" (WHERE post_id = 5 AND user_id = 7) rất nhanh.
*/
@Entity
@Table(
        name = "post_likes",
        uniqueConstraints = {
                @UniqueConstraint(name = "uk_post_likes_post_user", columnNames = {"post_id", "user_id"})
        }
)
public class PostLike {

    /*
        id: khóa chính riêng, MySQL tự tăng (giải thích @Id, @GeneratedValue: xem Post).
        Dù cặp (post_id, user_id) đã không trùng, vẫn dùng 1 cột id đơn giản làm khóa chính:
        repository chỉ cần JpaRepository<PostLike, Long>, không phải viết class khóa ghép 2 cột.
    */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /*
        Quan hệ nhiều - một: 1 bài đăng có nhiều lượt thích (nhiều dòng PostLike).
        - Cột post_id trỏ tới posts.id, bắt buộc.
        - LAZY: đọc 1 lượt thích chưa đọc kèm cả bài đăng (giải thích LAZY: xem phần artist của Post).

        Khi xóa 1 bài đăng: phải xóa các lượt thích của bài đó trước
        (postLikeRepository.deleteByPostId(postId)), rồi mới xóa bài.
        Nếu xóa bài trước, MySQL báo lỗi khóa ngoại: vẫn còn dòng post_likes trỏ tới bài đó.
        PostService sẽ làm đúng thứ tự này (bước 4).
    */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "post_id", nullable = false)
    private Post post;

    /*
        Quan hệ nhiều - một: 1 người thích được nhiều bài (nhiều dòng PostLike).
        - Cột user_id trỏ tới users.id, bắt buộc.
        - Kiểu User: mọi tài khoản (USER, ARTIST, ADMIN) đều được thích bài.
    */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    /*
        createdAt: thời điểm bấm thích.
        - updatable = false: chỉ ghi 1 lần lúc INSERT (thật ra 1 lượt thích không bao giờ bị UPDATE).
        - Hiện tại chưa API nào dùng tới, giữ lại để sau này làm "ai thích gần đây" hoặc thống kê.
    */
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    /*
        @PrePersist: Hibernate tự gọi ngay trước khi INSERT → createdAt = giờ hiện tại.
        (Giải thích chi tiết: xem phần @PrePersist của Post.)
    */
    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
    }

    /*
        =====================================================================
        2 CONSTRUCTOR, KHÔNG CÓ SETTER
        =====================================================================

        1. protected PostLike() {}: constructor rỗng cho Hibernate (giải thích: xem Post).

        2. public PostLike(Post post, User user): constructor để code dùng.
           PostService sẽ gọi:
               postLikeRepository.save(new PostLike(post, user));
           - Bắt buộc truyền đủ bài đăng và người thích.
           - Không cần truyền id (MySQL cấp) và createdAt (onCreate() gán).

        Vì sao không có setter?
        - 1 lượt thích không bao giờ bị sửa: không có chuyện "đổi lượt thích sang bài khác".
        - Thích = thêm dòng mới, bỏ thích = xóa dòng (postLikeRepository.delete...).
    */
    protected PostLike() {}

    public PostLike(Post post, User user) {
        this.post = post;
        this.user = user;
    }

    /*
        Getter: đọc dữ liệu của 1 lượt thích (giải thích getter: xem Post).
    */
    public Long getId() { return id; }
    public Post getPost() { return post; }
    public User getUser() { return user; }
    public LocalDateTime getCreatedAt() { return createdAt; }
}