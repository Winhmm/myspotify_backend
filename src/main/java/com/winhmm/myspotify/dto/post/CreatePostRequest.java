package com.winhmm.myspotify.dto.post;

/*
    -----------------------------------------------------
    Các dòng import
    -----------------------------------------------------
    - NotBlank, Size: 2 annotation kiểm tra dữ liệu (Bean Validation), chạy khi Controller có @Valid.
    - MultipartFile : 1 file được gửi lên trong form-data (ở đây là 1 ảnh).
    - ArrayList, List: danh sách ảnh.
*/
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import org.springframework.web.multipart.MultipartFile;

import java.util.ArrayList;
import java.util.List;

/*
    =====================================================================
    CREATEPOSTREQUEST - DỮ LIỆU NGHỆ SĨ GỬI LÊN KHI ĐĂNG BÀI
    =====================================================================

    Dùng ở: POST /api/artist/posts (API 1).

    Vì sao gửi bằng form-data, không gửi JSON?
    - JSON chỉ chứa được chữ và số, không chứa được file ảnh.
    - form-data gửi được cả chữ (content) lẫn file (images) trong cùng 1 request.
    - Controller sẽ nhận bằng @Valid @ModelAttribute CreatePostRequest request
      (@ModelAttribute: lấy dữ liệu từ form-data; @RequestBody chỉ dùng cho JSON).
      Giống hệt cách đăng bài hát (UploadSongRequest).

    Trong Postman, tab Body → form-data:
        ┌─────────┬──────┬─────────────────────────────┐
        │ Key     │ Loại │ Value                       │
        ├─────────┼──────┼─────────────────────────────┤
        │ content │ Text │ Tối nay mình ra bài mới!    │
        │ images  │ File │ anh1.jpg                    │
        │ images  │ File │ anh2.png                    │
        └─────────┴──────┴─────────────────────────────┘
    Nhiều ảnh = lặp lại key "images", mỗi dòng 1 file. Spring tự gom thành 1 danh sách.
    Không gửi dòng images nào = bài chỉ có chữ.

    Request dùng getter / setter thường (không Builder):
    @ModelAttribute tạo object rỗng rồi gọi setter để điền từng trường từ form-data,
    nên bắt buộc phải có constructor rỗng (Java tự tạo) và đủ setter.
*/
public class CreatePostRequest {

    /*
        content: nội dung chữ của bài.
        - @NotBlank: bắt buộc, không được rỗng, không được toàn dấu cách
          → 400 "Content is required".
        - @Size(max = 2000): tối đa 2000 ký tự → 400 "Content must not exceed 2000 characters".
          Đếm theo ký tự, chữ có dấu "ế" vẫn tính là 1.
    */
    @NotBlank(message = "Content is required")
    @Size(max = 2000, message = "Content must not exceed 2000 characters")
    private String content;

    /*
        images: danh sách ảnh, không bắt buộc.
        - @Size(max = 4): với danh sách, @Size đếm số phần tử (không phải số ký tự)
          → gửi 5 ảnh trở lên: 400 "Maximum 4 images".
        - = new ArrayList<>(): không gửi ảnh nào thì vẫn là danh sách rỗng, không bị null.
        - Loại ảnh (JPG, PNG, WEBP) và dung lượng (tối đa 2MB mỗi ảnh) do
          FileStorageService.saveImage kiểm tra lúc lưu, giống ảnh bìa bài hát.

        Lưu ý: trong Postman, dòng images có tick nhưng chưa chọn file thì Spring vẫn nhận
        1 "file rỗng". PostService sẽ tự bỏ qua các file rỗng này.
    */
    @Size(max = 4, message = "Maximum 4 images")
    private List<MultipartFile> images = new ArrayList<>();

    /*
        Getter, setter: @ModelAttribute cần setter để điền dữ liệu, Service cần getter để đọc.
    */
    public String getContent() { return content; }
    public void setContent(String content) { this.content = content; }

    public List<MultipartFile> getImages() { return images; }
    public void setImages(List<MultipartFile> images) { this.images = images; }
}