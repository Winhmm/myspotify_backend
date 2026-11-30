package com.winhmm.myspotify.controller;

/*
    -----------------------------------------------------
    Các dòng import
    -----------------------------------------------------
    - PostResponse, PageResponse: DTO trả về.
    - PostService, UserService  : nghiệp vụ bài đăng; đổi email trong token ra id.
    - ResponseEntity            : đóng gói response (mã HTTP + body).
    - Authentication            : người đang đăng nhập.
    - các annotation khai báo API: @RestController, @RequestMapping, @GetMapping...
    - Map                       : body JSON { "message": "..." }.
*/
import com.winhmm.myspotify.dto.post.PostResponse;
import com.winhmm.myspotify.dto.song.PageResponse;
import com.winhmm.myspotify.service.PostService;
import com.winhmm.myspotify.service.UserService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/*
    =====================================================================
    POSTCONTROLLER - 4 API BÀI ĐĂNG CHO NGƯỜI XEM
    =====================================================================

        GET    /api/posts?page=0&size=20                    → bảng tin
        GET    /api/posts/artists/{artistId}?page=0&size=20 → bài của 1 nghệ sĩ
        POST   /api/posts/{postId}/like                     → thích
        DELETE /api/posts/{postId}/like                     → bỏ thích

    Không có @PreAuthorize: mọi tài khoản đã đăng nhập (USER, ARTIST, ADMIN) đều dùng được.
    Chưa đăng nhập → 401 (SecurityConfig: mọi URL ngoài /api/auth/**, /uploads/** đều phải đăng nhập).

    Thích và bỏ thích dùng chung 1 đường dẫn /{postId}/like, khác nhau ở method:
    - POST   = tạo ra 1 lượt thích.
    - DELETE = xóa lượt thích đó.
    Đây là cách đặt tên API REST thường gặp: đường dẫn là "cái gì", method là "làm gì với nó".
*/
@RestController
@RequestMapping("/api/posts")
public class PostController {

    private final PostService postService;
    private final UserService userService;

    public PostController(PostService postService, UserService userService) {
        this.postService = postService;
        this.userService = userService;
    }

    /*
        Lấy id người đang đăng nhập từ email trong token (giống ArtistPostController).
    */
    private Long me(Authentication authentication) {
        return userService.getByEmail(authentication.getName()).getId();
    }

    /*
        =====================================================================
        API 5: BẢNG TIN
        =====================================================================

        page mặc định 0, size mặc định 20 (tối đa 50, Service tự chỉnh).
    */
    @GetMapping
    public ResponseEntity<PageResponse<PostResponse>> getFeed(Authentication authentication,
                                                              @RequestParam(defaultValue = "0") int page,
                                                              @RequestParam(defaultValue = "20") int size) {
        return ResponseEntity.ok(postService.getFeed(me(authentication), page, size));
    }

    /*
        =====================================================================
        API 6: BÀI CỦA 1 NGHỆ SĨ
        =====================================================================

        @PathVariable Long artistId: lấy số trong đường dẫn /api/posts/artists/3 → artistId = 3.
    */
    @GetMapping("/artists/{artistId}")
    public ResponseEntity<PageResponse<PostResponse>> getArtistPosts(Authentication authentication,
                                                                     @PathVariable Long artistId,
                                                                     @RequestParam(defaultValue = "0") int page,
                                                                     @RequestParam(defaultValue = "20") int size) {
        return ResponseEntity.ok(postService.getArtistPosts(me(authentication), artistId, page, size));
    }

    /*
        =====================================================================
        API 7: THÍCH
        =====================================================================

        Không có body. Bấm nhiều lần vẫn chỉ tính 1 lượt, lần nào cũng trả 200.
    */
    @PostMapping("/{postId}/like")
    public ResponseEntity<Map<String, String>> likePost(Authentication authentication,
                                                        @PathVariable Long postId) {
        postService.likePost(me(authentication), postId);
        return ResponseEntity.ok(Map.of("message", "Post liked"));
    }

    /*
        =====================================================================
        API 8: BỎ THÍCH
        =====================================================================

        Không có body. Chưa thích mà bỏ thích vẫn trả 200, không trừ lượt nào.
    */
    @DeleteMapping("/{postId}/like")
    public ResponseEntity<Map<String, String>> unlikePost(Authentication authentication,
                                                          @PathVariable Long postId) {
        postService.unlikePost(me(authentication), postId);
        return ResponseEntity.ok(Map.of("message", "Post unliked"));
    }
}