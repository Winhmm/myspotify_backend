package com.winhmm.myspotify.dto.post;

/*
    -----------------------------------------------------
    Các dòng import
    -----------------------------------------------------
    - NotBlank, Size: kiểm tra nội dung (giống CreatePostRequest).
*/
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/*
    =====================================================================
    UPDATEPOSTREQUEST - DỮ LIỆU GỬI LÊN KHI SỬA BÀI
    =====================================================================

    Dùng ở: PUT /api/artist/posts/{postId} (API 3).

    Chỉ có nội dung chữ, vì đã chốt: không sửa ảnh (muốn đổi ảnh thì xóa bài, đăng lại).
    Không có file → gửi bằng JSON, Controller nhận bằng @Valid @RequestBody.

    Body trong Postman (tab Body → raw → JSON):
        { "content": "Nội dung mới sau khi sửa" }

    @RequestBody (Jackson) cũng cần constructor rỗng và setter để điền dữ liệu từ JSON.
*/
public class UpdatePostRequest {

    /*
        Cùng quy tắc với lúc đăng bài: bắt buộc, tối đa 2000 ký tự.
        Gửi thiếu trường content, hoặc "content": "   " → 400 "Content is required".
    */
    @NotBlank(message = "Content is required")
    @Size(max = 2000, message = "Content must not exceed 2000 characters")
    private String content;

    public String getContent() { return content; }
    public void setContent(String content) { this.content = content; }
}