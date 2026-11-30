package com.winhmm.myspotify.entity;

/*
    -----------------------------------------------------
    Các dòng import
    -----------------------------------------------------
    import = "mượn" class / annotation từ thư viện khác để dùng trong file này.

    - jakarta.persistence.*:
        Dấu * nghĩa là mượn tất cả mọi thứ trong package jakarta.persistence.
        Đây là bộ annotation của JPA (Java Persistence API): @Entity, @Table, @Id, @Column,
        @ManyToOne, @ElementCollection... JPA là bộ quy tắc chung để ánh xạ class Java
        sang bảng trong database. Hibernate là thư viện làm theo bộ quy tắc đó
        (Spring Boot dùng Hibernate bên dưới).

    - java.time.LocalDateTime:
        Kiểu ngày giờ của Java (ví dụ 2026-11-30T09:15:30), không kèm múi giờ.
        Dùng cho createdAt (lúc đăng) và updatedAt (lúc sửa gần nhất).

    - java.util.ArrayList, java.util.List:
        List là "danh sách" (kiểu khai báo chung), ArrayList là 1 cách cài đặt cụ thể của List.
        Dùng cho danh sách đường dẫn ảnh của bài đăng (0 đến 4 ảnh).
*/
import jakarta.persistence.*;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/*
    =====================================================================
    POST - ENTITY ÁNH XẠ BẢNG posts (MYSQL)
    =====================================================================

    Entity là gì?
    - Là 1 class Java đại diện cho 1 bảng trong database.
    - Mỗi object Post = 1 dòng trong bảng posts.
    - Mỗi thuộc tính (field) có @Column = 1 cột trong bảng.
    → Mình làm việc với object Java (post.getContent()), Hibernate tự đổi thành câu SQL
      (SELECT, INSERT, UPDATE, DELETE) để đọc / ghi database.

    Mỗi dòng của bảng posts = 1 bài đăng của nghệ sĩ, giống 1 bài đăng Facebook:
    - Có nội dung chữ (bắt buộc).
    - Có thể kèm 0 đến 4 ảnh.
    - Người nghe chỉ được thích (không có bình luận, không có chia sẻ).
    - Đăng là hiện ngay, không cần Admin duyệt.
    - Nghệ sĩ chỉ được sửa chữ, không sửa ảnh. Muốn đổi ảnh thì xóa bài rồi đăng lại.
    - Admin được xóa bài vi phạm.

    Các cột của bảng posts:
        id         : khóa chính, tự tăng (1, 2, 3...)
        artist_id  : nghệ sĩ đăng bài (khóa ngoại trỏ tới users.id)
        content    : nội dung chữ, tối đa 2000 ký tự (giới hạn này kiểm tra ở DTO)
        like_count : số lượt thích, mặc định 0
        created_at : thời điểm đăng
        updated_at : thời điểm sửa nội dung gần nhất

    Ảnh không nằm trong bảng posts mà ở bảng riêng post_images (xem phần imageUrls bên dưới).

    Ví dụ dữ liệu:
        ┌────┬───────────┬──────────────────────────┬────────────┬─────────────────────┬─────────────────────┐
        │ id │ artist_id │ content                  │ like_count │ created_at          │ updated_at          │
        ├────┼───────────┼──────────────────────────┼────────────┼─────────────────────┼─────────────────────┤
        │ 5  │ 3         │ Tối nay mình ra bài mới! │ 12         │ 2026-11-30 09:00:00 │ 2026-11-30 09:00:00 │
        │ 6  │ 8         │ Cảm ơn mọi người ...     │ 0          │ 2026-11-30 10:30:00 │ 2026-11-30 10:45:00 │
        └────┴───────────┴──────────────────────────┴────────────┴─────────────────────┴─────────────────────┘
        (Bài 6 đã được sửa nội dung lúc 10:45, nên updated_at khác created_at.)

    Bảng tương đương trong MySQL (gần đúng, Hibernate tự tạo khi chạy local với ddl-auto=update):
        CREATE TABLE posts (
            id          BIGINT      NOT NULL AUTO_INCREMENT PRIMARY KEY,
            artist_id   BIGINT      NOT NULL,
            content     TEXT        NOT NULL,
            like_count  INT         NOT NULL,
            created_at  DATETIME(6) NOT NULL,
            updated_at  DATETIME(6) NOT NULL,
            INDEX idx_posts_created_at (created_at),
            FOREIGN KEY (artist_id) REFERENCES users (id)
        );

    =====================================================================
    @Entity VÀ @Table
    =====================================================================

    @Entity:
    - Báo cho Hibernate: "class này là 1 entity, hãy ánh xạ nó với 1 bảng".
    - Thiếu @Entity thì Hibernate coi đây là class bình thường, không tạo bảng,
      và PostRepository sẽ báo lỗi "Not a managed type".

    @Table(name = "posts", indexes = { ... }):
    - name = "posts": tên bảng trong MySQL.
      Nếu không ghi, Hibernate tự đặt tên theo tên class (post), không khớp quy ước
      đặt tên bảng số nhiều của dự án (users, songs, playlists).
    - indexes = { ... }: danh sách index của bảng. Dấu { } là mảng, ở đây chỉ có 1 index.

    =====================================================================
    INDEX TRÊN created_at: VÌ SAO CẦN?
    =====================================================================

    Index giống mục lục ở cuối quyển sách: muốn tìm chữ "Redis", mình tra mục lục
    ra ngay số trang, không phải lật từng trang từ đầu.

    Bảng tin luôn lấy bài mới nhất trước:
        SELECT ... FROM posts ORDER BY created_at DESC LIMIT 20
    - Không có index: MySQL phải đọc hết cả bảng, sắp xếp lại theo created_at, rồi mới lấy 20 dòng.
      1000 bài thì sắp xếp 1000 bài, mỗi lần có người mở bảng tin.
    - Có index trên created_at: các dòng đã được xếp sẵn theo thời gian trong index,
      MySQL chỉ cần đọc 20 dòng cuối của index là xong.

    @Index(name = "idx_posts_created_at", columnList = "created_at"):
    - name: tên của index (đặt rõ ràng để dễ nhận ra khi xem SHOW CREATE TABLE).
    - columnList: tên cột trong database (created_at, có dấu gạch dưới),
      không phải tên thuộc tính Java (createdAt). Ghi sai tên là Hibernate báo lỗi lúc khởi động.

    Không cần tự tạo index cho artist_id: MySQL tự tạo index cho mọi cột khóa ngoại.
    Nên câu "lấy bài của 1 nghệ sĩ" (WHERE artist_id = ?) đã nhanh sẵn.
*/
@Entity
@Table(
        name = "posts",
        indexes = {
                @Index(name = "idx_posts_created_at", columnList = "created_at")
        }
)
public class Post {

    /*
        =====================================================================
        KHÓA CHÍNH: id
        =====================================================================

        @Id:
        - Đánh dấu thuộc tính này là khóa chính (primary key) của bảng.
        - Khóa chính = cột dùng để phân biệt các dòng với nhau, không bao giờ trùng.
        - Mỗi entity bắt buộc có đúng 1 @Id.

        @GeneratedValue(strategy = GenerationType.IDENTITY):
        - Báo cho Hibernate: "đừng tự nghĩ ra id, để MySQL tự tăng (AUTO_INCREMENT)".
        - Lúc tạo bài mới, id đang là null. Sau khi postRepository.save(post),
          MySQL cấp id (ví dụ 5) và Hibernate gán ngược lại vào object → post.getId() ra 5.

        Long (chữ L viết hoa, không phải long):
        - Long là kiểu object, có thể null. long là kiểu nguyên thủy, không null được.
        - Cần null để biểu diễn "bài chưa được lưu, chưa có id".
    */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /*
        =====================================================================
        NGHỆ SĨ ĐĂNG BÀI: artist (QUAN HỆ NHIỀU - MỘT)
        =====================================================================

        @ManyToOne: quan hệ nhiều - một.
        - "Nhiều" bài đăng thuộc về "một" nghệ sĩ.
        - Trong bảng posts chỉ lưu con số artist_id, nhưng trong Java mình có hẳn
          object User (post.getArtist().getArtistName()), Hibernate tự đọc giúp.

        fetch = FetchType.LAZY (tải lười):
        - Đọc 1 bài đăng từ database thì chưa đọc thông tin nghệ sĩ ngay.
        - Chỉ khi code gọi post.getArtist().getArtistName(), Hibernate mới chạy thêm
          1 câu SELECT để đọc nghệ sĩ.
        - Ngược lại là EAGER (tải ngay): đọc bài đăng là đọc luôn nghệ sĩ, kể cả khi không cần.
        - Mặc định của @ManyToOne là EAGER, nên phải tự ghi LAZY.
          Dự án thống nhất mọi quan hệ đều LAZY (giống Song, Playlist) để không đọc thừa dữ liệu.

        @JoinColumn(name = "artist_id", nullable = false):
        - name = "artist_id": tên cột khóa ngoại trong bảng posts.
          Khóa ngoại = cột trỏ tới khóa chính của bảng khác (ở đây là users.id).
          MySQL đảm bảo artist_id luôn là id của 1 user có thật.
        - nullable = false: cột này không được để trống (bài nào cũng phải có người đăng).

        Vì sao kiểu là User mà không phải 1 entity Artist riêng?
        - Trong dự án, nghệ sĩ cũng là 1 dòng trong bảng users, chỉ khác role = ARTIST.
          PostService sẽ kiểm tra role trước khi cho đăng bài.
    */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "artist_id", nullable = false)
    private User artist;

    /*
        =====================================================================
        NỘI DUNG CHỮ: content
        =====================================================================

        @Column: cấu hình cột tương ứng trong bảng.
        - name = "content": tên cột.
        - nullable = false: không được trống. Bài đăng nào cũng phải có chữ
          (kiểm tra thêm ở DTO bằng @NotBlank để báo lỗi rõ ràng cho người dùng).
        - columnDefinition = "TEXT": tạo cột kiểu TEXT trong MySQL.

        Vì sao cần TEXT?
        - Nếu không ghi columnDefinition, Hibernate tạo cột VARCHAR(255): chỉ chứa 255 ký tự.
          Bài đăng dài 2000 ký tự sẽ bị MySQL báo lỗi "Data too long for column 'content'".
        - TEXT chứa được tới khoảng 65.000 byte, thừa đủ cho 2000 ký tự tiếng Việt.

        Giới hạn 2000 ký tự không ghi ở đây mà ở DTO (@Size(max = 2000)):
        - Kiểm tra ở DTO thì người dùng nhận lỗi 400 với message dễ hiểu,
          trước khi dữ liệu kịp tới database.
    */
    @Column(name = "content", nullable = false, columnDefinition = "TEXT")
    private String content;

    /*
        =====================================================================
        DANH SÁCH ẢNH: imageUrls (@ElementCollection)
        =====================================================================

        Vấn đề:
        - 1 bài có 0 đến 4 ảnh.
        - 1 ô trong MySQL chỉ chứa được 1 giá trị, không chứa được cả 1 danh sách.
        → Phải tách ảnh ra 1 bảng riêng: post_images, mỗi dòng = 1 ảnh của 1 bài.

        Bảng post_images (Hibernate tự tạo):
            ┌─────────┬──────────┬────────────────────────────┐
            │ post_id │ position │ image_url                  │
            ├─────────┼──────────┼────────────────────────────┤
            │ 5       │ 0        │ /uploads/posts/a1b2....jpg │  ← ảnh thứ 1 của bài 5
            │ 5       │ 1        │ /uploads/posts/c3d4....png │  ← ảnh thứ 2 của bài 5
            │ 6       │ 0        │ /uploads/posts/e5f6....jpg │  ← ảnh duy nhất của bài 6
            └─────────┴──────────┴────────────────────────────┘
            (Bài không có ảnh thì không có dòng nào trong bảng này.)

        @ElementCollection: "danh sách này là của riêng Post, hãy tự lưu vào 1 bảng phụ".
        - Mình không cần viết entity PostImage hay PostImageRepository.
        - Lưu bài mới (postRepository.save(post)) → Hibernate tự INSERT các dòng ảnh.
        - Xóa bài (postRepository.delete(post)) → Hibernate tự DELETE các dòng ảnh trước,
          rồi mới xóa bài (đúng thứ tự, không bị lỗi khóa ngoại).
        - Đọc post.getImageUrls() → Hibernate tự SELECT các dòng ảnh của bài đó.

        Khi nào dùng @ElementCollection, khi nào phải viết entity riêng như PlaylistSong?
        - Mỗi phần tử chỉ là 1 giá trị đơn giản (1 chuỗi đường dẫn) → @ElementCollection.
        - Mỗi phần tử có quan hệ với entity khác (PlaylistSong trỏ tới Song),
          hoặc cần truy vấn riêng phần tử đó → entity riêng.

        @CollectionTable(name = "post_images", joinColumns = @JoinColumn(name = "post_id")):
        - name = "post_images": tên bảng phụ.
        - joinColumns = @JoinColumn(name = "post_id"): cột trong bảng phụ trỏ ngược về posts.id
          (để biết ảnh này thuộc bài nào).

        @OrderColumn(name = "position"):
        - Thêm cột position (0, 1, 2, 3) để giữ đúng thứ tự ảnh như lúc nghệ sĩ chọn.
        - Không có cột này, MySQL không hứa trả các dòng theo thứ tự nào cả:
          ảnh thứ 2 có thể hiện lên trước ảnh thứ 1.
        - Hibernate tự điền position khi lưu, tự sắp xếp theo position khi đọc.

        @Column(name = "image_url", nullable = false):
        - Tên cột chứa đường dẫn ảnh, không được trống.
        - Đường dẫn dạng /uploads/posts/<uuid>.jpg (FileStorageService.saveImage tạo ra),
          frontend ghép thêm địa chỉ server phía trước để hiện ảnh.

        Tải lười và vấn đề N+1:
        - Mặc định @ElementCollection là LAZY: đọc bài đăng chưa đọc ảnh,
          chỉ khi gọi getImageUrls() mới chạy thêm 1 câu SELECT.
        - Bảng tin 20 bài → 1 câu lấy 20 bài + 20 câu nhỏ lấy ảnh của từng bài = 21 câu.
          Đây là vấn đề N+1 (giải thích: docs/song.md mục A3).
        - Với số lượng người dùng hiện tại thì chấp nhận được (mỗi câu rất nhanh).
          Sau này cần tối ưu thì thêm @BatchSize, chưa cần làm bây giờ.

        = new ArrayList<>():
        - Gán sẵn 1 danh sách rỗng ngay khi tạo object.
        - Bài không có ảnh thì getImageUrls() trả danh sách rỗng [], không bao giờ trả null
          → code gọi .size(), .isEmpty() không bị lỗi NullPointerException.
    */
    @ElementCollection
    @CollectionTable(name = "post_images", joinColumns = @JoinColumn(name = "post_id"))
    @OrderColumn(name = "position")
    @Column(name = "image_url", nullable = false)
    private List<String> imageUrls = new ArrayList<>();

    /*
        =====================================================================
        SỐ LƯỢT THÍCH: likeCount
        =====================================================================

        Vì sao lưu sẵn con số, không đếm từ bảng post_likes mỗi lần?
        - Bảng tin 20 bài, mỗi bài phải chạy SELECT COUNT(*) FROM post_likes WHERE post_id = ?
          → thêm 20 câu đếm mỗi lần mở bảng tin.
        - Lưu sẵn like_count thì đọc bài là có luôn con số, không phải đếm.
        - Đổi lại: mỗi lần thích / bỏ thích phải cập nhật thêm cột này.

        Vì sao không có setLikeCount()? (race condition)
        - Cách sai: post.setLikeCount(post.getLikeCount() + 1) rồi save.
          2 người bấm thích đúng cùng lúc:
              Người A đọc ra 5      Người B đọc ra 5
              A tính 5 + 1 = 6      B tính 5 + 1 = 6
              A ghi 6               B ghi 6
          → 2 lượt thích nhưng chỉ tăng 1. Mất 1 lượt.
        - Cách đúng: 1 câu UPDATE viết sẵn trong PostRepository (bước 3), giống play_count của Song:
              UPDATE posts SET like_count = like_count + 1 WHERE id = ?
          Phép cộng làm ngay bên trong MySQL. MySQL tự xếp hàng các câu UPDATE trên cùng 1 dòng:
          câu của A xong (6) rồi mới tới câu của B (7) → không mất lượt nào.
        → Không có setter để không ai lỡ tay dùng cách sai.

        int (không phải Integer): không bao giờ null, mặc định = 0 là đúng với bài mới đăng.
    */
    @Column(name = "like_count", nullable = false)
    private int likeCount = 0;

    /*
        =====================================================================
        THỜI GIAN: createdAt, updatedAt
        =====================================================================

        createdAt: thời điểm đăng bài.
        - updatable = false: Hibernate chỉ ghi cột này 1 lần lúc INSERT,
          các câu UPDATE sau đó không bao giờ đụng tới.
          → Sửa nội dung bao nhiêu lần, thời điểm đăng vẫn giữ nguyên.
        - Bảng tin sắp xếp theo cột này (mới nhất trước).

        updatedAt: thời điểm sửa nội dung gần nhất.
        - Frontend có thể dùng để hiện chữ "Đã chỉnh sửa" khi updatedAt khác createdAt.

        Cả 2 không có setter: do onCreate(), onUpdate() bên dưới tự gán.
    */
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    /*
        =====================================================================
        TỰ GÁN THỜI GIAN: @PrePersist, @PreUpdate
        =====================================================================

        @PrePersist: Hibernate tự gọi hàm này ngay trước khi INSERT 1 bài mới.
        - Gán createdAt = giờ hiện tại.
        - Gán updatedAt = createdAt (bài mới đăng thì coi như "sửa lần cuối" chính là lúc đăng).
          Dùng chung 1 giá trị để 2 cột bằng nhau tuyệt đối,
          nếu gọi LocalDateTime.now() 2 lần thì 2 giá trị có thể lệch nhau vài phần triệu giây.

        @PreUpdate: Hibernate tự gọi hàm này ngay trước khi UPDATE (khi nghệ sĩ sửa nội dung).
        - Gán updatedAt = giờ hiện tại.

        Thích / bỏ thích có làm đổi updatedAt không? Không.
        - Câu UPDATE like_count là câu SQL viết tay trong repository, chạy thẳng xuống MySQL,
          không đi qua Hibernate nên @PreUpdate không được gọi.
        - Đúng ý muốn: updatedAt chỉ đổi khi nội dung bài thay đổi.

        protected: chỉ Hibernate (và class con) gọi được, code ở Service không gọi nhầm được.
    */
    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = createdAt;
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }

    /*
        =====================================================================
        2 CONSTRUCTOR
        =====================================================================

        Constructor = hàm đặc biệt, cùng tên với class, chạy khi gọi new Post(...),
        dùng để tạo object và gán giá trị ban đầu.

        1. protected Post() {}: constructor rỗng, dành riêng cho Hibernate.
           - Khi đọc 1 dòng từ database, Hibernate cần tạo 1 object rỗng trước,
             rồi mới điền từng cột vào. Vì vậy JPA bắt buộc mọi entity phải có constructor không tham số.
           - Class đã tự viết constructor có tham số (số 2), nên Java không tự tạo constructor rỗng nữa
             → phải tự viết.
           - protected: Hibernate vẫn dùng được, nhưng code của mình (ở package service)
             không gọi được new Post() rỗng → không thể lỡ tạo ra 1 bài thiếu nội dung.

        2. public Post(User artist, String content, List<String> imageUrls): constructor để code dùng.
           PostService sẽ gọi:
               postRepository.save(new Post(artist, content, imageUrls));
           - Bắt buộc truyền đủ nghệ sĩ, nội dung, danh sách ảnh (có thể là danh sách rỗng).
           - Không cần truyền id (MySQL cấp), likeCount (mặc định 0),
             createdAt, updatedAt (onCreate() tự gán).
           - this.artist = artist: this.artist là thuộc tính của object,
             artist (không có this) là tham số vừa truyền vào. Cùng tên nên phải có this để phân biệt.
           - new ArrayList<>(imageUrls): chép sang 1 danh sách mới của riêng bài đăng.
             Nếu gán thẳng this.imageUrls = imageUrls thì Post và code bên ngoài dùng chung 1 danh sách:
             code bên ngoài thêm / xóa phần tử là ảnh của bài đăng cũng bị đổi theo.
    */
    protected Post() {}

    public Post(User artist, String content, List<String> imageUrls) {
        this.artist = artist;
        this.content = content;
        this.imageUrls = new ArrayList<>(imageUrls);
    }

    /*
        =====================================================================
        GETTER
        =====================================================================

        Getter = hàm trả về giá trị của thuộc tính (vì các thuộc tính đều private,
        bên ngoài không đọc thẳng được). PostService và PostMapper dùng các hàm này
        để đọc dữ liệu và chuyển sang DTO trả cho frontend.
    */
    public Long getId() { return id; }
    public User getArtist() { return artist; }
    public String getContent() { return content; }
    public List<String> getImageUrls() { return imageUrls; }
    public int getLikeCount() { return likeCount; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public LocalDateTime getUpdatedAt() { return updatedAt; }

    /*
        =====================================================================
        SETTER: CHỈ CÓ 1
        =====================================================================

        Setter = hàm thay đổi giá trị của thuộc tính.
        Chỉ có setContent vì đã chốt: nghệ sĩ chỉ được sửa nội dung chữ.
        - Không có setArtist: bài đăng không bao giờ đổi người đăng.
        - Không có setImageUrls: không cho sửa ảnh (muốn đổi thì xóa bài, đăng lại).
        - Không có setLikeCount: lý do ở phần likeCount phía trên.
        Ít setter = ít cách làm sai dữ liệu.

        Cách sửa nội dung trong PostService:
            post.setContent("Nội dung mới");
            postRepository.save(post);
        → Hibernate chạy UPDATE posts SET content = ?, updated_at = ? WHERE id = ?
          (updated_at được @PreUpdate gán ngay trước đó).
    */
    public void setContent(String content) { this.content = content; }
}