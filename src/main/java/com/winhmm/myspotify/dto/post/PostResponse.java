package com.winhmm.myspotify.dto.post;

/*
    -----------------------------------------------------
    Các dòng import
    -----------------------------------------------------
    - LocalDateTime: kiểu ngày giờ, dùng cho createdAt, updatedAt.
    - List         : danh sách đường dẫn ảnh.
*/
import java.time.LocalDateTime;
import java.util.List;

/*
    =====================================================================
    POSTRESPONSE - 1 BÀI ĐĂNG TRẢ VỀ CHO FRONTEND
    =====================================================================

    Dùng ở mọi API trả bài đăng: đăng bài, sửa bài, bài của mình, bảng tin, trang nghệ sĩ.

    JSON frontend nhận được (ví dụ):
        {
          "id": 5,
          "content": "Tối nay mình ra bài mới!",
          "imageUrls": ["/uploads/posts/a1b2....jpg", "/uploads/posts/c3d4....png"],
          "artistId": 3,
          "artistName": "Mây Chiều",
          "artistAvatarUrl": "/uploads/avatars/e5f6....png",
          "likeCount": 12,
          "likedByMe": true,
          "createdAt": "2026-11-30T09:00:00",
          "updatedAt": "2026-11-30T09:00:00"
        }

    Ý nghĩa từng trường:
        id              : id bài đăng (dùng cho API sửa, xóa, thích)
        content         : nội dung chữ
        imageUrls       : 0 đến 4 đường dẫn ảnh, đúng thứ tự nghệ sĩ chọn; [] nếu không có ảnh
        artistId        : id nghệ sĩ (bấm vào tên để mở trang nghệ sĩ)
        artistName      : nghệ danh
        artistAvatarUrl : ảnh đại diện nghệ sĩ, có thể null (frontend dùng ảnh mặc định)
        likeCount       : số lượt thích
        likedByMe       : người đang xem đã thích bài này chưa (tô đỏ nút tim hay không)
        createdAt       : thời điểm đăng
        updatedAt       : thời điểm sửa gần nhất; khác createdAt → frontend hiện "Đã chỉnh sửa"

    Vì sao không trả thẳng entity Post?
    - Post có quan hệ LAZY tới User: chuyển sang JSON sẽ kéo theo cả object User,
      lộ email, mật khẩu đã mã hóa... ra ngoài.
    - likedByMe không phải cột trong bảng posts, phải tính riêng cho từng người xem.
    → DTO chỉ chứa đúng những gì frontend cần.

    Vì sao dùng Builder?
    - Class có 10 trường. Constructor 10 tham số rất dễ truyền nhầm thứ tự
      (artistName và artistAvatarUrl cùng là String, đổi chỗ cho nhau IntelliJ không báo lỗi).
    - Builder ghi rõ tên từng trường:
          PostResponse.builder()
                  .id(5L)
                  .content("Tối nay mình ra bài mới!")
                  .likeCount(12)
                  .build();
    (Giải thích Builder chi tiết: xem SongResponse.)
*/
public class PostResponse {

    private Long id;
    private String content;
    private List<String> imageUrls;
    private Long artistId;
    private String artistName;
    private String artistAvatarUrl;
    private int likeCount;
    private boolean likedByMe;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    /*
        Constructor private: code bên ngoài không gọi được new PostResponse(...),
        cách duy nhất để tạo PostResponse là đi qua Builder.
        Nhận vào 1 Builder đã điền đủ dữ liệu, chép từng giá trị sang.
    */
    private PostResponse(Builder builder) {
        this.id = builder.id;
        this.content = builder.content;
        this.imageUrls = builder.imageUrls;
        this.artistId = builder.artistId;
        this.artistName = builder.artistName;
        this.artistAvatarUrl = builder.artistAvatarUrl;
        this.likeCount = builder.likeCount;
        this.likedByMe = builder.likedByMe;
        this.createdAt = builder.createdAt;
        this.updatedAt = builder.updatedAt;
    }

    /*
        builder(): điểm bắt đầu. static → gọi thẳng PostResponse.builder(), không cần có sẵn object nào.
    */
    public static Builder builder() {
        return new Builder();
    }

    /*
        =====================================================================
        GETTER
        =====================================================================

        Jackson (thư viện chuyển object → JSON của Spring) đọc các getter để tạo JSON:
        getContent() → "content", getImageUrls() → "imageUrls"...

        Lưu ý getter của boolean: đặt tên isLikedByMe() thì Jackson sẽ tạo ra trường "likedByMe".
        (Quy ước Java: getter của boolean bắt đầu bằng "is" thay vì "get".)

        Không có setter: response chỉ để đọc, tạo xong là không đổi.
    */
    public Long getId() { return id; }
    public String getContent() { return content; }
    public List<String> getImageUrls() { return imageUrls; }
    public Long getArtistId() { return artistId; }
    public String getArtistName() { return artistName; }
    public String getArtistAvatarUrl() { return artistAvatarUrl; }
    public int getLikeCount() { return likeCount; }
    public boolean isLikedByMe() { return likedByMe; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public LocalDateTime getUpdatedAt() { return updatedAt; }

    /*
        =====================================================================
        BUILDER
        =====================================================================

        public static class Builder: 1 class viết bên trong class PostResponse.
        - static: dùng được mà không cần có sẵn 1 PostResponse.

        Mỗi hàm gán giá trị có dạng:
            public Builder id(Long id) { this.id = id; return this; }
        - Gán giá trị vào thuộc tính của Builder.
        - return this: trả về chính Builder → gọi nối tiếp được: .id(5L).content("...")...

        build(): lấy hết giá trị đã gán, tạo ra PostResponse thật (gọi constructor private ở trên).
    */
    public static class Builder {
        private Long id;
        private String content;
        private List<String> imageUrls;
        private Long artistId;
        private String artistName;
        private String artistAvatarUrl;
        private int likeCount;
        private boolean likedByMe;
        private LocalDateTime createdAt;
        private LocalDateTime updatedAt;

        public Builder id(Long id) { this.id = id; return this; }
        public Builder content(String content) { this.content = content; return this; }
        public Builder imageUrls(List<String> imageUrls) { this.imageUrls = imageUrls; return this; }
        public Builder artistId(Long artistId) { this.artistId = artistId; return this; }
        public Builder artistName(String artistName) { this.artistName = artistName; return this; }
        public Builder artistAvatarUrl(String artistAvatarUrl) { this.artistAvatarUrl = artistAvatarUrl; return this; }
        public Builder likeCount(int likeCount) { this.likeCount = likeCount; return this; }
        public Builder likedByMe(boolean likedByMe) { this.likedByMe = likedByMe; return this; }
        public Builder createdAt(LocalDateTime createdAt) { this.createdAt = createdAt; return this; }
        public Builder updatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; return this; }

        public PostResponse build() {
            return new PostResponse(this);
        }
    }
}