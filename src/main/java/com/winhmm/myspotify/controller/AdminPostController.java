package com.winhmm.myspotify.controller;

/*
    -----------------------------------------------------
    Các dòng import
    -----------------------------------------------------
    - PostService   : nghiệp vụ bài đăng (hàm removePostByAdmin).
    - ResponseEntity: đóng gói response (mã HTTP + body).
    - PreAuthorize  : chỉ cho ADMIN gọi API.
    - các annotation khai báo API: @RestController, @RequestMapping, @DeleteMapping, @PathVariable.
    - Map           : body JSON { "message": "..." }.
*/
import com.winhmm.myspotify.service.PostService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/*
    =====================================================================
    ADMINPOSTCONTROLLER - ADMIN XÓA BÀI ĐĂNG VI PHẠM (API 9)
    =====================================================================

        DELETE /api/admin/posts/{postId} → xóa hẳn 1 bài đăng của bất kỳ nghệ sĩ nào

    Admin tìm bài vi phạm ở đâu?
    - Xem bảng tin (GET /api/posts) hoặc trang nghệ sĩ (GET /api/posts/artists/{artistId})
      bằng chính tài khoản Admin, lấy id bài từ đó. Không cần thêm API danh sách riêng cho Admin.

    @PreAuthorize("hasRole('ADMIN')"): token của USER, ARTIST gọi vào → 403.
    @RequestMapping("/api/admin/posts"): cùng tiền tố /api/admin với AdminSongController.

    Không cần biết Admin nào đang xóa (không lưu lịch sử, không lưu lý do, đã chốt),
    nên hàm không nhận Authentication, không cần UserService.
*/
@PreAuthorize("hasRole('ADMIN')")
@RestController
@RequestMapping("/api/admin/posts")
public class AdminPostController {

    private final PostService postService;

    public AdminPostController(PostService postService) {
        this.postService = postService;
    }

    /*
        =====================================================================
        API 9: XÓA BÀI VI PHẠM
        =====================================================================

        @PathVariable Long postId: số trong đường dẫn /api/admin/posts/5 → postId = 5.
        PostService.removePostByAdmin: xóa lượt thích → xóa bài (và các dòng ảnh) → xóa file ảnh.
        Bài không tồn tại → 400 "Post does not exist".
    */
    @DeleteMapping("/{postId}")
    public ResponseEntity<Map<String, String>> removePost(@PathVariable Long postId) {
        postService.removePostByAdmin(postId);
        return ResponseEntity.ok(Map.of("message", "Post has been removed"));
    }
}