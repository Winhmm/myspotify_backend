package com.winhmm.myspotify.controller;

/*
    -----------------------------------------------------
    Các dòng import
    -----------------------------------------------------
    - CreatePostRequest, UpdatePostRequest, PostResponse, PageResponse: DTO.
    - PostService, UserService: nghiệp vụ bài đăng; UserService để đổi email (trong token) ra id.
    - Valid        : bật kiểm tra các annotation trong DTO (@NotBlank, @Size...).
    - MediaType    : hằng số kiểu dữ liệu, ở đây là multipart/form-data.
    - ResponseEntity: đóng gói response trả về (mã HTTP + body).
    - PreAuthorize : chỉ cho role phù hợp gọi API.
    - Authentication: thông tin người đang đăng nhập (lấy từ token).
    - các annotation @RestController, @RequestMapping, @GetMapping...: khai báo API.
    - Map          : body JSON đơn giản { "message": "..." }.
*/
import com.winhmm.myspotify.dto.post.CreatePostRequest;
import com.winhmm.myspotify.dto.post.PostResponse;
import com.winhmm.myspotify.dto.post.UpdatePostRequest;
import com.winhmm.myspotify.dto.song.PageResponse;
import com.winhmm.myspotify.service.PostService;
import com.winhmm.myspotify.service.UserService;
import jakarta.validation.Valid;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/*
    =====================================================================
    ARTISTPOSTCONTROLLER - 4 API BÀI ĐĂNG CỦA NGHỆ SĨ
    =====================================================================

        POST   /api/artist/posts               → đăng bài (form-data: content, images)
        GET    /api/artist/posts?page=0&size=20 → bài của mình
        PUT    /api/artist/posts/{postId}      → sửa nội dung (JSON: content)
        DELETE /api/artist/posts/{postId}      → xóa bài của mình

    Controller chỉ làm 3 việc: nhận request, gọi Service, trả response.
    Mọi quy tắc nghiệp vụ nằm ở PostService.

    @PreAuthorize("hasRole('ARTIST')") đặt trên class: áp dụng cho cả 4 API.
    - Token của USER hoặc ADMIN gọi vào → 403.
    - Không có token → 401 (do Spring Security chặn trước).

    @RestController: class này trả dữ liệu (JSON), không trả trang HTML.
    @RequestMapping("/api/artist/posts"): đường dẫn gốc, các API bên dưới nối tiếp vào sau.
    (Cùng tiền tố /api/artist với ArtistSongController, nên đã nằm sẵn trong nhóm cần đăng nhập
     của SecurityConfig, không phải sửa SecurityConfig.)
*/
@PreAuthorize("hasRole('ARTIST')")
@RestController
@RequestMapping("/api/artist/posts")
public class ArtistPostController {

    private final PostService postService;
    private final UserService userService;

    public ArtistPostController(PostService postService, UserService userService) {
        this.postService = postService;
        this.userService = userService;
    }

    /*
        Lấy id của người đang đăng nhập.
        authentication.getName() trả về email (JwtAuthenticationFilter đã đọc từ token),
        UserService đổi email ra User, lấy id. (Giống hàm me() trong ArtistSongController.)
    */
    private Long me(Authentication authentication) {
        return userService.getByEmail(authentication.getName()).getId();
    }

    /*
        =====================================================================
        API 1: ĐĂNG BÀI
        =====================================================================

        @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE):
        - Chỉ nhận request dạng form-data. Gửi JSON vào đây → 415 (sai kiểu dữ liệu).

        @Valid @ModelAttribute CreatePostRequest request:
        - @ModelAttribute: Spring đọc các trường form-data (content, images) điền vào DTO.
        - @Valid: kiểm tra @NotBlank, @Size trong DTO. Sai → 400 kèm message (GlobalExceptionHandler).

        Thành công → 200 kèm bài vừa đăng (PostResponse).
    */
    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<PostResponse> createPost(Authentication authentication,
                                                   @Valid @ModelAttribute CreatePostRequest request) {
        PostResponse post = postService.createPost(
                me(authentication),
                request.getContent(),
                request.getImages());
        return ResponseEntity.ok(post);
    }

    /*
        =====================================================================
        API 2: BÀI CỦA MÌNH
        =====================================================================

        @RequestParam(defaultValue = "0") int page:
        - Đọc tham số ?page=... trên URL. Không gửi thì mặc định 0 (trang đầu).
        - Gửi chữ (?page=abc) → 400 (GlobalExceptionHandler).
        size mặc định 20, tối đa 50 (Service tự chỉnh).
    */
    @GetMapping
    public ResponseEntity<PageResponse<PostResponse>> getMyPosts(Authentication authentication,
                                                                 @RequestParam(defaultValue = "0") int page,
                                                                 @RequestParam(defaultValue = "20") int size) {
        return ResponseEntity.ok(postService.getMyPosts(me(authentication), page, size));
    }

    /*
        =====================================================================
        API 3: SỬA NỘI DUNG
        =====================================================================

        @PathVariable Long postId: lấy số trong đường dẫn /api/artist/posts/5 → postId = 5.
        @Valid @RequestBody UpdatePostRequest request: đọc body JSON { "content": "..." }, kiểm tra.
    */
    @PutMapping("/{postId}")
    public ResponseEntity<PostResponse> updatePost(Authentication authentication,
                                                   @PathVariable Long postId,
                                                   @Valid @RequestBody UpdatePostRequest request) {
        PostResponse post = postService.updatePost(me(authentication), postId, request.getContent());
        return ResponseEntity.ok(post);
    }

    /*
        =====================================================================
        API 4: XÓA BÀI CỦA MÌNH
        =====================================================================

        Trả { "message": "Post has been deleted" } (giống xóa bài hát).
        Map.of("message", "..."): tạo 1 Map 1 cặp khóa – giá trị, Jackson đổi thành JSON.
    */
    @DeleteMapping("/{postId}")
    public ResponseEntity<Map<String, String>> deletePost(Authentication authentication,
                                                          @PathVariable Long postId) {
        postService.deletePost(me(authentication), postId);
        return ResponseEntity.ok(Map.of("message", "Post has been deleted"));
    }
}