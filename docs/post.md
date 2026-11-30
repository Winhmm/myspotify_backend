# MODULE POST — TÀI LIỆU ĐẦY ĐỦ

Nghiệp vụ, API, hướng dẫn frontend web, hướng dẫn mobile và giải thích code của module bài đăng của nghệ sĩ.

| Thông tin | Nội dung |
|---|---|
| Dự án | MySpotify Backend (Spring Boot 4.1.1, MySQL, Redis, MongoDB). `pom.xml` khai Java 17, VPS chạy JDK 25 |
| Package gốc | `com.winhmm.myspotify` |
| Cập nhật lần cuối | 01/12/2026 |
| Khớp với code | Nhánh `main`, commit `712cf76`. Code module Post không thay đổi kể từ Pull Request #12 (commit `fec248e`, 30/11/2026) |
| Tài liệu liên quan | `docs/user.md` (tài khoản, đăng nhập, xin làm nghệ sĩ; Phần N và Phần A của tài liệu đó là kiến thức chung, nên đọc trước), `docs/song.md` (trang nghệ sĩ, phân trang, hàm tiện ích frontend), `docs/playlist.md` |

## BẠN LÀ AI? BẮT ĐẦU TỪ ĐÂU?

| Bạn là | Bắt đầu ở | Sau đó |
|---|---|---|
| Người chưa biết gì về công nghệ | Phần N của `docs/user.md`, rồi Phần N của tài liệu này | Mục 2, 7 trong Phần B |
| Bạn làm frontend web (React) | Phần W | Tra từng API ở Phần E |
| Bạn làm frontend mobile (React Native) | Phần M | W5, W6, rồi tra từng API ở Phần E |
| Tester | Mục 10 | Phần E: mỗi API có sẵn các trường hợp lỗi để thử |
| Người làm backend | Phần B | Phần C |

Lộ trình đọc chi tiết cho từng người: mục 1.2.

---

## MỤC LỤC

**Mở đầu**

- 0. [Có gì trong tài liệu này](#0-có-gì-trong-tài-liệu-này)
- 1. [Cách đọc tài liệu này](#1-cách-đọc-tài-liệu-này)

**[Phần N. Nhập môn module Post cho người chưa biết gì về công nghệ](#phần-n--nhập-môn-module-post-cho-người-chưa-biết-gì-về-công-nghệ)**

- N1. [Module Post trong 5 phút](#n1-module-post-trong-5-phút)
- N2. [Một bài đăng gồm những gì? Cất ở đâu?](#n2-một-bài-đăng-gồm-những-gì-cất-ở-đâu)
- N3. [SQL thực hành với dữ liệu bài đăng](#n3-sql-thực-hành-với-dữ-liệu-bài-đăng)
- N4. [Theo tính năng "Thích bài" đi xuyên qua 4 file code](#n4-theo-tính-năng-thích-bài-đi-xuyên-qua-4-file-code)
- N5. [Tự bấm thử: xem bảng tin, thích, đăng bài](#n5-tự-bấm-thử-xem-bảng-tin-thích-đăng-bài)
- N6. [Từ điển "đời thường ↔ kỹ thuật" của module Post](#n6-từ-điển-đời-thường--kỹ-thuật-của-module-post)

**[Phần A. Kiến thức nền riêng cho module Post](#phần-a--kiến-thức-nền-riêng-cho-module-post)**

- A1. [Lưu danh sách ảnh bằng @ElementCollection](#a1-lưu-danh-sách-ảnh-bằng-elementcollection)
- A2. [Đếm lượt thích: bảng post_likes cộng cột like_count](#a2-đếm-lượt-thích-bảng-post_likes-cộng-cột-like_count)
- A3. [Thích "gọi lại vô hại" (idempotent) và bắt lỗi trùng](#a3-thích-gọi-lại-vô-hại-idempotent-và-bắt-lỗi-trùng)
- A4. [Điều kiện "bài đang hiển thị" viết 1 lần, dùng nhiều chỗ](#a4-điều-kiện-bài-đang-hiển-thị-viết-1-lần-dùng-nhiều-chỗ)
- A5. [Lấy likedByMe cho cả trang bằng 1 câu IN](#a5-lấy-likedbyme-cho-cả-trang-bằng-1-câu-in)
- A6. [Phân trang: Pageable, sắp xếp 2 cột, tự điều chỉnh tham số](#a6-phân-trang-pageable-sắp-xếp-2-cột-tự-điều-chỉnh-tham-số)
- A7. [1 Service, 3 Controller theo 3 nhóm người gọi](#a7-1-service-3-controller-theo-3-nhóm-người-gọi)
- A8. [Nhận nhiều file và dọn file khi lỗi](#a8-nhận-nhiều-file-và-dọn-file-khi-lỗi)

**[Phần B. Nghiệp vụ và API](#phần-b--nghiệp-vụ-và-api)**

- 2. [Module Post giải quyết bài toán gì?](#2-module-post-giải-quyết-bài-toán-gì)
- 3. [Từ điển thuật ngữ](#3-từ-điển-thuật-ngữ)
- 4. [Danh sách chức năng và API](#4-danh-sách-chức-năng-và-api)
- 5. [Kiến trúc và vị trí các file](#5-kiến-trúc-và-vị-trí-các-file)
- 6. [Dữ liệu: MySQL và ổ đĩa](#6-dữ-liệu-mysql-và-ổ-đĩa)
- 7. [Quy tắc nghiệp vụ chi tiết](#7-quy-tắc-nghiệp-vụ-chi-tiết)
- 8. [Xử lý lỗi](#8-xử-lý-lỗi)

**[Phần E. Từ điển API: 9 thẻ, mỗi API 1 thẻ](#phần-e--từ-điển-api-9-thẻ-mỗi-api-1-thẻ)**

- E0. [Những điều chung cho cả 9 API](#e0-những-điều-chung-cho-cả-9-api)
- E1. [Đăng bài](#e1-đăng-bài): `POST /api/artist/posts`
- E2. [Bài đăng của tôi](#e2-bài-đăng-của-tôi): `GET /api/artist/posts`
- E3. [Sửa nội dung bài](#e3-sửa-nội-dung-bài): `PUT /api/artist/posts/{postId}`
- E4. [Xóa bài của tôi](#e4-xóa-bài-của-tôi): `DELETE /api/artist/posts/{postId}`
- E5. [Bảng tin: bài đăng của mọi nghệ sĩ](#e5-bảng-tin-bài-đăng-của-mọi-nghệ-sĩ): `GET /api/posts`
- E6. [Bài đăng của 1 nghệ sĩ](#e6-bài-đăng-của-1-nghệ-sĩ): `GET /api/posts/artists/{artistId}`
- E7. [Thích bài](#e7-thích-bài): `POST /api/posts/{postId}/like`
- E8. [Bỏ thích bài](#e8-bỏ-thích-bài): `DELETE /api/posts/{postId}/like`
- E9. [Admin: gỡ bài vi phạm](#e9-admin-gỡ-bài-vi-phạm): `DELETE /api/admin/posts/{postId}`
- E10. [Bảng tra nhanh 9 API](#e10-bảng-tra-nhanh-9-api)

**[Phần W. Hướng dẫn cho bạn làm frontend web (React)](#phần-w--hướng-dẫn-cho-bạn-làm-frontend-web-react)**

- W1. [Bức tranh chung](#w1-bức-tranh-chung)
- W2. [Chuẩn bị](#w2-chuẩn-bị)
- W3. [File gọi API: src/api/postApi.js](#w3-file-gọi-api-srcapipostapijs)
- W4. [Hàm tiện ích: src/utils/post.js](#w4-hàm-tiện-ích-srcutilspostjs)
- W5. [Xử lý lỗi](#w5-xử-lý-lỗi)
- W6. [Từng màn hình](#w6-từng-màn-hình)
- W7. [Lỗi hay gặp khi làm web](#w7-lỗi-hay-gặp-khi-làm-web)
- W8. [Checklist trước khi bàn giao web](#w8-checklist-trước-khi-bàn-giao-web)

**[Phần M. Hướng dẫn cho bạn làm mobile app (React Native)](#phần-m--hướng-dẫn-cho-bạn-làm-mobile-app-react-native)**

- M1. [Mobile khác web ở đâu (với module Post)?](#m1-mobile-khác-web-ở-đâu-với-module-post)
- M2. [Chuẩn bị](#m2-chuẩn-bị)
- M3. [File gọi API: src/api/postApi.js](#m3-file-gọi-api-srcapipostapijs)
- M4. [Chọn tối đa 4 ảnh: src/post/pickPostImages.js](#m4-chọn-tối-đa-4-ảnh-srcpostpickpostimagesjs)
- M5. [Thẻ bài đăng: src/post/PostCard.js](#m5-thẻ-bài-đăng-srcpostpostcardjs)
- M6. [Bảng tin: src/screens/FeedScreen.js](#m6-bảng-tin-srcscreensfeedscreenjs)
- M7. [Màn đăng bài: src/screens/ComposePostScreen.js](#m7-màn-đăng-bài-srcscreenscomposepostscreenjs)
- M8. [Lỗi hay gặp khi làm mobile](#m8-lỗi-hay-gặp-khi-làm-mobile)
- M9. [Checklist trước khi bàn giao app](#m9-checklist-trước-khi-bàn-giao-app)

**[Phần C. Đọc code từng file](#phần-c--đọc-code-từng-file-của-module-post)**

- C0. [Cách đọc phần này](#c0-cách-đọc-phần-này)
- C1. [entity/Post.java — bảng posts và post_images](#c1-entitypostjava--bảng-posts-và-post_images)
- C2. [entity/PostLike.java — bảng post_likes](#c2-entitypostlikejava--bảng-post_likes)
- C3. [repository/PostRepository.java](#c3-repositorypostrepositoryjava)
- C4. [repository/PostLikeRepository.java](#c4-repositorypostlikerepositoryjava)
- C5. [DTO request](#c5-dto-request)
- C6. [DTO response: PostResponse](#c6-dto-response-postresponse)
- C7. [mapper/PostMapper.java](#c7-mapperpostmapperjava)
- C8. [PostService — khai báo và hàm phụ trợ](#c8-postservice--khai-báo-và-hàm-phụ-trợ)
- C9. [createPost — đăng bài](#c9-createpost--đăng-bài)
- C10. [Bài của tôi, sửa, xóa](#c10-bài-của-tôi-sửa-xóa)
- C11. [Bảng tin, bài của 1 nghệ sĩ](#c11-bảng-tin-bài-của-1-nghệ-sĩ)
- C12. [Thích, bỏ thích](#c12-thích-bỏ-thích)
- C13. [Admin gỡ bài](#c13-admin-gỡ-bài)
- C14. [3 Controller](#c14-3-controller)
- C15. [Theo dấu: đăng bài → thích → thích lần 2 → bỏ thích → Admin gỡ](#c15-theo-dấu-đăng-bài--thích--thích-lần-2--bỏ-thích--admin-gỡ)
- C16. [Ví dụ luyện tập: tự thêm 1 API mới](#c16-ví-dụ-luyện-tập-tự-thêm-1-api-mới)
- C17. [Bài tập tự kiểm tra (có đáp án)](#c17-bài-tập-tự-kiểm-tra-có-đáp-án)

**[Phần D. Tóm tắt frontend, test, vận hành và phụ lục](#phần-d--tóm-tắt-frontend-test-vận-hành-và-phụ-lục)**

- 9. [Tóm tắt cho frontend (web và mobile)](#9-tóm-tắt-cho-frontend-web-và-mobile)
- 10. [Hướng dẫn test bằng Postman](#10-hướng-dẫn-test-bằng-postman)
- 11. [Bảo mật và phân quyền](#11-bảo-mật-và-phân-quyền)
- 12. [Xử lý đồng thời (nhiều request cùng lúc)](#12-xử-lý-đồng-thời-nhiều-request-cùng-lúc)
- 13. [Cấu hình, deploy và database](#13-cấu-hình-deploy-và-database)
- 14. [Giới hạn đã biết và hướng phát triển](#14-giới-hạn-đã-biết-và-hướng-phát-triển)
- 15. [Câu hỏi thường gặp](#15-câu-hỏi-thường-gặp)
- 16. [Phụ lục](#16-phụ-lục)

---

## 0. CÓ GÌ TRONG TÀI LIỆU NÀY

### 0.1. Bản 01/12/2026 (bản đầu tiên)

Module Post được thêm vào dự án ở Pull Request #12 (30/11/2026): nghệ sĩ đăng bài viết ngắn kèm tối đa 4 ảnh, mọi người xem bảng tin và thích, quản trị viên gỡ bài vi phạm. Đây là tài liệu đầu tiên của module, viết theo cùng khuôn với `docs/user.md`, `docs/song.md`, `docs/playlist.md`.

| Phần | Dành cho | Nội dung |
|---|---|---|
| Phần N: Nhập môn | Người chưa từng học lập trình | Module Post trong 5 phút, 1 bài đăng cất ở đâu, vì sao bấm thích 2 lần vẫn tính 1, SQL thực hành, theo tính năng "Thích bài" xuyên qua 4 file code, tự bấm thử |
| Phần A: Kiến thức nền | Người chưa học Spring Boot | 8 kỹ thuật riêng: `@ElementCollection`, cột đếm `like_count`, thao tác gọi lại vô hại, điều kiện dùng chung, `likedByMe` bằng 1 câu `IN`, phân trang, 3 Controller theo role, nhận nhiều file |
| Phần B: Nghiệp vụ | Mọi người | Bài toán, quy tắc, 3 bảng dữ liệu, ai được làm gì, xử lý lỗi |
| Phần E: Từ điển API | Frontend web, mobile, tester | 9 thẻ, mỗi API 1 thẻ: gửi gì, nhận gì, mọi lỗi, `curl` để thử |
| Phần W: Hướng dẫn frontend web | Bạn làm web React | File gọi API đủ 9 hàm, thẻ bài đăng có lưới ảnh và nút tim cập nhật ngay, bảng tin, tab "Bài đăng" trên trang nghệ sĩ, form đăng bài có xem trước ảnh, sửa / xóa, nút gỡ bài của Admin, bảng dịch lỗi |
| Phần M: Hướng dẫn mobile app | Bạn làm React Native | Chọn tối đa 4 ảnh và đổi sang JPG, bảng tin tự tải khi cuộn, màn đăng bài |
| Phần C: Đọc code | Người đọc / sửa backend | Cả 12 file, theo dấu 1 bài từ lúc đăng tới lúc bị gỡ kèm câu SQL từng bước, bài luyện tập, câu hỏi tự kiểm tra |
| Phần D: Tra cứu | Tester, backend | Kịch bản Postman, bảo mật, xử lý đồng thời, cấu hình, giới hạn, câu hỏi thường gặp, phụ lục |

---

## 1. CÁCH ĐỌC TÀI LIỆU NÀY

### 1.1. Tài liệu gồm những phần nào?

| Phần | Trả lời câu hỏi | Ai cần đọc | Độ khó |
|---|---|---|---|
| N (N1 → N6) | "Bài đăng là gì? Cất ở đâu? Thích hoạt động thế nào?" | Người chưa biết gì về công nghệ | Rất dễ |
| A (A1 → A8) | "`@ElementCollection`, idempotent, `IN`... là gì?" | Người chưa học Spring Boot (đọc Phần A của `docs/user.md`, `docs/song.md` trước) | Trung bình |
| B (mục 2 → 8) | "Module Post làm gì, theo luật nào, dữ liệu ra sao?" | Mọi người | Trung bình, không cần đọc code |
| E (E0 → E10) | "API này gửi gì, nhận gì, lỗi gì?" | Frontend web, mobile, tester | Tra cứu |
| W (W1 → W8) | "Làm web React cho module Post thế nào?" | Bạn làm web | Trung bình |
| M (M1 → M9) | "Làm app React Native cho module Post thế nào?" | Bạn làm mobile | Trung bình |
| C (C0 → C17) | "Code viết ra sao, từng dòng nghĩa là gì?" | Người đọc / sửa code backend | Khó nhất |
| D (mục 9 → 16) | "Test thế nào, bảo mật, vận hành, tra cứu nhanh" | Tra cứu khi cần | Tra cứu |

### 1.2. Bạn là ai? Đọc theo lộ trình nào?

| Bạn là | Đọc theo thứ tự | Có thể bỏ qua |
|---|---|---|
| Chưa biết gì về công nghệ, chỉ cần hiểu dự án (ví dụ để thuyết trình, viết báo cáo) | `docs/user.md` N1 → N3 → Phần N của tài liệu này → 2 → 3 → 7 | Phần A, C, E, W, M |
| Chưa biết gì, nhưng muốn đọc được code | Phần N và Phần A của `docs/user.md` → Phần A của `docs/song.md` → Phần N → A1 → A8 → 2 → 8 → C0 → C17 → 13.4 (tự chạy) | Phần W, M |
| Bạn làm frontend web | N1 → 2 → 4 → 7 → E0 → cả Phần W → mở Phần E tra từng API khi làm từng màn hình | Phần C, mục 5, 6, 12, 13 |
| Bạn làm frontend mobile | Như bạn làm web, nhưng đọc cả Phần M. Vẫn đọc W5 (bảng dịch lỗi) và W6 (luồng từng màn hình), vì 2 bên dùng chung | Phần C, mục 5, 6, 12, 13 |
| Tester | 2 → 4 → 7 → 8 → Phần E → 10 → C17 | Phần C (trừ C17), W, M |
| Backend sắp sửa code | Đọc hết, đặc biệt mục 5, 6, 7, 11, 12, 14 và Phần C | Không bỏ phần nào |

### 1.3. Ký hiệu dùng trong tài liệu

| Ký hiệu | Nghĩa |
|---|---|
| `chữ như thế này` | Tên trong code: class, method, cột database, tên trường JSON. Phải viết đúng từng chữ, đúng hoa thường |
| 400 `Post does not exist` | Server trả mã HTTP 400 kèm nội dung `{ "message": "Post does not exist" }` |
| "Nghệ sĩ" | Tài khoản có role `ARTIST` |
| "Bài đang hiển thị" | Bài có chủ bài đang hoạt động và còn là nghệ sĩ (mục 7.3) |
| `{postId}` trong đường dẫn | Chỗ trống, điền số thật vào. Ví dụ `/api/posts/{postId}/like` thành `/api/posts/5/like` |
| `docs/song.md` W4 | Mục W4 của tài liệu module Song. Viết "W4" không kèm tên file là mục của tài liệu này |
| Khung có chữ "Cẩn thận" hoặc "Lưu ý" ở đầu | Chỗ dễ sai, đọc kỹ |

Base URL server: `http://157.66.100.87:8080`. Mọi API của module Post đều cần header `Authorization: Bearer <token>`.

### 1.4. Mẹo đọc

- Module Post nhỏ (12 file) và mới nhất trong dự án, là chỗ tốt để luyện đọc trọn 1 module.
- Đọc Phần C thì mở file thật trong IntelliJ bên cạnh (giữ `Ctrl` rồi bấm vào tên class / method để nhảy tới). Comment trong code giải thích rất chi tiết.
- Tự đi hết 1 vòng "đăng bài có ảnh → thích → thích lần 2 → bỏ thích → Admin gỡ" trên máy (13.4), vừa làm vừa mở MySQL xem dữ liệu đổi.
- Bạn làm frontend: mỗi khi làm 1 màn hình, mở thẻ API tương ứng trong Phần E, xử lý đủ các dòng trong bảng "Lỗi riêng" của thẻ và các lỗi chung ở E0.5.

---

## PHẦN N — NHẬP MÔN MODULE POST CHO NGƯỜI CHƯA BIẾT GÌ VỀ CÔNG NGHỆ

Phần này viết cho người chưa từng học lập trình. Đọc xong sẽ hiểu module Post làm gì, 1 bài đăng được cất ở đâu, vì sao bấm thích 2 lần vẫn chỉ tính 1, và tự bấm thử được.

Những kiến thức chung cho mọi module đã có ở **Phần N của `docs/user.md`**, không nhắc lại ở đây:

| Muốn hiểu | Đọc ở |
|---|---|
| Máy tính nói chuyện với nhau qua mạng thế nào, frontend và backend là gì | `docs/user.md` N2 |
| Dữ liệu được cất ở đâu (MySQL, Redis) | `docs/user.md` N3 |
| SQL từ con số 0 | `docs/user.md` N4 |
| Java từ con số 0 | `docs/user.md` N5 |

Thời gian đọc từng mục:

| Mục | Nội dung | Thời gian đọc |
|---|---|---|
| N1 | Module Post trong 5 phút, không dùng thuật ngữ | 5 phút |
| N2 | Một bài đăng gồm những gì, cất ở đâu | 10 phút |
| N3 | SQL thực hành với dữ liệu bài đăng (có bài tập) | 15 phút |
| N4 | Theo tính năng "Thích bài" đi xuyên qua 4 file code | 15 phút |
| N5 | Tự bấm thử: xem bảng tin, thích, đăng bài | 15 phút |
| N6 | Từ điển "đời thường ↔ kỹ thuật" của module Post | Tra cứu |

---

### N1. Module Post trong 5 phút

#### N1.1. Module Post làm gì?

Module Post cho nghệ sĩ đăng những bài viết ngắn kèm ảnh, giống đăng bài trên trang Facebook của ca sĩ: báo tin ra bài mới, khoe ảnh hậu trường, cảm ơn người nghe. **Mọi người** đọc trên bảng tin và bấm tim. **Quản trị viên** gỡ bài vi phạm.

Hãy tưởng tượng MySpotify có 1 tấm bảng thông báo ở sảnh:

| Ngoài đời (bảng thông báo) | Trong MySpotify | Tên kỹ thuật |
|---|---|---|
| Tờ giấy ca sĩ ghim lên bảng | 1 bài đăng | `posts` (1 dòng) |
| Chữ viết trên tờ giấy | Nội dung bài | `content` |
| Ảnh kẹp kèm tờ giấy (tối đa 4 ảnh) | Ảnh của bài | `post_images`, `imageUrls` |
| Chỉ ca sĩ có thẻ mới được ghim | Chỉ nghệ sĩ đăng được bài | Role `ARTIST` |
| Tờ mới ghim ở trên cùng | Bảng tin, bài mới nhất trước | Feed, sắp theo `createdAt` |
| Người đi ngang dán 1 nhãn tim lên tờ giấy (mỗi người 1 nhãn) | Thích bài | `post_likes`, `likeCount` |
| Ca sĩ sửa chữ trên tờ giấy, ghi thêm "đã sửa" | Sửa nội dung | `updatedAt` |
| Ca sĩ bị cấm diễn: các tờ của họ bị úp mặt xuống (chưa vứt) | Bài của nghệ sĩ bị khóa tự ẩn | "Bài đang hiển thị" (mục 7.3) |
| Bảo vệ gỡ tờ giấy có lời lẽ xấu và vứt đi | Quản trị viên gỡ bài | `DELETE /api/admin/posts/...` |

#### N1.2. Ai làm được gì?

| Ai | Làm được gì |
|---|---|
| Nghệ sĩ (`ARTIST`) | Đăng bài, xem bài của mình, sửa chữ, xóa bài của mình; xem bảng tin, thích |
| Người nghe (`USER`) | Xem bảng tin, xem bài của 1 nghệ sĩ, thích / bỏ thích |
| Quản trị viên (`ADMIN`) | Như người nghe, cộng thêm: gỡ bất kỳ bài nào |
| Khách chưa đăng nhập | Không làm được gì |

#### N1.3. 9 chức năng, chia 3 nhóm

| Nhóm | Số chức năng | Các chức năng |
|---|---|---|
| Nghệ sĩ | 4 | Đăng bài · Bài đăng của tôi · Sửa nội dung · Xóa bài |
| Mọi người | 4 | Bảng tin · Bài của 1 nghệ sĩ · Thích · Bỏ thích |
| Quản trị viên | 1 | Gỡ bài vi phạm |

Mỗi chức năng là 1 API. Chi tiết từng API: Phần E (thẻ E1 → E9).

#### N1.4. Những việc module Post không làm

| Việc | Ai làm / tình trạng |
|---|---|
| Đăng ký, đăng nhập, xin làm nghệ sĩ, khóa tài khoản | Module User (`docs/user.md`) |
| Đăng bài hát, nghe nhạc | Module Song (`docs/song.md`). Bài đăng không gắn với bài hát nào |
| Bình luận, chia sẻ, theo dõi nghệ sĩ, thông báo khi có bài mới | Chưa có (mục 14) |
| Duyệt bài trước khi hiện | Không có: đăng là hiện ngay |

---

### N2. Một bài đăng gồm những gì? Cất ở đâu?

#### N2.1. Các phần của 1 bài đăng

| Phần | Bắt buộc? | Cất ở đâu | Ghi chú |
|---|---|---|---|
| Nội dung chữ | Có, 1–2000 ký tự | MySQL, bảng `posts` | Sửa được |
| Ảnh | Không, 0–4 ảnh | File ảnh trên ổ đĩa máy chủ, MySQL chỉ cất đường dẫn (bảng `post_images`) | JPG, PNG, WEBP, mỗi ảnh tối đa 2MB. Không sửa được |
| Nghệ sĩ đăng bài | Có | MySQL, bảng `posts` (cột `artist_id`) | Tên, ảnh đại diện lấy từ bảng `users` lúc hiển thị |
| Số lượt thích | Tự có, bắt đầu từ 0 | MySQL, bảng `posts` (cột `like_count`) | |
| Ai đã thích | | MySQL, bảng `post_likes` | Mỗi người 1 dòng |
| Lúc đăng, lần sửa gần nhất | Tự có | MySQL, bảng `posts` | |

#### N2.2. Ba bảng của module Post

Bảng `posts` mỗi dòng là 1 bài:

| `id` | `artist_id` | `content` | `like_count` |
|---|---|---|---|
| 5 | 3 (Mây Chiều) | Tối nay 20:00 mình ra bài mới... | 2 |
| 8 | 8 (Gió Sớm) | Cảm ơn mọi người... | 0 |

Bảng `post_images` mỗi dòng là 1 ảnh của 1 bài, có số thứ tự:

| `post_id` | `position` | `image_url` |
|---|---|---|
| 5 | 0 | `/uploads/posts/0a1b....jpg` |
| 5 | 1 | `/uploads/posts/5e6f....png` |

Bảng `post_likes` mỗi dòng là "1 người đã thích 1 bài":

| `id` | `post_id` | `user_id` |
|---|---|---|
| 1 | 5 | 21 (Lan) |
| 2 | 5 | 34 (Minh) |

Bài 5 có 2 dòng trong `post_likes`, và cột `like_count` của bài 5 cũng là 2. Hai nơi này luôn đi cùng nhau: thêm 1 dòng thích thì cộng 1, xóa 1 dòng thì trừ 1.

#### N2.3. Vì sao bấm thích 2 lần vẫn chỉ tính 1?

Có 3 lớp chặn:

1. **App**: nút tim là nút bật / tắt. Đang đỏ thì bấm là bỏ thích, không phải thích lần nữa.
2. **Server**: trước khi thêm dòng thích, server hỏi "người này đã thích bài này chưa?". Rồi thì thôi, không làm gì, vẫn trả lời "đã thích".
3. **Database**: bảng `post_likes` có luật "cặp (bài, người) không được trùng". Bấm 2 lần nhanh tới mức 2 yêu cầu cùng qua được lớp 2, thì database vẫn chỉ nhận 1 dòng.

---

### N3. SQL thực hành với dữ liệu bài đăng

Mục này giả sử bạn đã đọc `docs/user.md` N4 (SQL từ con số 0).

> **Cẩn thận:** Chỉ chạy các câu dưới trên database ở máy của bạn (`docs/user.md` mục 21.7). Database trên máy chủ thật chứa dữ liệu thật của mọi người. Các câu ở mục này chỉ đọc (`SELECT`), không sửa gì.

#### N3.1. Các bảng liên quan

| Bảng | 1 dòng là | Cột quan trọng |
|---|---|---|
| `posts` | 1 bài đăng | `id`, `artist_id`, `content`, `like_count`, `created_at`, `updated_at` |
| `post_images` | 1 ảnh của 1 bài | `post_id`, `position`, `image_url` |
| `post_likes` | 1 lượt thích | `id`, `post_id`, `user_id`, `created_at` |
| `users` (của module User) | 1 tài khoản, nghệ sĩ cũng nằm ở đây | `id`, `artist_name`, `avatar_url`, `role`, `account_status` |

Đủ các cột và ý nghĩa: mục 6.

#### N3.2. 7 câu SQL hữu ích

**Câu 1.** 20 bài mới nhất, kèm nghệ danh (gần giống trang đầu của bảng tin):

```sql
SELECT p.id, u.artist_name, p.content, p.like_count, p.created_at
FROM posts p
JOIN users u ON u.id = p.artist_id
WHERE u.account_status = 'ACTIVE'
  AND u.role = 'ARTIST'
ORDER BY p.created_at DESC, p.id DESC
LIMIT 20;
```

Đọc: "lấy mã bài, nghệ danh, nội dung, lượt thích, lúc đăng, từ bảng bài đăng nối với bảng tài khoản theo người đăng; chỉ nghệ sĩ còn hoạt động; mới đăng trước; lấy 20 dòng".

**Câu 2.** Các ảnh của bài 5, đúng thứ tự:

```sql
SELECT position, image_url
FROM post_images
WHERE post_id = 5
ORDER BY position;
```

**Câu 3.** Ai đã thích bài 5:

```sql
SELECT u.id, u.username, pl.created_at
FROM post_likes pl
JOIN users u ON u.id = pl.user_id
WHERE pl.post_id = 5
ORDER BY pl.created_at DESC;
```

**Câu 4.** Kiểm tra `like_count` có khớp với số dòng trong `post_likes` không (bình thường không ra dòng nào):

```sql
SELECT p.id, p.like_count, COUNT(pl.id) AS dem_that
FROM posts p
LEFT JOIN post_likes pl ON pl.post_id = p.id
GROUP BY p.id, p.like_count
HAVING p.like_count <> COUNT(pl.id);
```

`LEFT JOIN` giữ lại cả bài chưa ai thích (đếm ra 0). `HAVING` lọc sau khi đã đếm.

**Câu 5.** Mỗi nghệ sĩ đã đăng bao nhiêu bài:

```sql
SELECT u.artist_name, COUNT(p.id) AS so_bai
FROM posts p
JOIN users u ON u.id = p.artist_id
GROUP BY u.id, u.artist_name
ORDER BY so_bai DESC;
```

**Câu 6.** Các bài đã từng được sửa:

```sql
SELECT id, content, created_at, updated_at
FROM posts
WHERE updated_at <> created_at;
```

**Câu 7.** 5 bài nhiều lượt thích nhất:

```sql
SELECT id, content, like_count
FROM posts
ORDER BY like_count DESC
LIMIT 5;
```

#### N3.3. Bài tập (có đáp án)

1. Viết câu đếm xem bài 5 có bao nhiêu ảnh.
2. Viết câu lấy các bài không có ảnh nào.
3. Lan (id 21) đã thích những bài nào?
4. Câu 1 ở N3.2 có điều kiện `u.role = 'ARTIST'`. Bỏ đi thì sai ở trường hợp nào?
5. Chạy `INSERT INTO post_likes (post_id, user_id, created_at) VALUES (5, 21, NOW());` khi Lan đã thích bài 5. MySQL báo gì, vì sao?

**Đáp án**

1. Câu 1:

   ```sql
   SELECT COUNT(*) FROM post_images WHERE post_id = 5;
   ```

2. Câu 2:

   ```sql
   SELECT p.id, p.content
   FROM posts p
   LEFT JOIN post_images i ON i.post_id = p.id
   WHERE i.post_id IS NULL;
   ```

   `LEFT JOIN` giữ cả bài không có ảnh; những bài đó có cột của `post_images` là `NULL`.

3. Câu 3:

   ```sql
   SELECT post_id FROM post_likes WHERE user_id = 21;
   ```

4. Khi quản trị viên đổi 1 nghệ sĩ về người nghe thường: tài khoản vẫn `ACTIVE` nhưng không còn là nghệ sĩ. Thiếu điều kiện này thì bài của người đó vẫn hiện, sai luật (mục 7.3).
5. MySQL báo lỗi trùng, dạng `Duplicate entry '5-21' for key ...uk_post_likes_post_user`. Bảng có luật "cặp (`post_id`, `user_id`) không được trùng" (mục 6.3). Đây chính là lớp chặn thứ 3 ở N2.3.

---

### N4. Theo tính năng "Thích bài" đi xuyên qua 4 file code

Mục này giả sử bạn đã đọc `docs/user.md` N5 (Java từ con số 0).

Lan bấm tim ở bài 5. App gửi `POST /api/posts/5/like` kèm token. Yêu cầu đi lần lượt qua:

| Thứ tự | File | Ví như | Làm gì |
|---|---|---|---|
| 1 | `controller/PostController.java` | Lễ tân | Nhận yêu cầu, lấy số 5 trên đường dẫn, hỏi "ai đang gọi?", chuyển cho người xử lý |
| 2 | `service/PostService.java` | Người xử lý | Kiểm tra bài còn hiện không, đã thích chưa, ghi lượt thích, cộng số |
| 3 | `repository/PostLikeRepository.java` | Thủ kho sổ "ai thích bài nào" | Trả lời "đã thích chưa?", cất dòng mới |
| 4 | `repository/PostRepository.java` | Thủ kho bài đăng | Tìm bài, cộng 1 vào `like_count` |

#### File 1: `controller/PostController.java`, lễ tân

```java
@PostMapping("/{postId}/like")
public ResponseEntity<Map<String, String>> likePost(Authentication authentication,
                                                    @PathVariable Long postId) {
    postService.likePost(me(authentication), postId);
    return ResponseEntity.ok(Map.of("message", "Post liked"));
}
```

| Dòng | Nghĩa |
|---|---|
| `@PostMapping("/{postId}/like")` | "Tôi nhận các yêu cầu `POST` tới `/api/posts/<số>/like`" (phần `/api/posts` ghi ở đầu class) |
| `Authentication authentication` | Thông tin người đang gọi, do bộ kiểm tra token điền sẵn |
| `@PathVariable Long postId` | Lấy số trên đường dẫn (5). Không phải số thì Spring báo `Invalid parameter: postId` |
| `me(authentication)` | Hàm nhỏ trong cùng file: từ email trong token tìm ra id của Lan (21) |
| `Map.of("message", "Post liked")` | Trả lời mã 200, nội dung `{ "message": "Post liked" }` |

#### File 2: `service/PostService.java`, người xử lý

```java
public void likePost(Long userId, Long postId) {
    User user = userRepository.findById(userId)
            .orElseThrow(() -> new IllegalArgumentException("User does not exist"));
    Post post = postRepository.findVisibleById(postId)
            .orElseThrow(() -> new IllegalArgumentException("Post does not exist"));
    if(postLikeRepository.existsByPostIdAndUserId(postId, userId)) {
        return;
    }
    try {
        postLikeRepository.save(new PostLike(post, user));
    } catch(DataIntegrityViolationException e) {
        return;
    }
    postRepository.incrementLikeCount(postId);
}
```

Đọc thành tiếng Việt:

1. `findById(userId)`: tìm tài khoản của Lan. Không có thì báo `User does not exist`.
2. `findVisibleById(postId)`: tìm bài 5, chỉ trong các bài đang hiển thị. Không thấy thì báo `Post does not exist`.
3. `existsByPostIdAndUserId(...)`: hỏi "Lan đã thích bài 5 chưa?". Rồi thì `return`: dừng luôn, không báo lỗi.
4. `save(new PostLike(post, user))`: điền 1 phiếu "Lan thích bài 5" và cất.
5. `catch(DataIntegrityViolationException e)`: database từ chối vì trùng (bấm đúp) thì cũng dừng, coi như đã thích.
6. `incrementLikeCount(postId)`: cộng 1 lượt thích cho bài 5.

`void` nghĩa là hàm không trả gì: lễ tân tự trả câu `Post liked`.

#### File 3: `repository/PostLikeRepository.java`, thủ kho sổ thích

```java
boolean existsByPostIdAndUserId(Long postId, Long userId);
```

Không có dòng code nào viết cách tìm. Spring đọc tên hàm rồi tự viết câu SQL: `existsBy` + `PostId` + `And` + `UserId` nghĩa là "có dòng nào mà `post_id = ?` và `user_id = ?` không?". Hàm `save` thì có sẵn.

#### File 4: `repository/PostRepository.java`, thủ kho bài đăng

```java
@Modifying
@Transactional
@Query("UPDATE Post p SET p.likeCount = p.likeCount + 1 WHERE p.id = :postId")
int incrementLikeCount(@Param("postId") Long postId);
```

Câu lệnh tự viết: "cộng 1 vào lượt thích của bài có id bằng `postId`". Cộng ngay trong database chứ không đọc số lên rồi mới cộng, nên 100 người bấm cùng lúc vẫn được đủ 100 lượt (A2).

Quy luật rút ra: tính năng nào cũng đi theo đúng đường lễ tân (Controller) → người xử lý (Service) → thủ kho (Repository). Muốn tìm luật nghiệp vụ, mở Service. Giải thích kỹ từng file: Phần C (C3, C4, C12, C14).

---

### N5. Tự bấm thử: xem bảng tin, thích, đăng bài

Trang Swagger (`http://157.66.100.87:8080/swagger-ui.html`) không thử được module Post, vì chưa có chỗ dán token. Dùng Postman (cách cài và các bước cơ bản: `docs/user.md` N7.2).

1. **Đăng nhập.** Method `POST`, địa chỉ `http://157.66.100.87:8080/api/auth/login`, tab Body → raw → JSON:
   ```json
   { "email": "<email của bạn>", "password": "<mật khẩu>" }
   ```
   Bấm Send, copy chuỗi `token` trong kết quả.
2. **Dán token.** Ở mọi request tiếp theo: tab Authorization → Auth Type chọn Bearer Token → dán token.
3. **Xem bảng tin.** Method `GET`, địa chỉ `http://157.66.100.87:8080/api/posts?page=0&size=5`. Kết quả có `content` là danh sách bài. Ghi lại `id` của 1 bài.
4. **Thích.** Method `POST`, địa chỉ `http://157.66.100.87:8080/api/posts/<id bài>/like`. Kết quả `Post liked`. Gọi lại bước 3: bài đó có `likedByMe: true`, `likeCount` tăng 1. Bấm Send ở bước 4 lần nữa: vẫn `Post liked`, nhưng `likeCount` không tăng thêm.
5. **Bỏ thích.** Method `DELETE`, cùng địa chỉ bước 4. Kết quả `Post unliked`.
6. **Đăng bài** (chỉ tài khoản nghệ sĩ). Method `POST`, địa chỉ `http://157.66.100.87:8080/api/artist/posts`, tab Body → form-data:
   - Dòng 1: Key `content`, kiểu Text, Value `Thử đăng bài`.
   - Dòng 2: Key `images`, đổi kiểu sang **File**, chọn 1 ảnh JPG dưới 2MB.

   Bấm Send. Kết quả là bài vừa đăng, có `imageUrls` gồm 1 đường dẫn. Dán `http://157.66.100.87:8080` + đường dẫn đó vào trình duyệt để xem ảnh. Tài khoản người nghe gọi bước này nhận 403.
7. **Xóa bài vừa đăng.** Method `DELETE`, địa chỉ `http://157.66.100.87:8080/api/artist/posts/<id bài vừa đăng>`. Kết quả `Post has been deleted`.

Kịch bản test đầy đủ (3 tài khoản, ảnh sai, bài của nghệ sĩ bị khóa...): mục 10. Thẻ từng API kèm mọi lỗi: Phần E.

> **Cẩn thận:** Đây là máy chủ thật, bài đăng hiện ngay với mọi người. Đăng thử xong thì xóa (bước 7). Đừng bấm Send hàng trăm lần liên tục: bạn sẽ bị chặn tạm (lỗi 429).

---

### N6. Từ điển "đời thường ↔ kỹ thuật" của module Post

| Từ kỹ thuật | Nghĩa đời thường |
|---|---|
| Post (bài đăng) | 1 bài viết ngắn của nghệ sĩ, có chữ và ảnh |
| Feed (bảng tin) | Danh sách bài đăng của mọi nghệ sĩ, mới nhất trước |
| `content` | Chữ trong bài |
| `imageUrls` | Danh sách địa chỉ ảnh của bài trên máy chủ |
| `artistName`, `artistAvatarUrl` | Nghệ danh và ảnh đại diện của người đăng |
| Like (thích) | Bấm tim |
| `likeCount` | Tổng số tim |
| `likedByMe` | "Tôi đã bấm tim bài này chưa?" |
| `updatedAt` khác `createdAt` | Bài đã được sửa ("đã chỉnh sửa") |
| form-data | Cách gửi kèm file, giống 1 bì thư nhiều ngăn: ngăn chữ (nội dung) và các ngăn ảnh |
| Phân trang (`page`, `size`) | Chia danh sách dài thành từng trang 20 bài, cuộn tới đâu tải tới đó |
| 403 | "Tôi biết bạn là ai, nhưng bạn không được làm việc này" (người nghe cố đăng bài) |
| Ràng buộc duy nhất (UNIQUE) | Luật "không được trùng" do chính database canh |

---

## PHẦN A — KIẾN THỨC NỀN RIÊNG CHO MODULE POST

Module Post dùng lại gần như toàn bộ kiến thức đã giải thích ở 3 tài liệu kia:

| Kiến thức | Đọc ở |
|---|---|
| HTTP, JSON, form-data, bean, các tầng, JPA cơ bản, `@Transactional`, Redis, validation, xử lý lỗi, Spring Security, JWT, `@PreAuthorize` | `docs/user.md` Phần A |
| Quan hệ giữa các bảng, tải lười (LAZY) và N+1, JPQL `@Query`, phân trang, `@Modifying`, `@PrePersist`, upload file bằng `@ModelAttribute`, Builder | `docs/song.md` Phần A |
| Ràng buộc duy nhất nhiều cột, xóa hàng loạt và `flush()`, getter tên `is...` | `docs/playlist.md` A2, A5, A7 |

Phần A ở đây chỉ giải thích 8 điều module Post dùng thêm hoặc dùng theo cách khác. Mỗi mục lấy ví dụ từ code thật.

Chưa từng học lập trình: đọc Phần N của `docs/user.md` và Phần N của tài liệu này trước.

---

### A1. Lưu danh sách ảnh bằng `@ElementCollection`

1 bài có 0–4 ảnh, mỗi ảnh chỉ là 1 chuỗi đường dẫn. Có 2 cách lưu:

| Cách | Khi nào dùng | Ví dụ trong dự án |
|---|---|---|
| Entity riêng (`@Entity` + `@ManyToOne`) | Mỗi phần tử có nhiều thông tin, có `id` riêng, cần repository riêng | `PlaylistSong` (có `added_at`, `docs/playlist.md` A1) |
| `@ElementCollection` | Mỗi phần tử là 1 giá trị đơn giản (chuỗi, số), luôn đi cùng "chủ" của nó | Danh sách ảnh của `Post` |

```java
@ElementCollection
@CollectionTable(name = "post_images", joinColumns = @JoinColumn(name = "post_id"))
@OrderColumn(name = "position")
@Column(name = "image_url", nullable = false)
private List<String> imageUrls = new ArrayList<>();
```

| Annotation | Nghĩa |
|---|---|
| `@ElementCollection` | "Đây là danh sách giá trị, lưu ở 1 bảng phụ, Hibernate tự quản lý". Không cần class `PostImage`, không cần repository |
| `@CollectionTable(name = "post_images", joinColumns = @JoinColumn(name = "post_id"))` | Tên bảng phụ, và cột trỏ về bài (`post_id`) |
| `@OrderColumn(name = "position")` | Thêm cột `position` (0, 1, 2, 3) để giữ đúng thứ tự ảnh. Thiếu nó, MySQL có thể trả ảnh theo thứ tự bất kỳ |
| `@Column(name = "image_url", nullable = false)` | Cột chứa đường dẫn ảnh |

Hệ quả cần biết:

- Lưu bài (`save(post)`) là Hibernate tự `INSERT` thêm các dòng `post_images`. Xóa bài (`delete(post)`) là Hibernate tự xóa các dòng đó trước.
- Danh sách ảnh cũng tải lười: chỉ khi code gọi `post.getImageUrls()` mới chạy câu `SELECT` vào `post_images` (A3 của `docs/song.md`).
- Không tìm được "ảnh nào thuộc bài nào" bằng repository riêng, nhưng module này không cần.

---

### A2. Đếm lượt thích: bảng `post_likes` cộng cột `like_count`

Có 2 câu hỏi khác nhau về lượt thích:

| Câu hỏi | Trả lời bằng | Vì sao |
|---|---|---|
| "Tôi đã thích bài này chưa?" | Bảng `post_likes` (ai thích bài nào) | Cần biết từng người |
| "Bài này có bao nhiêu lượt thích?" | Cột `posts.like_count` | Đếm lại `COUNT(*)` cho từng bài mỗi lần mở bảng tin thì tốn; cất sẵn 1 con số thì chỉ việc đọc |

Cất 1 thông tin ở 2 nơi gọi là **phi chuẩn hóa** (denormalization): đọc nhanh hơn, đổi lại phải giữ 2 nơi khớp nhau. Module này giữ khớp bằng cách: thêm được 1 dòng thích thì mới cộng, xóa được 1 dòng thì mới trừ (C12).

Cộng, trừ bằng 1 câu `UPDATE` chạy thẳng trong database:

```java
@Modifying
@Transactional
@Query("UPDATE Post p SET p.likeCount = p.likeCount + 1 WHERE p.id = :postId")
int incrementLikeCount(@Param("postId") Long postId);
```

Vì sao không làm kiểu "đọc bài lên, `likeCount + 1`, rồi `save`"?

| Thời điểm | Request của Lan | Request của Minh |
|---|---|---|
| 1 | Đọc bài: `likeCount = 12` | Đọc bài: `likeCount = 12` |
| 2 | Tính 12 + 1 = 13, lưu | Tính 12 + 1 = 13, lưu |
| Kết quả | 13 (mất 1 lượt) | |

`UPDATE ... SET like_count = like_count + 1` thì MySQL tự xếp hàng 2 câu, kết quả đúng 14. Cùng kỹ thuật với lượt nghe bài hát (`docs/song.md` A6).

Câu trừ có thêm điều kiện `AND p.likeCount > 0` để số không bao giờ âm.

---

### A3. Thích "gọi lại vô hại" (idempotent) và bắt lỗi trùng

Một thao tác idempotent là gọi 1 lần hay 10 lần đều cho cùng kết quả. Thích và bỏ thích ở đây đều như vậy:

- Đã thích rồi, gọi thích lần nữa: trả 200 `Post liked`, không đổi gì.
- Chưa thích, gọi bỏ thích: trả 200 `Post unliked`, không đổi gì.

Lợi ích: app không phải lo bấm đúp, mạng chập chờn gửi lại 2 lần, hay 2 tab cùng bấm.

Trường hợp khó nhất là bấm đúp: 2 request tới gần như cùng lúc, cả 2 đều hỏi "đã thích chưa?" và cùng nhận "chưa". Lúc đó ràng buộc UNIQUE của bảng chặn request thứ hai:

```java
try {
    postLikeRepository.save(new PostLike(post, user));
} catch(DataIntegrityViolationException e) {
    return;
}
```

- `DataIntegrityViolationException`: lỗi Spring ném ra khi database từ chối vì vi phạm ràng buộc (trùng UNIQUE, khóa ngoại...).
- Bắt lỗi rồi `return`: coi như đã thích, không cộng thêm.

Vì sao hàm `likePost` cố ý không có `@Transactional`? Nếu có, lỗi trùng sẽ đánh dấu cả transaction "phải hoàn tác"; dù đã bắt lỗi, cuối hàm Spring vẫn hoàn tác và ném lỗi khác, frontend nhận 500. Không có `@Transactional` thì `save` và `incrementLikeCount` mỗi câu tự chạy transaction riêng của nó, lỗi trùng bắt được bình thường. Đổi lại: nếu `save` xong mà `incrementLikeCount` lỗi (rất hiếm) thì `like_count` thiếu 1 (mục 14).

So với module Playlist: thêm bài trùng vào playlist thì báo lỗi `Song is already in this playlist` (người dùng cần biết). Thích trùng thì im lặng cho qua (kết quả người dùng muốn đã đạt được).

---

### A4. Điều kiện "bài đang hiển thị" viết 1 lần, dùng nhiều chỗ

```java
String VISIBLE_CONDITION =
        "p.artist.accountStatus = com.winhmm.myspotify.enums.AccountStatus.ACTIVE "
                + "AND p.artist.role = com.winhmm.myspotify.enums.Role.ARTIST";
```

- Khai báo trong `interface PostRepository`: biến trong interface tự là hằng số (`public static final`).
- Ghép vào 3 câu truy vấn: `findVisible`, `findVisibleByArtist`, `findVisibleById`. Muốn đổi luật thì sửa 1 chỗ.
- `p.artist.accountStatus`: JPQL đi theo quan hệ `artist` sang bảng `users` (Hibernate tự `JOIN`).
- Giá trị enum phải viết đầy đủ tên package (`com.winhmm.myspotify.enums.AccountStatus.ACTIVE`) vì JPQL không biết các dòng `import` của Java.
- Câu đứng sau điều kiện này phải có dấu cách ở đầu, vì chuỗi kết thúc không có dấu cách.

Cùng cách làm với `SongRepository.PUBLISHED_CONDITION` (`docs/song.md` C5.1).

---

### A5. Lấy `likedByMe` cho cả trang bằng 1 câu `IN`

Mỗi bài trả về có `likedByMe`. Hỏi từng bài "Lan đã thích chưa?" thì 20 bài là 20 câu SQL. Module này hỏi 1 câu cho cả trang:

```java
@Query("SELECT pl.post.id FROM PostLike pl WHERE pl.user.id = :userId AND pl.post.id IN :postIds")
List<Long> findLikedPostIds(@Param("userId") Long userId, @Param("postIds") Collection<Long> postIds);
```

| Bước | Ví dụ |
|---|---|
| Lấy id các bài trong trang | `[8, 5, 4, 2]` |
| Hỏi 1 câu: "trong 4 bài này, Lan đã thích bài nào?" | `[5, 2]` |
| Đổi kết quả thành `Set` (tập hợp) | `{5, 2}` |
| Với từng bài, `likedPostIds.contains(post.getId())` | 8: `false`, 5: `true`, 4: `false`, 2: `true` |

- `SELECT pl.post.id`: chỉ lấy 1 cột (id bài), không lấy cả object `PostLike`.
- `IN :postIds`: so với cả danh sách. Danh sách rỗng thì câu `IN ()` sai cú pháp ở 1 số database, nên code kiểm tra rỗng trước và trả tập rỗng luôn.
- `Set` thay vì `List`: `contains` trên `HashSet` gần như tức thì, trên `List` phải dò từng phần tử.

---

### A6. Phân trang: `Pageable`, sắp xếp 2 cột, tự điều chỉnh tham số

```java
private Pageable pageable(int page, int size) {
    int safePage = Math.max(page, 0);
    int safeSize = Math.min(Math.max(size, 1), MAX_PAGE_SIZE);
    return PageRequest.of(safePage, safeSize,
            Sort.by(Sort.Order.desc("createdAt"), Sort.Order.desc("id")));
}
```

| Dòng | Nghĩa |
|---|---|
| `Math.max(page, 0)` | Trang âm thành trang 0 |
| `Math.min(Math.max(size, 1), MAX_PAGE_SIZE)` | Ép `size` vào khoảng 1 → 50 |
| `Sort.Order.desc("createdAt")` | Mới đăng trước |
| `Sort.Order.desc("id")` | 2 bài cùng thời điểm thì bài có id lớn hơn trước. Không có cột thứ 2 này, 2 bài cùng giờ có thể đổi chỗ giữa 2 lần tải, làm 1 bài bị lặp hoặc bị sót khi lật trang |

Truyền `Pageable` vào hàm repository có kiểu trả về `Page<Post>` là Spring tự thêm `ORDER BY`, `LIMIT`, `OFFSET` và chạy thêm 1 câu `COUNT` để biết tổng số bài (`docs/song.md` A5).

---

### A7. 1 Service, 3 Controller theo 3 nhóm người gọi

```java
@PreAuthorize("hasRole('ARTIST')")
@RestController
@RequestMapping("/api/artist/posts")
public class ArtistPostController {
```

| Controller | Đường dẫn | `@PreAuthorize` ở đầu class |
|---|---|---|
| `ArtistPostController` | `/api/artist/posts` | `hasRole('ARTIST')` |
| `PostController` | `/api/posts` | Không có: ai đăng nhập cũng được |
| `AdminPostController` | `/api/admin/posts` | `hasRole('ADMIN')` |

- Ghi `@PreAuthorize` ở đầu class là áp dụng cho mọi hàm trong class. Thêm API mới vào `ArtistPostController` thì tự có lớp chặn role, không sợ quên.
- Nhìn đường dẫn là biết ai gọi được: cùng quy ước với module Song (`/api/artist/songs`, `/api/admin/songs`).
- Cả 3 dùng chung 1 `PostService`: luật nghiệp vụ nằm 1 chỗ.
- Role được nạp lại từ MySQL mỗi request (`docs/user.md` C10), nên Admin vừa đổi 1 nghệ sĩ về người nghe thì request sau của người đó bị chặn ngay.
- Kiểm tra mẫu dữ liệu (`@Valid`) chạy trước kiểm tra role: người nghe gửi body sai tới API nghệ sĩ nhận 400 chứ không phải 403.

---

### A8. Nhận nhiều file và dọn file khi lỗi

```java
@Size(max = 4, message = "Maximum 4 images")
private List<MultipartFile> images = new ArrayList<>();
```

- Frontend gửi nhiều phần cùng tên `images`, Spring gom thành 1 danh sách đúng thứ tự gửi.
- `= new ArrayList<>()`: không gửi ảnh nào thì danh sách rỗng, không phải `null`.
- `@Size(max = 4)` đếm mọi phần, kể cả phần rỗng (Postman có dòng `images` nhưng chưa chọn file). Service lọc phần rỗng rồi đếm lại.

Lưu nhiều file là việc "nửa chừng": lưu được ảnh 1, 2 rồi ảnh 3 sai loại. `@Transactional` chỉ hoàn tác được database, không xóa được file đã ghi xuống ổ đĩa. Nên code tự dọn:

```java
List<String> savedUrls = new ArrayList<>();
try {
    for(MultipartFile image : realImages) {
        savedUrls.add(fileStorageService.saveImage(image, IMAGE_FOLDER));
    }
    Post post = postRepository.save(new Post(artist, content.trim(), savedUrls));
    return PostMapper.toPostResponse(post, false);
} catch(RuntimeException e) {
    for(String url : savedUrls) {
        fileStorageService.delete(url);
    }
    throw e;
}
```

- `savedUrls` ghi lại những ảnh đã lưu thành công.
- Lỗi ở bất kỳ đâu trong `try` (ảnh sai, lưu database lỗi): xóa đúng những ảnh đó, rồi `throw e` để lỗi gốc vẫn tới frontend.
- Cùng khuôn "lưu mới, lỗi thì xóa mới" của đổi ảnh đại diện (`docs/user.md` C18.3) và đăng bài hát (`docs/song.md` C13.2).

---

## PHẦN B — NGHIỆP VỤ VÀ API

Phần này mô tả module làm gì, theo luật nào, dữ liệu cất ra sao, mà không cần đọc code. Gặp từ lạ: tra mục 3, Phần A của tài liệu này, hoặc Phần A của `docs/user.md`, `docs/song.md`. Muốn xem đoạn code thật tương ứng: Phần C. Chi tiết từng API (gửi gì, nhận gì, mọi lỗi): Phần E.

---

## 2. MODULE POST GIẢI QUYẾT BÀI TOÁN GÌ?

### 2.1. Một câu

> Cho nghệ sĩ đăng những bài viết ngắn kèm tối đa 4 ảnh (giống đăng bài trên Facebook) để trò chuyện với người nghe; mọi người đọc bài trên bảng tin và bấm thích; quản trị viên gỡ bài vi phạm.

Module Post không liên quan tới bài hát: bài đăng không gắn với bài hát nào, không có bước duyệt.

### 2.2. Câu chuyện minh họa

1. Nghệ sĩ **Mây Chiều** sắp ra bài hát mới. Mây Chiều vào mục "Đăng bài", gõ *"Tối nay 20:00 mình ra bài mới "Chiều Mưa". Mọi người nhớ nghe nhé!"*, chọn 2 ảnh (ảnh bìa đĩa và ảnh hậu trường), bấm Đăng.
2. Bài hiện ngay trên bảng tin của mọi người, không chờ ai duyệt.
3. **Lan** (người nghe) mở bảng tin, thấy bài của Mây Chiều đứng đầu, bấm tim. Tim đỏ, số lượt thích tăng 1.
4. Lan lỡ tay bấm tim 2 lần rất nhanh: lượt thích vẫn chỉ tăng 1.
5. Mây Chiều phát hiện viết nhầm giờ, bấm Sửa, đổi thành 21:00. Ảnh giữ nguyên; bài hiện thêm dòng "(đã chỉnh sửa)". Lượt thích của Lan vẫn còn.
6. Lan bấm vào tên Mây Chiều, mở trang nghệ sĩ: tab "Bài hát" (module Song) và tab "Bài đăng" chỉ có bài của Mây Chiều.
7. Nghệ sĩ **Gió Sớm** đăng 1 bài có lời lẽ xúc phạm. Quản trị viên thấy trên bảng tin, bấm "Gỡ bài". Bài biến mất với mọi người, ảnh bị xóa khỏi máy chủ.
8. Quản trị viên khóa tài khoản của Gió Sớm. Mọi bài còn lại của Gió Sớm tự ẩn khỏi bảng tin (chưa bị xóa). Mở khóa thì tự hiện lại.
9. Mây Chiều xóa 1 bài cũ. Bài, ảnh và mọi lượt thích của bài đó bị xóa hẳn.

### 2.3. Ai làm được gì

| Vai | Làm được gì trong module Post |
|---|---|
| Nghệ sĩ (`ARTIST`) | Mọi việc của người nghe, cộng thêm: đăng bài, xem danh sách bài của mình, sửa nội dung, xóa bài của chính mình |
| Người nghe (`USER`) | Xem bảng tin, xem bài của 1 nghệ sĩ, thích / bỏ thích |
| Quản trị viên (`ADMIN`) | Mọi việc của người nghe, cộng thêm: gỡ (xóa hẳn) bất kỳ bài nào. Không đăng bài, không sửa bài của người khác |
| Chưa đăng nhập | Không làm được gì (401) |

### 2.4. Bảy quy tắc cốt lõi

1. **Chỉ nghệ sĩ đang hoạt động mới đăng bài.** Người nghe muốn đăng bài thì phải xin làm nghệ sĩ (`docs/user.md` mục 13).
2. **Mỗi bài: 1–2000 ký tự nội dung, 0–4 ảnh** (JPG, PNG, WEBP, mỗi ảnh tối đa 2MB).
3. **Đăng xong hiện ngay**, không có bước duyệt.
4. **Chỉ sửa được nội dung, không sửa được ảnh.** Chỉ chủ bài sửa và xóa được.
5. **Mỗi người thích 1 bài tối đa 1 lần.** Bấm thích lần 2, bỏ thích khi chưa thích: không báo lỗi, không đổi số.
6. **Bài của nghệ sĩ bị khóa hoặc mất quyền nghệ sĩ tự ẩn** (không bị xóa), và không thích được.
7. **Xóa là xóa hẳn**: bài, ảnh, lượt thích. Nghệ sĩ xóa bài của mình; quản trị viên gỡ bài của bất kỳ ai.

---

## 3. TỪ ĐIỂN THUẬT NGỮ

Các thuật ngữ chung (API, endpoint, JSON, token, 400 / 401 / 403, Controller, Service, Repository, Entity, DTO...) đã giải thích trong `docs/song.md` mục 3. Dưới đây chỉ là thuật ngữ thêm của module Post.

### 3.1. Thuật ngữ kỹ thuật dùng trong tài liệu

| Thuật ngữ | Giải thích dễ hiểu |
|---|---|
| form-data (`multipart/form-data`) | Kiểu body dùng khi có gửi file (ở đây là ảnh). JSON không chứa được file |
| `@ElementCollection` | Cách lưu 1 danh sách giá trị đơn giản (ở đây là danh sách đường dẫn ảnh) vào 1 bảng phụ mà không cần viết entity riêng (A1) |
| Bảng phụ `post_images` | Bảng chứa ảnh của từng bài, mỗi dòng 1 ảnh, có cột thứ tự `position` |
| Cột đếm `like_count` | Số lượt thích cất sẵn trong bảng `posts`, để không phải đếm lại mỗi lần đọc bảng tin (A2) |
| UNIQUE | Ràng buộc "không được trùng". Cặp (`post_id`, `user_id`) là UNIQUE: 1 người chỉ có 1 dòng thích cho 1 bài |
| Idempotent (gọi lại vô hại) | Gọi 1 lần hay nhiều lần cho cùng kết quả. Thích và bỏ thích của module này là idempotent (A3) |
| Phân trang | Chia danh sách dài thành từng "trang" 20 bài, mỗi lần chỉ tải 1 trang (A6) |

### 3.2. Thuật ngữ nghiệp vụ của module

| Thuật ngữ | Giải thích |
|---|---|
| Bài đăng (post) | 1 bài viết ngắn của nghệ sĩ, có nội dung chữ và 0–4 ảnh |
| Bảng tin (feed) | Danh sách bài đăng của mọi nghệ sĩ đang hoạt động, mới nhất trước |
| Chủ bài | Nghệ sĩ đã đăng bài đó (`artistId`) |
| Bài đang hiển thị | Bài có chủ bài đang hoạt động (`ACTIVE`) và còn là nghệ sĩ (`ARTIST`). Chỉ những bài này hiện trên bảng tin và thích được |
| Lượt thích (like) | 1 người bấm tim cho 1 bài |
| `likedByMe` | Người đang xem đã thích bài này chưa. Mỗi người xem thấy giá trị khác nhau |
| Gỡ bài | Quản trị viên xóa hẳn 1 bài vi phạm |
| "(đã chỉnh sửa)" | Bài có `updatedAt` khác `createdAt`: nội dung đã được sửa ít nhất 1 lần |

---

## 4. DANH SÁCH CHỨC NĂNG VÀ API

Base URL server: `http://157.66.100.87:8080`. Mọi API đều cần header `Authorization: Bearer <token>`.

| # | Chức năng | Method | URL | Body | Ai gọi | Trả về |
|---|---|---|---|---|---|---|
| 1 | Đăng bài | POST | `/api/artist/posts` | form-data `content`, `images` | `ARTIST` | 1 bài |
| 2 | Bài đăng của tôi | GET | `/api/artist/posts?page=0&size=20` | — | `ARTIST` | 1 trang bài |
| 3 | Sửa nội dung | PUT | `/api/artist/posts/{postId}` | JSON `content` | `ARTIST`, bài của mình | 1 bài |
| 4 | Xóa bài của tôi | DELETE | `/api/artist/posts/{postId}` | — | `ARTIST`, bài của mình | `{ "message": "Post has been deleted" }` |
| 5 | Bảng tin | GET | `/api/posts?page=0&size=20` | — | Đã đăng nhập | 1 trang bài |
| 6 | Bài của 1 nghệ sĩ | GET | `/api/posts/artists/{artistId}?page=0&size=20` | — | Đã đăng nhập | 1 trang bài |
| 7 | Thích | POST | `/api/posts/{postId}/like` | — | Đã đăng nhập | `{ "message": "Post liked" }` |
| 8 | Bỏ thích | DELETE | `/api/posts/{postId}/like` | — | Đã đăng nhập | `{ "message": "Post unliked" }` |
| 9 | Gỡ bài vi phạm | DELETE | `/api/admin/posts/{postId}` | — | `ADMIN` | `{ "message": "Post has been removed" }` |

Mỗi API có 1 thẻ chi tiết ở Phần E, cùng số thứ tự với bảng trên (dòng 1 là E1, dòng 9 là E9).

Các API của module khác mà frontend sẽ dùng kèm:

| Mục đích | API | Tài liệu |
|---|---|---|
| Biết người đang xem là ai, role gì (hiện nút Đăng bài cho `ARTIST`, nút Gỡ bài cho `ADMIN`) | `GET /api/users/me/profile` | `docs/user.md` E7 |
| Trang nghệ sĩ: tên, ảnh, giới thiệu, bài hát | `GET /api/songs/artists/{artistId}` | `docs/song.md` E5 |
| Người nghe xin làm nghệ sĩ để được đăng bài | `POST /api/users/me/artist-request` | `docs/user.md` E16 |

---

## 5. KIẾN TRÚC VÀ VỊ TRÍ CÁC FILE

### 5.1. Các tầng

1 request đi từ trên xuống dưới qua các tầng:

| Thứ tự | Tầng | Làm gì |
|---|---|---|
| 1 | Frontend (web / app / Postman) | Gửi request HTTP (JSON hoặc form-data), kèm token |
| 2 | Tầng bảo mật | Đọc token (JWT) → kiểm tra phiên (Redis) → giới hạn tần suất. Cả 3 đường dẫn `/api/artist/posts/**`, `/api/posts/**`, `/api/admin/posts/**` đều bắt buộc đăng nhập |
| 3 | 3 Controller | Nhận request, kiểm tra hình thức dữ liệu (`@Valid`), kiểm tra role (`@PreAuthorize`), lấy id người gọi từ token, gọi Service, trả JSON |
| 4 | `PostService` | Logic nghiệp vụ: nghệ sĩ còn hoạt động không, bài có phải của người gọi, tối đa 4 ảnh, lưu / xóa ảnh, thích 1 lần |
| 5 | Repository | `PostRepository` (bảng `posts`, `post_images`), `PostLikeRepository` (bảng `post_likes`), `UserRepository` (bảng `users`) |
| 6 | Nơi lưu | MySQL (`posts`, `post_images`, `post_likes`, `users`), ổ đĩa (ảnh bài đăng) |

Vì sao có 3 Controller? Mỗi Controller ứng với 1 nhóm người gọi, ghi `@PreAuthorize` 1 lần ở đầu class là chặn được cả nhóm (A8).

### 5.2. Danh sách file của module

Thư mục gốc: `src/main/java/com/winhmm/myspotify/`.

| Thư mục | File | Vai trò |
|---|---|---|
| `controller/` | `ArtistPostController.java` | 4 API của nghệ sĩ (E1 → E4) |
| | `PostController.java` | 4 API của mọi người (E5 → E8) |
| | `AdminPostController.java` | 1 API của quản trị viên (E9) |
| `service/` | `PostService.java` | Toàn bộ nghiệp vụ bài đăng |
| `repository/` | `PostRepository.java` | Truy vấn bảng `posts` (và ảnh đi kèm) |
| | `PostLikeRepository.java` | Truy vấn bảng `post_likes` |
| `entity/` | `Post.java` | Ánh xạ bảng `posts`, kèm danh sách ảnh (`post_images`) |
| | `PostLike.java` | Ánh xạ bảng `post_likes` |
| `mapper/` | `PostMapper.java` | Đổi `Post` sang `PostResponse`, đổi 1 trang `Post` sang `PageResponse` |
| `dto/post/` | `CreatePostRequest.java` | Dữ liệu đăng bài (form-data) |
| | `UpdatePostRequest.java` | Dữ liệu sửa nội dung (JSON) |
| | `PostResponse.java` | 1 bài đăng trả về frontend |

Các file dùng chung với module khác mà module Post phụ thuộc:

| File | Vai trò với module Post |
|---|---|
| `entity/User.java` | Chủ bài và người thích đều là 1 `User`. Nghệ danh (`artistName`), ảnh đại diện (`avatarUrl`) lấy ở đây |
| `dto/song/PageResponse.java` | Khuôn 1 trang dữ liệu, dùng chung với module Song (nằm trong thư mục của module Song) |
| `service/FileStorageService.java` | Kiểm tra, lưu, xóa ảnh (thư mục `posts`) |
| `service/UserService.java` | Lấy tài khoản từ email trong token |
| `exception/GlobalExceptionHandler.java` | Đổi mọi lỗi thành JSON `{ "message": "..." }` |
| `config/SecurityConfig.java` | Bắt buộc đăng nhập, bật `@PreAuthorize` |

### 5.3. Ai gọi ai

| Ai gọi | Gọi ai | Để làm gì |
|---|---|---|
| `ArtistPostController`, `PostController` | `UserService` | Đổi email trong token thành id người gọi |
| Cả 3 Controller | `PostService` | Mọi nghiệp vụ |
| `PostService` | `PostRepository` | MySQL, bảng `posts`, `post_images` |
| `PostService` | `PostLikeRepository` | MySQL, bảng `post_likes` |
| `PostService` | `UserRepository` | MySQL, bảng `users` |
| `PostService` | `FileStorageService` | Ổ đĩa (ảnh bài đăng) |
| `PostService` | `PostMapper` | Đổi sang DTO |

`AdminPostController` không cần biết id của quản trị viên (gỡ bài không ghi lại ai gỡ), nên không gọi `UserService`.

### 5.4. Hành trình của 1 request

Ví dụ: Lan gửi `POST /api/posts/5/like` để thích bài 5.

1. Request tới server (cổng 8080).
2. `JwtAuthenticationFilter`: đọc token → email của Lan → kiểm tra phiên trong Redis, nạp role mới nhất từ MySQL. Token sai, hết hạn, hoặc tài khoản vừa đăng nhập nơi khác → 401.
3. `RateLimitFilter`: quá 100 request / 60 giây → 429.
4. `SecurityConfig`: `/api/posts/**` bắt buộc đăng nhập, không cần role cụ thể.
5. `PostController.likePost(...)`:
   - `postId = 5` lấy từ đường dẫn. Không phải số → 400 `Invalid parameter: postId`.
   - Id của Lan (21) lấy từ email trong token.
   - Gọi `postService.likePost(21, 5)`.
6. `PostService.likePost`:
   - Tìm tài khoản 21. Không có → 400 `User does not exist`.
   - Tìm bài 5 trong các bài đang hiển thị. Không có → 400 `Post does not exist`.
   - Lan đã thích bài 5 chưa? Rồi → dừng, không làm gì.
   - `INSERT` 1 dòng `post_likes` (5, 21). Bị trùng do bấm đúp → dừng, không làm gì.
   - `UPDATE posts SET like_count = like_count + 1 WHERE id = 5`.
7. Controller trả 200 `{ "message": "Post liked" }`.

---

## 6. DỮ LIỆU: MYSQL VÀ Ổ ĐĨA

### 6.1. Bảng `posts`

Mỗi dòng = 1 bài đăng.

| Cột | Kiểu | Bắt buộc | Ý nghĩa |
|---|---|---|---|
| `id` | BIGINT, tự tăng | Có | Mã bài |
| `artist_id` | BIGINT → `users.id` | Có | Nghệ sĩ đăng bài (trong Java tên là `artist`) |
| `content` | TEXT | Có | Nội dung, tối đa 2000 ký tự (giới hạn nằm ở DTO, không nằm ở cột) |
| `like_count` | INT | Có | Số lượt thích, bắt đầu từ 0 |
| `created_at` | DATETIME(6) | Có | Lúc đăng, không bao giờ đổi |
| `updated_at` | DATETIME(6) | Có | Lần sửa gần nhất. Lúc đăng bằng đúng `created_at` |

Có 1 index `idx_posts_created_at` trên `created_at`: bảng tin luôn lấy bài mới nhất trước, index giúp MySQL không phải sắp xếp cả bảng mỗi lần.

Ví dụ dữ liệu:

| `id` | `artist_id` | `content` | `like_count` | `created_at` | `updated_at` |
|---|---|---|---|---|---|
| 5 | 3 | Tối nay 20:00 mình ra bài mới... | 12 | 2026-11-30 09:00:00 | 2026-11-30 09:00:00 |
| 8 | 8 | Cảm ơn mọi người... | 0 | 2026-11-30 10:30:00 | 2026-11-30 10:45:12 |

Bài 8 đã được sửa lúc 10:45, nên `updated_at` khác `created_at`.

### 6.2. Bảng `post_images`

Mỗi dòng = 1 ảnh của 1 bài. Bảng này không có entity riêng: Hibernate tự quản lý qua danh sách `imageUrls` của `Post` (A1).

| Cột | Kiểu | Bắt buộc | Ý nghĩa |
|---|---|---|---|
| `post_id` | BIGINT → `posts.id` | Có | Bài chứa ảnh |
| `position` | INT | Có | Thứ tự ảnh trong bài: 0, 1, 2, 3 |
| `image_url` | VARCHAR(255) | Có | Đường dẫn ảnh, dạng `/uploads/posts/<tên ngẫu nhiên>.jpg` |

Khóa chính là cặp (`post_id`, `position`). Ví dụ bài 5 có 2 ảnh:

| `post_id` | `position` | `image_url` |
|---|---|---|
| 5 | 0 | `/uploads/posts/0a1b....jpg` |
| 5 | 1 | `/uploads/posts/5e6f....png` |

Bài không có ảnh thì không có dòng nào ở đây.

### 6.3. Bảng `post_likes`

Mỗi dòng = 1 người đã thích 1 bài.

| Cột | Kiểu | Bắt buộc | Ý nghĩa |
|---|---|---|---|
| `id` | BIGINT, tự tăng | Có | Mã dòng |
| `post_id` | BIGINT → `posts.id` | Có | Bài được thích |
| `user_id` | BIGINT → `users.id` | Có | Người thích |
| `created_at` | DATETIME(6) | Có | Lúc thích |

Ràng buộc: `UNIQUE (post_id, user_id)` tên `uk_post_likes_post_user`. 1 người chỉ có tối đa 1 dòng cho 1 bài; đây là lớp chặn cuối cùng khi bấm thích 2 lần đúng cùng lúc (mục 12). Ràng buộc này cũng tạo sẵn index bắt đầu bằng `post_id`, nên tìm lượt thích của 1 bài rất nhanh.

Vì sao vừa có bảng `post_likes` vừa có cột `like_count`? Bảng trả lời "ai đã thích" (để điền `likedByMe`), cột trả lời "bao nhiêu người thích" mà không phải đếm lại mỗi lần đọc bảng tin (A2).

### 6.4. Quan hệ giữa các bảng

| Quan hệ | Nối bằng cột | Nghĩa |
|---|---|---|
| `users` 1 – N `posts` | `posts.artist_id` | 1 nghệ sĩ có nhiều bài |
| `posts` 1 – N `post_images` | `post_images.post_id` | 1 bài có 0–4 ảnh |
| `posts` 1 – N `post_likes` | `post_likes.post_id` | 1 bài có nhiều lượt thích |
| `users` 1 – N `post_likes` | `post_likes.user_id` | 1 người thích nhiều bài |

Gộp lại: `users` và `posts` vừa có quan hệ "đăng bài" (1 – N), vừa có quan hệ "thích" (nhiều – nhiều, nối qua `post_likes`).

### 6.5. Câu SQL tạo bảng (tham khảo)

Máy local dùng `ddl-auto=update` nên Hibernate tự tạo 3 bảng ở lần chạy đầu. SQL tương đương (gần đúng):

```sql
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

CREATE TABLE post_images (
    post_id   BIGINT       NOT NULL,
    position  INT          NOT NULL,
    image_url VARCHAR(255) NOT NULL,
    PRIMARY KEY (post_id, position),
    FOREIGN KEY (post_id) REFERENCES posts (id)
);

CREATE TABLE post_likes (
    id         BIGINT      NOT NULL AUTO_INCREMENT PRIMARY KEY,
    post_id    BIGINT      NOT NULL,
    user_id    BIGINT      NOT NULL,
    created_at DATETIME(6) NOT NULL,
    CONSTRAINT uk_post_likes_post_user UNIQUE (post_id, user_id),
    FOREIGN KEY (post_id) REFERENCES posts (id),
    FOREIGN KEY (user_id) REFERENCES users (id)
);
```

Môi trường mới có `ddl-auto=validate` (Hibernate chỉ kiểm tra, không tự tạo): chạy 3 câu trên trước khi deploy (mục 13.2).

### 6.6. Ổ đĩa (ảnh bài đăng)

- Ảnh nằm trong thư mục `posts` bên trong thư mục `app.upload-dir`. Local: `uploads/posts/`. VPS: `/home/myspotify/uploads/posts/`.
- Tên file là UUID ngẫu nhiên cộng đuôi theo loại ảnh (`.jpg`, `.png`, `.webp`), không dùng tên gốc.
- Database chỉ lưu đường dẫn: `/uploads/posts/0a1b....jpg`.
- Truy cập: `http://157.66.100.87:8080/uploads/posts/...`, không cần token.

---

## 7. QUY TẮC NGHIỆP VỤ CHI TIẾT

### 7.1. Giới hạn

| Giới hạn | Giá trị | Kiểm tra ở đâu |
|---|---|---|
| Nội dung | 1–2000 ký tự, không rỗng hoặc toàn dấu cách | `@NotBlank`, `@Size(max = 2000)` trong 2 DTO request |
| Số ảnh mỗi bài | 0–4 | `@Size(max = 4)` trong `CreatePostRequest` (đếm cả phần rỗng) và `PostService.MAX_IMAGES` (đếm ảnh thật) |
| Mỗi ảnh | Tối đa 2MB, JPG / PNG / WEBP, phải là ảnh thật | `FileStorageService.saveImage` |
| Số bài mỗi nghệ sĩ | Không giới hạn | |
| Số bài mỗi trang | 1–50, mặc định 20 | `PostService.MAX_PAGE_SIZE` |
| Số lần thích | 1 người, 1 bài: tối đa 1 lượt | `UNIQUE (post_id, user_id)` |

### 7.2. Dọn dữ liệu đầu vào

| Dữ liệu | Server xử lý |
|---|---|
| `content` (đăng và sửa) | Cắt dấu cách, xuống dòng ở 2 đầu. Xuống dòng ở giữa giữ nguyên |
| `images` | Bỏ các phần rỗng (0 byte). Giữ đúng thứ tự gửi |

Giới hạn 2000 ký tự được kiểm tra trước khi cắt, nên đếm cả dấu cách 2 đầu.

### 7.3. Bài nào được hiển thị

Một bài "đang hiển thị" khi chủ bài thỏa cả 2 điều kiện (hằng số `PostRepository.VISIBLE_CONDITION`):

| # | Điều kiện | Nghĩa |
|---|---|---|
| 1 | `accountStatus = ACTIVE` | Nghệ sĩ không bị khóa, không tự vô hiệu hóa, chưa xóa tài khoản |
| 2 | `role = ARTIST` | Vẫn còn là nghệ sĩ (Admin chưa đổi về người nghe) |

Áp dụng ở đâu:

| Chỗ | Bài không đang hiển thị thì... |
|---|---|
| Bảng tin (E5), bài của 1 nghệ sĩ (E6) | Không có trong danh sách |
| Thích, bỏ thích (E7, E8) | Báo `Post does not exist` |
| Quản trị viên gỡ bài (E9) | Vẫn gỡ được |
| Nghệ sĩ xem, sửa, xóa bài của mình (E2, E3, E4) | Không áp dụng: nghệ sĩ bị khóa hoặc mất quyền thì không gọi được các API này |

Dòng trong `posts` không bị xóa. Nghệ sĩ được mở khóa (hoặc được cấp lại quyền nghệ sĩ) thì mọi bài tự hiện lại, lượt thích còn nguyên.

### 7.4. Thứ tự và phân trang

- Mọi danh sách (E2, E5, E6) sắp mới đăng trước: `createdAt` giảm dần, cùng thời điểm thì `id` giảm dần.
- Sửa bài không đẩy bài lên đầu (thứ tự theo lúc đăng, không theo lúc sửa).
- Mỗi trang mặc định 20 bài, tối đa 50. `page` bắt đầu từ 0.
- Chưa có lọc, tìm kiếm, hay "chỉ nghệ sĩ tôi theo dõi" (mục 14).

### 7.5. Ảnh

- Ảnh lưu theo đúng thứ tự gửi lên. `imageUrls[0]` là ảnh đầu tiên.
- Ảnh không sửa được: không thêm, bớt, đổi thứ tự sau khi đăng. Muốn đổi thì xóa bài, đăng lại.
- Đăng bài lỗi giữa chừng (ví dụ ảnh thứ 3 sai loại): mọi ảnh đã lưu của lần đăng đó bị xóa, không có bài nào được tạo.
- Xóa bài (nghệ sĩ hoặc Admin): mọi ảnh của bài bị xóa khỏi ổ đĩa.

### 7.6. Lượt thích

| Tình huống | Kết quả | `like_count` |
|---|---|---|
| Chưa thích, bấm thích | 200 `Post liked` | + 1 |
| Đã thích, bấm thích lần nữa | 200 `Post liked` | Không đổi |
| Bấm thích 2 lần đúng cùng lúc | Cả 2 đều 200 `Post liked` | Chỉ + 1 |
| Đã thích, bỏ thích | 200 `Post unliked` | - 1 |
| Chưa thích, bỏ thích | 200 `Post unliked` | Không đổi |
| Bài không đang hiển thị | 400 `Post does not exist` | Không đổi |

- Mọi role thích được, kể cả nghệ sĩ thích bài của chính mình.
- `like_count` không bao giờ xuống dưới 0.
- Server không trả số lượt thích mới; frontend tự cộng / trừ trên màn hình.

### 7.7. Ai sửa, xóa được bài nào

| Người gọi | Sửa nội dung (E3) | Xóa (E4) | Gỡ (E9) |
|---|---|---|---|
| Chủ bài (`ARTIST`) | Được | Được | Không: 403 |
| Nghệ sĩ khác | Không: 400 `Post does not exist` | Không: 400 `Post does not exist` | Không: 403 |
| Người nghe (`USER`) | Không: 403 | Không: 403 | Không: 403 |
| Quản trị viên (`ADMIN`) | Không: 403 | Không: 403 | Được |

Nghệ sĩ sửa bài của nghệ sĩ khác nhận `Post does not exist` (400) thay vì 403: server tìm bài theo cả id bài và id người gọi, nên với người gọi, bài đó "không tồn tại".

### 7.8. Quản trị viên gỡ bài

- Gỡ được mọi bài, kể cả bài của nghệ sĩ đang bị khóa (bài đang ẩn).
- Không cần lý do, không lưu lại ai gỡ, không thông báo cho nghệ sĩ (mục 14).
- Chưa có trang danh sách bài riêng cho Admin: Admin dùng bảng tin hoặc trang nghệ sĩ.

### 7.9. Xóa bài

- **Xóa hẳn** (không phải xóa mềm như bài hát hay tài khoản). Không khôi phục được.
- Thứ tự: xóa mọi dòng `post_likes` của bài → xóa bài (Hibernate tự xóa các dòng `post_images` trước) → gửi ngay xuống MySQL (`flush`) → xóa file ảnh.
- Backend không hỏi xác nhận: frontend phải hỏi "Bạn chắc chắn muốn xóa?" trước khi gọi.

---

## 8. XỬ LÝ LỖI

### 8.1. Định dạng chung

Mọi lỗi đều trả JSON:

```json
{ "message": "Post does not exist" }
```

Message viết tiếng Anh, cố định. Frontend so sánh chuỗi để dịch sang tiếng Việt (W5.3).

### 8.2. Mã HTTP

| Mã | Khi nào |
|---|---|
| 200 | Thành công (kể cả đăng bài mới, kể cả thích lần 2) |
| 400 | Dữ liệu sai, ảnh sai, bài không tồn tại / không phải của mình / chủ bài bị khóa |
| 401 | Chưa đăng nhập, token sai / hết hạn, bị đăng nhập ở nơi khác |
| 403 | Sai role (người nghe gọi API nghệ sĩ, người không phải Admin gọi API gỡ bài) |
| 413 | File vượt giới hạn upload chung của server (100MB / file, 110MB / request) |
| 415 | Gửi JSON vào API đăng bài |
| 429 | Gửi quá 100 request / 60 giây |
| 500 | Lỗi không lường trước, hoặc không ghi được ảnh xuống ổ đĩa |

### 8.3. Bảng message

| Message | Mã | API | Khi nào |
|---|---|---|---|
| `Content is required` | 400 | E1, E3 | Thiếu nội dung, hoặc toàn dấu cách |
| `Content must not exceed 2000 characters` | 400 | E1, E3 | Nội dung dài hơn 2000 ký tự |
| `Maximum 4 images` | 400 | E1 | Hơn 4 ảnh |
| `Invalid value for images` | 400 | E1 | Key `images` gửi dạng chữ |
| `Invalid parameter: postId` (`artistId`, `page`, `size`) | 400 | API có tham số đó | Không phải số |
| `Invalid request data` | 400 | E3 | JSON hỏng |
| `Post does not exist` | 400 | E3, E4, E7, E8, E9 | Không có bài / không phải của mình (E3, E4) / không đang hiển thị (E7, E8) |
| `Only active artists can manage posts` | 400 | E1 → E4 | Hiếm: tài khoản vừa bị đổi role hoặc khóa đúng lúc gửi |
| `User does not exist` | 400 | E1 → E8 | Hiếm: tài khoản vừa bị xóa khỏi database đúng lúc gửi |
| `Image must not exceed 2MB` | 400 | E1 | 1 ảnh quá 2MB |
| `Only JPG, PNG or WEBP images are allowed` | 400 | E1 | 1 ảnh sai loại |
| `Invalid or corrupted image file` | 400 | E1 | 1 ảnh giả hoặc hỏng |
| `File is too large` | 413 | E1 | Quá giới hạn upload chung |
| `You do not have permission to access this resource` | 403 | E1 → E4, E9 | Sai role |
| `Unauthorized, please login` | 401 | Mọi API | Không có token, token sai / hết hạn |
| `Your session has ended. Your account may have been logged in on another device` | 401 | Mọi API | Phiên bị thay hoặc xóa |
| `Too many requests. Please try again in N seconds` | 429 | Mọi API | Quá 100 request / 60 giây |
| `Internal server error` | 500 | Mọi API | Lỗi máy chủ |

Câu tiếng Việt gợi ý và việc giao diện nên làm cho từng message: W5.3.

## PHẦN E — TỪ ĐIỂN API: 9 THẺ, MỖI API 1 THẺ

Phần này dành cho bạn làm frontend web, bạn làm mobile và tester.

Mỗi API có 1 "thẻ". Thẻ ghi đủ những gì cần biết để gọi API đó: gửi gì, nhận gì, lỗi nào có thể gặp và giao diện nên xử lý thế nào.

| Muốn biết thêm | Đọc ở |
|---|---|
| Vì sao luật nghiệp vụ lại như vậy | Phần B |
| Code xử lý viết ra sao | Phần C |
| Ghép API vào web | Phần W |
| Ghép API vào app điện thoại | Phần M |

Thứ tự các thẻ:

| Nhóm | Thẻ | Đường dẫn bắt đầu bằng | Ai gọi được |
|---|---|---|---|
| Nghệ sĩ quản lý bài của mình | E1 → E4 | `/api/artist/posts` | Chỉ tài khoản `ARTIST` |
| Mọi người xem và thích bài | E5 → E8 | `/api/posts` | Mọi tài khoản đã đăng nhập |
| Quản trị viên gỡ bài | E9 | `/api/admin/posts` | Chỉ tài khoản `ADMIN` |

### E0. Những điều chung cho cả 9 API

#### E0.1. Địa chỉ server và token

| Môi trường | Base URL |
|---|---|
| Máy chủ thật (VPS) | `http://157.66.100.87:8080` |
| Backend chạy trên máy của bạn | `http://localhost:8080` |
| App chạy trên máy ảo hoặc điện thoại thật | Xem M2 của `docs/user.md` |

**Cả 9 API đều cần đăng nhập.** Request nào cũng phải có header:

```http
Authorization: Bearer <token>
```

Token lấy từ API đăng nhập của module User (`POST /api/auth/login`, xem `docs/user.md` E3).

Id của người gọi luôn lấy từ token. Không API nào nhận "tôi là ai" từ frontend: nghệ sĩ không thể đăng bài, sửa bài dưới tên người khác.

> **Cẩn thận:** Máy chủ hiện chạy `http`, chưa có `https`. Web chạy trên Vercel (`https`) sẽ bị trình duyệt chặn khi gọi API và khi tải ảnh. Cách xử lý: `docs/user.md` W1.3 và `docs/song.md` W1.3. App mobile bản cài thật: M3 của `docs/user.md`.

#### E0.2. Ba kiểu gửi dữ liệu lên

| Kiểu | Dùng ở | Cách gửi |
|---|---|---|
| Không có body | E2, E4 → E9 | Chỉ cần đường dẫn (và tham số `page`, `size` nếu có) |
| JSON | E3 | Header `Content-Type: application/json`, body là JSON |
| form-data | E1 | Dùng `FormData`, không tự đặt `Content-Type` (để thư viện tự điền) |

E1 dùng form-data vì có thể gửi kèm ảnh. Nhiều ảnh gửi bằng cách lặp lại key `images`, mỗi lần 1 file.

Mã trên đường dẫn (`{postId}`, `{artistId}`) và tham số `page`, `size` phải là số. Gõ chữ thì nhận 400 `Invalid parameter: <tên>`.

#### E0.3. Dữ liệu trả về

Khi thành công (mã 200, kể cả khi đăng bài mới), server trả 1 trong 3 kiểu:

| Kiểu | Gặp ở | Gồm |
|---|---|---|
| 1 bài đăng (`PostResponse`) | E1, E3 | Các trường: bảng ở E1 |
| 1 trang bài đăng (`PageResponse` có `content` là mảng `PostResponse`) | E2, E5, E6 | E0.8 |
| Câu thông báo `{ "message": "..." }` | E4, E7, E8, E9 | `Post has been deleted`, `Post liked`, `Post unliked`, `Post has been removed` |

E7, E8 (thích, bỏ thích) không trả lại bài hay số lượt thích mới. Frontend tự cộng / trừ trên màn hình (W6.1).

Khi thất bại (mọi mã khác 200), server luôn trả đúng 1 dạng:

```json
{ "message": "..." }
```

Về câu `message`:

- Message là tiếng Anh, cố định từng chữ. Frontend so sánh đúng chuỗi để chọn câu tiếng Việt hiển thị. Câu tiếng Việt gợi ý: bảng W5.3.
- Vài message có phần thay đổi: `Invalid parameter: <tên>`, `Invalid value for <tên trường>`, `Too many requests ...`. Bảng dịch của module Song đã có sẵn cách so khớp các message này (`docs/song.md` W5.1).
- Trường không có giá trị vẫn có mặt trong JSON với giá trị `null` (ví dụ `"artistAvatarUrl": null`). Bài không có ảnh thì `imageUrls` là `[]`, không phải `null`.
- Tên trường viết đúng `likedByMe`, `likeCount`, `imageUrls`, `artistAvatarUrl` (phân biệt hoa thường).

#### E0.4. Ý nghĩa các mã trạng thái (status code)

| Mã | Nghĩa trong module Post | Frontend làm gì |
|---|---|---|
| 200 | Thành công | Xử lý dữ liệu trả về |
| 400 | Dữ liệu sai mẫu, ảnh sai, bài không tồn tại (hoặc không phải của mình) | Hiện câu tiếng Việt tương ứng message |
| 401 | Chưa đăng nhập, hoặc token hết hiệu lực | Xóa token, về trang đăng nhập |
| 403 | Sai role: người nghe gọi API của nghệ sĩ (E1 → E4), người không phải Admin gọi E9 | Ẩn chức năng theo role |
| 413 | File quá lớn (hơn 100MB) | Báo chọn ảnh nhỏ hơn |
| 415 | Gửi JSON vào E1 | Lỗi code frontend |
| 429 | Gửi quá nhiều request | Đọc header `Retry-After` (số giây), khóa nút đúng chừng đó giây |
| 500 | Lỗi máy chủ | Báo "hệ thống gặp sự cố", báo backend |
| Không có mã nào | Lỗi mạng: mất mạng, sai địa chỉ, máy chủ tắt, bị chặn `http` | Báo "Không kết nối được máy chủ" |

Lưu ý: nghệ sĩ sửa, xóa bài của nghệ sĩ khác nhận 400 `Post does not exist`, không phải 403 (E3, E4).

#### E0.5. Lỗi chung, API nào cũng có thể gặp

Các lỗi dưới đây không lặp lại trong từng thẻ. Mỗi thẻ chỉ liệt kê lỗi riêng của API đó.

| Mã | `message` | Gặp ở | Khi nào | Giao diện nên làm |
|---|---|---|---|---|
| 400 | `Invalid request data` | E3 (API duy nhất gửi JSON) | JSON sai cú pháp, thiếu body | Lỗi code frontend: kiểm tra lại JSON gửi đi |
| 401 | `Unauthorized, please login` | Mọi API | Không gửi token, token sai hoặc hết hạn (24 giờ), hoặc tài khoản bị chủ dự án thu hồi quyền vào web | Xóa token, về trang đăng nhập |
| 401 | `Your session has ended. Your account may have been logged in on another device` | Mọi API | Phiên đã bị thay hoặc xóa: đăng nhập ở nơi khác, đã đăng xuất, bị Admin khóa, vừa đổi mật khẩu / email | Xóa token, báo cho người dùng, về trang đăng nhập |
| 429 | `Too many requests. Please try again in N seconds` | Mọi API | Quá 100 request / 60 giây trên 1 tài khoản, tính chung mọi module | Đọc header `Retry-After`, khóa nút đúng số giây |
| 500 | `Internal server error` | Mọi API | Lỗi phía máy chủ (bug, MySQL / Redis không chạy) | Báo "hệ thống gặp sự cố", báo backend kèm thời điểm và API bị lỗi |

#### E0.6. Ngày giờ

- `createdAt`, `updatedAt` là giờ Việt Nam, dạng `2026-11-30T09:00:00`: năm-tháng-ngày, chữ `T`, giờ:phút:giây.
- Không có `Z`, không có `+07:00`. Có thể có phần lẻ giây, ví dụ `2026-11-30T09:00:00.418237`.
- Hiển thị ngày giờ: dùng thẳng, không cộng trừ 7 tiếng (`formatDateTime`, `docs/song.md` W4).
- Hiển thị "5 phút trước": phải so với giờ hiện tại, cách làm đúng ở W4 (`timeAgo`).
- Bài chưa sửa thì `updatedAt` bằng đúng `createdAt` (từng chữ số). Khác nhau thì hiện "(đã chỉnh sửa)".

#### E0.7. Ảnh (không phải API)

`imageUrls[i]` và `artistAvatarUrl` là đường dẫn tương đối:

| Đường dẫn | Là gì |
|---|---|
| `/uploads/posts/<tên ngẫu nhiên>.jpg` (hoặc `.png`, `.webp`) | Ảnh của bài đăng |
| `/uploads/avatars/<tên ngẫu nhiên>.jpg` | Ảnh đại diện của nghệ sĩ |

Mở bằng cách ghép base URL, không cần token, không tính vào giới hạn 100 request:

```js
const src = BASE_URL + post.imageUrls[0];   // http://157.66.100.87:8080/uploads/posts/0a1b....jpg
```

Hàm `mediaUrl` (`docs/song.md` W4) đã làm việc này và trả `null` khi đường dẫn là `null`.

#### E0.8. Phân trang

E2, E5, E6 trả về 1 "trang" (`PageResponse`), giống các danh sách của module Song:

```json
{
  "content": [],
  "page": 0,
  "size": 20,
  "totalElements": 34,
  "totalPages": 2
}
```

| Trường | Ý nghĩa |
|---|---|
| `content` | Các bài của trang này, mới đăng trước |
| `page` | Trang hiện tại, bắt đầu từ 0 |
| `size` | Số bài mỗi trang (sau khi server đã điều chỉnh) |
| `totalElements` | Tổng số bài của mọi trang |
| `totalPages` | Tổng số trang. Trang cuối là `totalPages - 1` |

Server tự điều chỉnh: `page` âm thành 0; `size` nhỏ hơn 1 thành 1, lớn hơn 50 thành 50.

#### E0.9. Cách đọc 1 thẻ API

| Phần của thẻ | Cho biết |
|---|---|
| Tiêu đề và dòng ngay dưới | Số thẻ, tên chức năng, method và đường dẫn |
| Bảng thông tin | Ai gọi được, chỗ đọc thêm |
| Gửi lên | Mã trên đường dẫn, tham số query, body JSON hoặc form-data, kèm luật từng trường |
| Thành công | Ví dụ JSON trả về, ý nghĩa từng trường |
| Lỗi riêng | Lỗi của riêng API này: mã, message, khi nào gặp, giao diện nên làm gì. Lỗi chung xem E0.5 |
| Server làm gì | Các bước xử lý bên trong và dữ liệu nào bị thay đổi |
| Thử nhanh | Lệnh `curl` để gọi thử |
| Lưu ý cho frontend | Những chỗ dễ làm sai |

Về lệnh `curl`:

- Chạy được trong Git Bash (Windows) và Terminal (macOS, Linux).
- Ai không quen dòng lệnh thì dùng Postman với đúng method, đường dẫn, header, body như trong thẻ (N5, mục 10).
- Chạy trước 1 dòng `TOKEN=<dán token vào đây>`. Token của người nghe gọi được E5 → E8; của nghệ sĩ gọi thêm được E1 → E4; của Admin gọi E5 → E9.
- Các ví dụ dùng bài đăng số 5 của nghệ sĩ Mây Chiều (tài khoản 3). Đổi sang số có thật trong database của bạn.

---

### E1. Đăng bài

`POST /api/artist/posts`

| Mục | Thông tin |
|---|---|
| Ai gọi được | Chỉ tài khoản `ARTIST` |
| Token | Cần: header `Authorization: Bearer <token>` |
| Giới hạn | 100 request / 60 giây / tài khoản (tính chung mọi module) |
| Đọc thêm | Nghiệp vụ: mục 7.1, 7.2, 7.5. Code: `ArtistPostController.createPost` → `PostService.createPost` (C9, C14) |

#### Gửi lên

Body form-data (`multipart/form-data`), không phải JSON:

| Key | Loại | Bắt buộc | Luật |
|---|---|---|---|
| `content` | chữ | Có | 1–2000 ký tự, không được rỗng hoặc toàn dấu cách. Server cắt dấu cách, dòng trống ở 2 đầu. Được xuống dòng |
| `images` | file | Không | 0 đến 4 ảnh JPG, PNG hoặc WEBP, mỗi ảnh tối đa 2MB, phải là ảnh thật. Nhiều ảnh thì lặp lại key này, mỗi lần 1 file, đúng thứ tự muốn hiện |

#### Thành công

Mã 200, trả về:

```json
{
  "id": 5,
  "content": "Tối nay 20:00 mình ra bài mới \"Chiều Mưa\". Mọi người nhớ nghe nhé!",
  "imageUrls": [
    "/uploads/posts/0a1b2c3d-4e5f-4a6b-8c7d-9e0f1a2b3c4d.jpg",
    "/uploads/posts/5e6f7a8b-9c0d-4e1f-a2b3-c4d5e6f7a8b9.png"
  ],
  "artistId": 3,
  "artistName": "Mây Chiều",
  "artistAvatarUrl": "/uploads/avatars/5f3e2d1c-0b9a-4c8d-9e7f-6a5b4c3d2e1f.jpg",
  "likeCount": 0,
  "likedByMe": false,
  "createdAt": "2026-11-30T09:00:00.418237",
  "updatedAt": "2026-11-30T09:00:00.418237"
}
```

Bài vừa đăng (`PostResponse`). Bài mới luôn có `likeCount: 0`, `likedByMe: false`, `updatedAt` bằng đúng `createdAt`. Ý nghĩa từng trường:

| Trường | Kiểu | Ý nghĩa |
|---|---|---|
| `id` | số | Mã bài đăng. Dùng để gọi các API khác (`{postId}`) |
| `content` | chuỗi | Nội dung (server đã cắt dấu cách, dòng trống ở 2 đầu). Có thể có xuống dòng: hiện bằng `white-space: pre-wrap` |
| `imageUrls` | mảng chuỗi | 0 đến 4 đường dẫn ảnh, đúng thứ tự lúc đăng. Hiện bằng `BASE_URL + url` (E0.7). Bài không có ảnh thì là `[]` |
| `artistId` | số | Mã nghệ sĩ đăng bài. Mở trang nghệ sĩ (`docs/song.md` E5) hoặc E6 |
| `artistName` | chuỗi | Nghệ danh của nghệ sĩ |
| `artistAvatarUrl` | chuỗi hoặc `null` | Ảnh đại diện của nghệ sĩ. `null` thì hiện ảnh mặc định |
| `likeCount` | số | Tổng lượt thích |
| `likedByMe` | true / false | Người đang xem đã thích bài này chưa. `true` thì tô đỏ nút tim |
| `createdAt` | chuỗi | Lúc đăng, giờ Việt Nam (E0.6) |
| `updatedAt` | chuỗi | Lần sửa nội dung gần nhất. Bằng đúng `createdAt` nếu chưa sửa lần nào. Khác thì hiện "(đã chỉnh sửa)" |

#### Lỗi riêng

| Mã | `message` | Khi nào | Giao diện nên làm |
|---|---|---|---|
| 400 | `Content is required` | Thiếu `content`, hoặc chỉ toàn dấu cách, xuống dòng | Báo đỏ ô nội dung, khóa nút Đăng khi ô trống |
| 400 | `Content must not exceed 2000 characters` | `content` dài hơn 2000 ký tự (đếm cả dấu cách 2 đầu, vì kiểm tra trước khi cắt) | Hiện bộ đếm x/2000 dưới ô nội dung |
| 400 | `Maximum 4 images` | Gửi hơn 4 phần `images`. Phần rỗng (key `images` không kèm file) cũng bị đếm ở bước này | Không cho chọn thêm khi đã đủ 4 ảnh |
| 400 | `Invalid value for <tên trường>` | `Invalid value for images`: key `images` gửi dạng chữ thay vì file | Lỗi code frontend: key `images` phải là file, không phải chữ |
| 400 | `Image must not exceed 2MB` | Có 1 ảnh lớn hơn 2MB | Kiểm tra dung lượng từng ảnh trước khi gửi |
| 400 | `Only JPG, PNG or WEBP images are allowed` | Có 1 ảnh khai báo loại khác `image/jpeg`, `image/png`, `image/webp` (ví dụ HEIC của iPhone, GIF) | Kiểm tra loại ảnh trước khi gửi |
| 400 | `Invalid or corrupted image file` | Có 1 ảnh khai báo là ảnh nhưng nội dung không phải ảnh thật, hoặc ảnh hỏng | Báo chọn ảnh khác |
| 403 | `You do not have permission to access this resource` | Tài khoản không phải `ARTIST` (người nghe, Admin) | Gọi lại hồ sơ (role có thể vừa đổi), ẩn nút đăng bài / gỡ bài |
| 400 | `Only active artists can manage posts` | Hiếm: tài khoản vừa bị đổi role hoặc bị khóa đúng lúc gửi request | Gọi lại hồ sơ (role có thể vừa đổi), ẩn khu vực nghệ sĩ |
| 400 | `User does not exist` | Hiếm: tài khoản vừa bị xóa khỏi database đúng lúc gửi | Gần như không gặp. Đăng xuất, đăng nhập lại |
| 413 | `File is too large` | 1 file lớn hơn 100MB, hoặc cả request lớn hơn 110MB (giới hạn chung của máy chủ) | Kiểm tra dung lượng trước khi gửi (mỗi ảnh tối đa 2MB) |
| 415 | `(message tiếng Anh do Spring tạo)` | Gửi JSON thay vì form-data | Lỗi code frontend: phải gửi `FormData` |
| 500 | `Internal server error` | Máy chủ không ghi được file ảnh xuống ổ đĩa (hiếm, ví dụ ổ đĩa đầy) | Báo backend kèm thời điểm và API bị lỗi |

Sai nhiều chỗ cùng lúc thì server chỉ báo 1 message (lỗi đầu tiên nó gặp).

Lỗi chung của mọi API (401, 429, 500): xem E0.5.

#### Server làm gì

1. Kiểm tra mẫu: có nội dung, tối đa 2000 ký tự, tối đa 4 phần `images`. Sai thì dừng, chỉ báo 1 lỗi.
2. Kiểm tra role: không phải `ARTIST` thì 403. Lấy tài khoản người gọi, phải đang hoạt động.
3. Bỏ các phần `images` rỗng (0 byte). Còn hơn 4 ảnh thật thì báo `Maximum 4 images`.
4. Lần lượt kiểm tra và lưu từng ảnh xuống ổ đĩa (dung lượng, loại, ảnh thật), tên file ngẫu nhiên.
5. Lưu bài: 1 dòng `posts` và mỗi ảnh 1 dòng `post_images` (giữ thứ tự).
6. Lỗi ở bước 4–5 (ví dụ ảnh thứ 3 sai loại): xóa mọi ảnh đã lưu của bài này rồi báo lỗi, không để lại file "mồ côi".

Dữ liệu thay đổi:

- Ổ đĩa: thêm 0–4 ảnh trong `uploads/posts/`.
- MySQL: thêm 1 dòng `posts`, thêm 1 dòng `post_images` cho mỗi ảnh.

#### Thử nhanh

Chạy trước 1 dòng `TOKEN=<token của bạn>`, rồi:

```bash
curl -X POST "http://157.66.100.87:8080/api/artist/posts" \
  -H "Authorization: Bearer $TOKEN" \
  -F "content=Tối nay 20:00 mình ra bài mới!" \
  -F "images=@anh1.jpg;type=image/jpeg" \
  -F "images=@anh2.png;type=image/png"
```

#### Lưu ý cho frontend

- Gửi bằng `FormData`, không tự đặt header `Content-Type` (W3, M3).
- Nhiều ảnh: gọi `form.append("images", file)` cho từng ảnh. Không có ảnh thì đừng `append` key `images` rỗng.
- Ảnh không sửa được sau khi đăng (E3 chỉ sửa nội dung). Muốn đổi ảnh thì xóa bài rồi đăng lại. Ghi chú điều này trên form.
- Kiểm tra trước khi gửi: tối đa 4 ảnh, mỗi ảnh JPG / PNG / WEBP tối đa 2MB (W4, M4).
- Khóa nút Đăng trong lúc chờ: bấm 2 lần sẽ đăng 2 bài giống nhau.
- Thành công: bài hiện ngay trên bảng tin của mọi người (không cần duyệt). Thêm bài vừa nhận lên đầu danh sách đang hiện.

---

### E2. Bài đăng của tôi

`GET /api/artist/posts`

| Mục | Thông tin |
|---|---|
| Ai gọi được | Chỉ tài khoản `ARTIST` |
| Token | Cần: header `Authorization: Bearer <token>` |
| Giới hạn | 100 request / 60 giây / tài khoản (tính chung mọi module) |
| Đọc thêm | Nghiệp vụ: mục 7.4. Code: `ArtistPostController.getMyPosts` → `PostService.getMyPosts` (C10, C14) |

#### Gửi lên

Tham số sau dấu `?` (query):

| Tham số | Bắt buộc | Mặc định | Luật |
|---|---|---|---|
| `page` | Không | `0` | Số trang, bắt đầu từ 0. Số âm được coi là 0 |
| `size` | Không | `20` | Số bài mỗi trang, từ 1 đến 50. Nhỏ hơn 1 thì thành 1, lớn hơn 50 thì thành 50 |

Ví dụ: `/api/artist/posts?page=0&size=20`

#### Thành công

Mã 200, trả về:

```json
{
  "content": [
    {
      "id": 5,
      "content": "Tối nay 20:00 mình ra bài mới \"Chiều Mưa\". Mọi người nhớ nghe nhé!",
      "imageUrls": [
        "/uploads/posts/0a1b2c3d-4e5f-4a6b-8c7d-9e0f1a2b3c4d.jpg",
        "/uploads/posts/5e6f7a8b-9c0d-4e1f-a2b3-c4d5e6f7a8b9.png"
      ],
      "artistId": 3,
      "artistName": "Mây Chiều",
      "artistAvatarUrl": "/uploads/avatars/5f3e2d1c-0b9a-4c8d-9e7f-6a5b4c3d2e1f.jpg",
      "likeCount": 12,
      "likedByMe": true,
      "createdAt": "2026-11-30T09:00:00.418237",
      "updatedAt": "2026-11-30T09:00:00.418237"
    }
  ],
  "page": 0,
  "size": 20,
  "totalElements": 7,
  "totalPages": 1
}
```

1 "trang" (`PageResponse`, E0.8) gồm bài của chính nghệ sĩ đang đăng nhập, mới đăng trước. Mỗi phần tử là 1 `PostResponse` (bảng ở E1).

#### Lỗi riêng

| Mã | `message` | Khi nào | Giao diện nên làm |
|---|---|---|---|
| 400 | `Invalid parameter: page` | `page` không phải số | Lỗi code frontend |
| 400 | `Invalid parameter: size` | `size` không phải số | Lỗi code frontend |
| 403 | `You do not have permission to access this resource` | Tài khoản không phải `ARTIST` (người nghe, Admin) | Gọi lại hồ sơ (role có thể vừa đổi), ẩn nút đăng bài / gỡ bài |
| 400 | `Only active artists can manage posts` | Hiếm: tài khoản vừa bị đổi role hoặc bị khóa đúng lúc gửi request | Gọi lại hồ sơ (role có thể vừa đổi), ẩn khu vực nghệ sĩ |

Lỗi chung của mọi API (401, 429, 500): xem E0.5.

#### Server làm gì

1. Kiểm tra role `ARTIST`, tài khoản đang hoạt động.
2. Lấy bài của chính người gọi, sắp xếp `createdAt` giảm dần (cùng lúc thì `id` giảm dần), cắt đúng trang.
3. Hỏi 1 câu SQL: trong các bài của trang này, người gọi đã thích bài nào (để điền `likedByMe`).

Dữ liệu thay đổi: không có.

#### Thử nhanh

Chạy trước 1 dòng `TOKEN=<token của bạn>`, rồi:

```bash
curl -X GET "http://157.66.100.87:8080/api/artist/posts?page=0&size=20" \
  -H "Authorization: Bearer $TOKEN"
```

#### Lưu ý cho frontend

- Dùng cho trang "Bài đăng của tôi" có nút Sửa, Xóa trên mỗi bài (W6.5).
- Nghệ sĩ cũng thích được bài của chính mình, nên `likedByMe` có thể là `true`.
- Kết quả giống E6 với `artistId` của chính mình, nhưng API này chỉ nghệ sĩ gọi được.

---

### E3. Sửa nội dung bài

`PUT /api/artist/posts/{postId}`

| Mục | Thông tin |
|---|---|
| Ai gọi được | Chỉ tài khoản `ARTIST`, và chỉ với bài của chính mình |
| Token | Cần: header `Authorization: Bearer <token>` |
| Giới hạn | 100 request / 60 giây / tài khoản (tính chung mọi module) |
| Đọc thêm | Nghiệp vụ: mục 7.2, 7.7. Code: `ArtistPostController.updatePost` → `PostService.updatePost` (C10, C14) |

#### Gửi lên

Trên đường dẫn: `{postId}` là số (mã bài đăng). Ví dụ `/api/artist/posts/5`.

Body JSON:

```json
{
  "content": "Tối nay 21:00 (lùi 1 tiếng) mình ra bài mới \"Chiều Mưa\"!"
}
```

| Trường | Kiểu | Bắt buộc | Luật | Báo lỗi khi sai |
|---|---|---|---|---|
| `content` | chuỗi | Có | 1–2000 ký tự, không rỗng, không toàn dấu cách | `Content is required`, `Content must not exceed 2000 characters` |

#### Thành công

Mã 200, trả về:

```json
{
  "id": 5,
  "content": "Tối nay 21:00 (lùi 1 tiếng) mình ra bài mới \"Chiều Mưa\"!",
  "imageUrls": [
    "/uploads/posts/0a1b2c3d-4e5f-4a6b-8c7d-9e0f1a2b3c4d.jpg",
    "/uploads/posts/5e6f7a8b-9c0d-4e1f-a2b3-c4d5e6f7a8b9.png"
  ],
  "artistId": 3,
  "artistName": "Mây Chiều",
  "artistAvatarUrl": "/uploads/avatars/5f3e2d1c-0b9a-4c8d-9e7f-6a5b4c3d2e1f.jpg",
  "likeCount": 12,
  "likedByMe": false,
  "createdAt": "2026-11-30T09:00:00.418237",
  "updatedAt": "2026-11-30T09:20:41.553102"
}
```

Bài sau khi sửa (`PostResponse`). Ảnh, lượt thích, `createdAt` giữ nguyên; `updatedAt` đổi sang lúc sửa.

#### Lỗi riêng

| Mã | `message` | Khi nào | Giao diện nên làm |
|---|---|---|---|
| 400 | `Post does not exist` | Không có bài với id đó, bài không phải của bạn, hoặc bài vừa bị xóa (bởi bạn ở tab khác, hoặc bởi Admin) | Bỏ bài khỏi danh sách đang hiện, tải lại danh sách |
| 400 | `Invalid parameter: postId` | `postId` trên đường dẫn không phải số | Lỗi code frontend: dùng `post.id` |
| 403 | `You do not have permission to access this resource` | Tài khoản không phải `ARTIST` (người nghe, Admin) | Gọi lại hồ sơ (role có thể vừa đổi), ẩn nút đăng bài / gỡ bài |
| 400 | `Only active artists can manage posts` | Hiếm: tài khoản vừa bị đổi role hoặc bị khóa đúng lúc gửi request | Gọi lại hồ sơ (role có thể vừa đổi), ẩn khu vực nghệ sĩ |

Nhập sai mẫu thì nhận mã 400 kèm message ở cột "Báo lỗi khi sai" của bảng Gửi lên.

Lỗi chung của mọi API (400 `Invalid request data`, 401, 429, 500): xem E0.5.

#### Server làm gì

1. Kiểm tra mẫu body. Sai thì dừng trước khi xét role: người không phải nghệ sĩ gửi body sai vẫn nhận 400.
2. Kiểm tra role `ARTIST`, tài khoản đang hoạt động.
3. Tìm bài theo cả id bài và id người gọi. Bài của nghệ sĩ khác cũng báo `Post does not exist` (không báo 403, để không lộ bài đó có tồn tại).
4. Gán nội dung mới (đã cắt 2 đầu), lưu. Nội dung giống hệt cũ thì database không ghi gì, `updatedAt` giữ nguyên.
5. Kiểm tra người gọi đã thích bài này chưa, trả bài mới.

Dữ liệu thay đổi:

- MySQL: cập nhật `content`, `updated_at` của 1 dòng `posts`.

#### Thử nhanh

Chạy trước 1 dòng `TOKEN=<token của bạn>`, rồi:

```bash
curl -X PUT "http://157.66.100.87:8080/api/artist/posts/5" \
  -H "Authorization: Bearer $TOKEN" \
  -H "Content-Type: application/json" \
  -d '{"content": "Tối nay 21:00 (lùi 1 tiếng) mình ra bài mới \"Chiều Mưa\"!"}'
```

#### Lưu ý cho frontend

- Chỉ sửa được nội dung. Không có API sửa ảnh.
- Mở ô sửa thì điền sẵn nội dung cũ.
- Response là bài mới: thay đúng phần tử đó trong danh sách đang hiện.

---

### E4. Xóa bài của tôi

`DELETE /api/artist/posts/{postId}`

| Mục | Thông tin |
|---|---|
| Ai gọi được | Chỉ tài khoản `ARTIST`, và chỉ với bài của chính mình |
| Token | Cần: header `Authorization: Bearer <token>` |
| Giới hạn | 100 request / 60 giây / tài khoản (tính chung mọi module) |
| Đọc thêm | Nghiệp vụ: mục 7.7, 7.9. Code: `ArtistPostController.deletePost` → `PostService.deletePost` (C10, C14) |

#### Gửi lên

Trên đường dẫn: `{postId}` là số (mã bài đăng). Ví dụ `/api/artist/posts/5`.

Không có body.

#### Thành công

Mã 200, trả về:

```json
{
  "message": "Post has been deleted"
}
```

#### Lỗi riêng

| Mã | `message` | Khi nào | Giao diện nên làm |
|---|---|---|---|
| 400 | `Post does not exist` | Không có bài với id đó, bài không phải của bạn, hoặc đã xóa rồi (bấm xóa 2 lần) | Bỏ bài khỏi danh sách đang hiện, tải lại danh sách |
| 400 | `Invalid parameter: postId` | `postId` trên đường dẫn không phải số | Lỗi code frontend: dùng `post.id` |
| 403 | `You do not have permission to access this resource` | Tài khoản không phải `ARTIST` (người nghe, Admin) | Gọi lại hồ sơ (role có thể vừa đổi), ẩn nút đăng bài / gỡ bài |
| 400 | `Only active artists can manage posts` | Hiếm: tài khoản vừa bị đổi role hoặc bị khóa đúng lúc gửi request | Gọi lại hồ sơ (role có thể vừa đổi), ẩn khu vực nghệ sĩ |

Lỗi chung của mọi API (401, 429, 500): xem E0.5.

#### Server làm gì

1. Kiểm tra role `ARTIST`, tài khoản đang hoạt động.
2. Tìm bài theo id bài và id người gọi.
3. Ghi nhớ danh sách ảnh. Xóa mọi lượt thích của bài, rồi xóa bài (Hibernate tự xóa các dòng `post_images`).
4. Gửi ngay các câu xóa xuống MySQL (`flush`), rồi mới xóa file ảnh khỏi ổ đĩa.

Dữ liệu thay đổi:

- MySQL: xóa các dòng `post_likes`, `post_images` của bài, xóa 1 dòng `posts`.
- Ổ đĩa: xóa các ảnh của bài.

#### Thử nhanh

Chạy trước 1 dòng `TOKEN=<token của bạn>`, rồi:

```bash
curl -X DELETE "http://157.66.100.87:8080/api/artist/posts/5" \
  -H "Authorization: Bearer $TOKEN"
```

#### Lưu ý cho frontend

- **Xóa hẳn**, không khôi phục được. Frontend bắt buộc hỏi xác nhận trước khi gọi.
- Thành công: bỏ bài khỏi danh sách đang hiện (không cần tải lại cả trang).

---

### E5. Bảng tin: bài đăng của mọi nghệ sĩ

`GET /api/posts`

| Mục | Thông tin |
|---|---|
| Ai gọi được | Mọi tài khoản đã đăng nhập (`USER`, `ARTIST`, `ADMIN`) |
| Token | Cần: header `Authorization: Bearer <token>` |
| Giới hạn | 100 request / 60 giây / tài khoản (tính chung mọi module) |
| Đọc thêm | Nghiệp vụ: mục 7.3, 7.4. Code: `PostController.getFeed` → `PostService.getFeed` (C11, C14) |

#### Gửi lên

Tham số sau dấu `?` (query):

| Tham số | Bắt buộc | Mặc định | Luật |
|---|---|---|---|
| `page` | Không | `0` | Số trang, bắt đầu từ 0. Số âm được coi là 0 |
| `size` | Không | `20` | Số bài mỗi trang, từ 1 đến 50. Nhỏ hơn 1 thì thành 1, lớn hơn 50 thì thành 50 |

Ví dụ: `/api/posts?page=0&size=20`

#### Thành công

Mã 200, trả về:

```json
{
  "content": [
    {
      "id": 8,
      "content": "Cảm ơn mọi người đã nghe \"Phố Đêm\" hơn 300 lượt!",
      "imageUrls": [],
      "artistId": 8,
      "artistName": "Gió Sớm",
      "artistAvatarUrl": null,
      "likeCount": 0,
      "likedByMe": false,
      "createdAt": "2026-11-30T10:30:00.120554",
      "updatedAt": "2026-11-30T10:45:12.009871"
    },
    {
      "id": 5,
      "content": "Tối nay 20:00 mình ra bài mới \"Chiều Mưa\". Mọi người nhớ nghe nhé!",
      "imageUrls": [
        "/uploads/posts/0a1b2c3d-4e5f-4a6b-8c7d-9e0f1a2b3c4d.jpg",
        "/uploads/posts/5e6f7a8b-9c0d-4e1f-a2b3-c4d5e6f7a8b9.png"
      ],
      "artistId": 3,
      "artistName": "Mây Chiều",
      "artistAvatarUrl": "/uploads/avatars/5f3e2d1c-0b9a-4c8d-9e7f-6a5b4c3d2e1f.jpg",
      "likeCount": 12,
      "likedByMe": true,
      "createdAt": "2026-11-30T09:00:00.418237",
      "updatedAt": "2026-11-30T09:00:00.418237"
    }
  ],
  "page": 0,
  "size": 20,
  "totalElements": 34,
  "totalPages": 2
}
```

1 "trang" (`PageResponse`, E0.8) gồm bài của mọi nghệ sĩ đang hoạt động, mới đăng trước. Mỗi phần tử là 1 `PostResponse` (bảng ở E1). Ví dụ trên: bài 8 không có ảnh, đã được sửa (`updatedAt` khác `createdAt`).

#### Lỗi riêng

| Mã | `message` | Khi nào | Giao diện nên làm |
|---|---|---|---|
| 400 | `Invalid parameter: page` | `page` không phải số | Lỗi code frontend |
| 400 | `Invalid parameter: size` | `size` không phải số | Lỗi code frontend |

Lỗi chung của mọi API (401, 429, 500): xem E0.5.

#### Server làm gì

1. Lấy bài có nghệ sĩ đăng bài đang hoạt động (`ACTIVE`) và còn là nghệ sĩ (`ARTIST`).
2. Sắp xếp `createdAt` giảm dần (cùng lúc thì `id` giảm dần), cắt đúng trang.
3. Hỏi 1 câu SQL: trong các bài của trang này, người gọi đã thích bài nào (để điền `likedByMe`).

Dữ liệu thay đổi: không có.

#### Thử nhanh

Chạy trước 1 dòng `TOKEN=<token của bạn>`, rồi:

```bash
curl -X GET "http://157.66.100.87:8080/api/posts?page=0&size=20" \
  -H "Authorization: Bearer $TOKEN"
```

#### Lưu ý cho frontend

- Chưa có "theo dõi nghệ sĩ": bảng tin là bài của mọi nghệ sĩ.
- Danh sách dài: nút "Tải thêm" (W6.2) hoặc tự tải khi cuộn (M6). Trang cuối: `page == totalPages - 1`.
- Trong lúc người dùng cuộn, có bài mới được đăng chen lên đầu: trang sau sẽ lặp lại 1 bài của trang trước. Gộp thì bỏ bài trùng `id`.
- Bài của nghệ sĩ bị khóa hoặc bị đổi về người nghe thường tự biến mất (chưa bị xóa). Mở khóa thì tự hiện lại.

---

### E6. Bài đăng của 1 nghệ sĩ

`GET /api/posts/artists/{artistId}`

| Mục | Thông tin |
|---|---|
| Ai gọi được | Mọi tài khoản đã đăng nhập (`USER`, `ARTIST`, `ADMIN`) |
| Token | Cần: header `Authorization: Bearer <token>` |
| Giới hạn | 100 request / 60 giây / tài khoản (tính chung mọi module) |
| Đọc thêm | Nghiệp vụ: mục 7.3, 7.4. Code: `PostController.getArtistPosts` → `PostService.getArtistPosts` (C11, C14) |

#### Gửi lên

Trên đường dẫn: `{artistId}` là số (mã tài khoản nghệ sĩ). Ví dụ `/api/posts/artists/3`.

Tham số sau dấu `?` (query):

| Tham số | Bắt buộc | Mặc định | Luật |
|---|---|---|---|
| `page` | Không | `0` | Số trang, bắt đầu từ 0. Số âm được coi là 0 |
| `size` | Không | `20` | Số bài mỗi trang, từ 1 đến 50. Nhỏ hơn 1 thì thành 1, lớn hơn 50 thì thành 50 |

Ví dụ: `/api/posts/artists/3?page=0&size=20`

#### Thành công

Mã 200, trả về:

```json
{
  "content": [
    {
      "id": 5,
      "content": "Tối nay 20:00 mình ra bài mới \"Chiều Mưa\". Mọi người nhớ nghe nhé!",
      "imageUrls": [
        "/uploads/posts/0a1b2c3d-4e5f-4a6b-8c7d-9e0f1a2b3c4d.jpg",
        "/uploads/posts/5e6f7a8b-9c0d-4e1f-a2b3-c4d5e6f7a8b9.png"
      ],
      "artistId": 3,
      "artistName": "Mây Chiều",
      "artistAvatarUrl": "/uploads/avatars/5f3e2d1c-0b9a-4c8d-9e7f-6a5b4c3d2e1f.jpg",
      "likeCount": 12,
      "likedByMe": true,
      "createdAt": "2026-11-30T09:00:00.418237",
      "updatedAt": "2026-11-30T09:00:00.418237"
    }
  ],
  "page": 0,
  "size": 20,
  "totalElements": 7,
  "totalPages": 1
}
```

Giống E5 nhưng chỉ gồm bài của nghệ sĩ `artistId`.

#### Lỗi riêng

| Mã | `message` | Khi nào | Giao diện nên làm |
|---|---|---|---|
| 400 | `Invalid parameter: artistId` | `artistId` trên đường dẫn không phải số | Lỗi code frontend: dùng `artistId` của bài hát hoặc bài đăng |
| 400 | `Invalid parameter: page` | `page` không phải số | Lỗi code frontend |
| 400 | `Invalid parameter: size` | `size` không phải số | Lỗi code frontend |

Lỗi chung của mọi API (401, 429, 500): xem E0.5.

#### Server làm gì

1. Lấy bài của nghệ sĩ `artistId`, chỉ khi nghệ sĩ đó đang hoạt động và còn là nghệ sĩ.
2. Sắp xếp, cắt trang, điền `likedByMe` giống E5.

Dữ liệu thay đổi: không có.

#### Thử nhanh

Chạy trước 1 dòng `TOKEN=<token của bạn>`, rồi:

```bash
curl -X GET "http://157.66.100.87:8080/api/posts/artists/3?page=0&size=20" \
  -H "Authorization: Bearer $TOKEN"
```

#### Lưu ý cho frontend

- Trả trang rỗng (`content: []`, không báo lỗi) khi: không có tài khoản đó, người đó không phải nghệ sĩ, bị khóa, hoặc chưa đăng bài nào.
- Dùng cho tab "Bài đăng" trên trang nghệ sĩ (W6.3), cạnh danh sách bài hát của `docs/song.md` E5.
- `artistId` lấy từ `artistId` của bài hát, `featuredArtists[i].id`, hoặc `artistId` của 1 bài đăng.

---

### E7. Thích bài

`POST /api/posts/{postId}/like`

| Mục | Thông tin |
|---|---|
| Ai gọi được | Mọi tài khoản đã đăng nhập (`USER`, `ARTIST`, `ADMIN`) |
| Token | Cần: header `Authorization: Bearer <token>` |
| Giới hạn | 100 request / 60 giây / tài khoản (tính chung mọi module) |
| Đọc thêm | Nghiệp vụ: mục 7.6, 12. Code: `PostController.likePost` → `PostService.likePost` (C12, C14) |

#### Gửi lên

Trên đường dẫn: `{postId}` là số (mã bài đăng). Ví dụ `/api/posts/5/like`.

Không có body.

#### Thành công

Mã 200, trả về:

```json
{
  "message": "Post liked"
}
```

Luôn trả câu này khi bài hợp lệ, kể cả khi đã thích từ trước (bấm thích lần 2 không phải lỗi, lượt thích không tăng thêm). Server không trả lại số lượt thích mới.

#### Lỗi riêng

| Mã | `message` | Khi nào | Giao diện nên làm |
|---|---|---|---|
| 400 | `Post does not exist` | Không có bài với id đó, bài đã bị xóa, hoặc nghệ sĩ đăng bài đang bị khóa | Bỏ bài khỏi danh sách đang hiện, tải lại danh sách |
| 400 | `Invalid parameter: postId` | `postId` trên đường dẫn không phải số | Lỗi code frontend: dùng `post.id` |
| 400 | `User does not exist` | Hiếm: tài khoản vừa bị xóa khỏi database đúng lúc gửi | Gần như không gặp. Đăng xuất, đăng nhập lại |

Lỗi chung của mọi API (401, 429, 500): xem E0.5.

#### Server làm gì

1. Lấy người gọi. Bài phải đang hiển thị (nghệ sĩ đang hoạt động).
2. Đã thích rồi: dừng, không làm gì, vẫn trả 200.
3. Thêm 1 dòng `post_likes`. Bấm đúp làm 2 request tới cùng lúc: request sau bị ràng buộc "không trùng" của database chặn, server coi như đã thích, vẫn trả 200.
4. Cộng 1 vào `like_count` bằng 1 câu `UPDATE` (nhiều người bấm cùng lúc vẫn không mất lượt).

Dữ liệu thay đổi:

- MySQL: thêm 1 dòng `post_likes`, `posts.like_count` + 1 (chỉ khi chưa thích từ trước).

#### Thử nhanh

Chạy trước 1 dòng `TOKEN=<token của bạn>`, rồi:

```bash
curl -X POST "http://157.66.100.87:8080/api/posts/5/like" \
  -H "Authorization: Bearer $TOKEN"
```

#### Lưu ý cho frontend

- Cập nhật giao diện **ngay khi bấm** (tô đỏ tim, `likeCount + 1`), không chờ server; lỗi thì trả về như cũ (W6.1).
- Không cần tự chống bấm đúp: server đã lo. Nhưng nên khóa nút trong lúc chờ để số trên màn hình không nhảy lung tung.
- Mọi role đều thích được, kể cả nghệ sĩ thích bài của chính mình.

---

### E8. Bỏ thích bài

`DELETE /api/posts/{postId}/like`

| Mục | Thông tin |
|---|---|
| Ai gọi được | Mọi tài khoản đã đăng nhập (`USER`, `ARTIST`, `ADMIN`) |
| Token | Cần: header `Authorization: Bearer <token>` |
| Giới hạn | 100 request / 60 giây / tài khoản (tính chung mọi module) |
| Đọc thêm | Nghiệp vụ: mục 7.6, 12. Code: `PostController.unlikePost` → `PostService.unlikePost` (C12, C14) |

#### Gửi lên

Trên đường dẫn: `{postId}` là số (mã bài đăng). Ví dụ `/api/posts/5/like`.

Không có body.

#### Thành công

Mã 200, trả về:

```json
{
  "message": "Post unliked"
}
```

Luôn trả câu này khi bài hợp lệ, kể cả khi chưa từng thích (lượt thích không bị trừ).

#### Lỗi riêng

| Mã | `message` | Khi nào | Giao diện nên làm |
|---|---|---|---|
| 400 | `Post does not exist` | Không có bài với id đó, bài đã bị xóa, hoặc nghệ sĩ đăng bài đang bị khóa | Bỏ bài khỏi danh sách đang hiện, tải lại danh sách |
| 400 | `Invalid parameter: postId` | `postId` trên đường dẫn không phải số | Lỗi code frontend: dùng `post.id` |

Lỗi chung của mọi API (401, 429, 500): xem E0.5.

#### Server làm gì

1. Bài phải đang hiển thị.
2. Xóa dòng `post_likes` của (bài, người gọi).
3. Xóa được 1 dòng thì trừ 1 ở `like_count` (không bao giờ xuống dưới 0). Xóa được 0 dòng (chưa từng thích) thì không trừ.

Dữ liệu thay đổi:

- MySQL: xóa 1 dòng `post_likes`, `posts.like_count` - 1 (chỉ khi đã thích từ trước).

#### Thử nhanh

Chạy trước 1 dòng `TOKEN=<token của bạn>`, rồi:

```bash
curl -X DELETE "http://157.66.100.87:8080/api/posts/5/like" \
  -H "Authorization: Bearer $TOKEN"
```

#### Lưu ý cho frontend

- Giống E7: cập nhật giao diện ngay, lỗi thì trả về như cũ.
- Nút tim là 1 nút bật / tắt: `likedByMe` đang `true` thì gọi E8, `false` thì gọi E7.

---

### E9. Admin: gỡ bài vi phạm

`DELETE /api/admin/posts/{postId}`

| Mục | Thông tin |
|---|---|
| Ai gọi được | Chỉ tài khoản `ADMIN` |
| Token | Cần: header `Authorization: Bearer <token>` |
| Giới hạn | 100 request / 60 giây / tài khoản (tính chung mọi module) |
| Đọc thêm | Nghiệp vụ: mục 7.8, 7.9. Code: `AdminPostController.removePost` → `PostService.removePostByAdmin` (C13, C14) |

#### Gửi lên

Trên đường dẫn: `{postId}` là số (mã bài đăng). Ví dụ `/api/admin/posts/5`.

Không có body.

#### Thành công

Mã 200, trả về:

```json
{
  "message": "Post has been removed"
}
```

#### Lỗi riêng

| Mã | `message` | Khi nào | Giao diện nên làm |
|---|---|---|---|
| 400 | `Post does not exist` | Không có bài với id đó, hoặc đã bị xóa rồi | Bỏ bài khỏi danh sách đang hiện, tải lại danh sách |
| 400 | `Invalid parameter: postId` | `postId` trên đường dẫn không phải số | Lỗi code frontend: dùng `post.id` |
| 403 | `You do not have permission to access this resource` | Tài khoản không phải `ADMIN` | Gọi lại hồ sơ (role có thể vừa đổi), ẩn nút đăng bài / gỡ bài |

Lỗi chung của mọi API (401, 429, 500): xem E0.5.

#### Server làm gì

1. Kiểm tra role `ADMIN`.
2. Tìm bài theo id, bất kể nghệ sĩ đăng bài có đang hoạt động hay không.
3. Xóa giống E4: lượt thích, ảnh trong database, bài, rồi file ảnh trên ổ đĩa.

Dữ liệu thay đổi:

- MySQL: xóa các dòng `post_likes`, `post_images` của bài, xóa 1 dòng `posts`.
- Ổ đĩa: xóa các ảnh của bài.

#### Thử nhanh

Chạy trước 1 dòng `TOKEN=<token của bạn>`, rồi:

```bash
curl -X DELETE "http://157.66.100.87:8080/api/admin/posts/5" \
  -H "Authorization: Bearer $TOKEN"
```

#### Lưu ý cho frontend

- Xóa hẳn, không khôi phục được, không lưu lý do, không báo cho nghệ sĩ. Frontend hỏi xác nhận trước khi gọi.
- Chưa có API danh sách bài cho Admin: Admin tìm bài vi phạm trên bảng tin (E5) hoặc trang nghệ sĩ (E6), nút "Gỡ bài" chỉ hiện khi tài khoản là `ADMIN` (W6.6).
- Admin không sửa được bài, và không dùng được E3, E4 (đó là API của nghệ sĩ).

---

### E10. Bảng tra nhanh 9 API

| # | Method | Đường dẫn | Ai gọi | Gửi lên | Thành công trả về |
|---|---|---|---|---|---|
| E1 | POST | `/api/artist/posts` | ARTIST | form-data `content`, `images` | 1 bài đăng |
| E2 | GET | `/api/artist/posts` | ARTIST | query `page`, `size` | Trang bài đăng |
| E3 | PUT | `/api/artist/posts/{postId}` | ARTIST (bài của mình) | JSON `content` | 1 bài đăng |
| E4 | DELETE | `/api/artist/posts/{postId}` | ARTIST (bài của mình) | — | `message` |
| E5 | GET | `/api/posts` | Đã đăng nhập | query `page`, `size` | Trang bài đăng |
| E6 | GET | `/api/posts/artists/{artistId}` | Đã đăng nhập | query `page`, `size` | Trang bài đăng |
| E7 | POST | `/api/posts/{postId}/like` | Đã đăng nhập | — | `message` |
| E8 | DELETE | `/api/posts/{postId}/like` | Đã đăng nhập | — | `message` |
| E9 | DELETE | `/api/admin/posts/{postId}` | ADMIN | — | `message` |

Ảnh (`/uploads/...`) không phải API: mở thẳng bằng `BASE_URL + đường dẫn`, không cần token (E0.7).

---

## PHẦN W — HƯỚNG DẪN CHO BẠN LÀM FRONTEND WEB (REACT)

Phần này viết cho bạn làm web bằng React. Phần này nối tiếp Phần W của `docs/user.md` và `docs/song.md`: file gọi API chung (`client.js`), lưu đăng nhập (`AuthContext`), xử lý lỗi (`errors.js`), hàm tiện ích (`media.js`) đã có ở đó. Ở đây chỉ nói những gì riêng của module Post.

Chi tiết từng API (gửi gì, nhận gì, lỗi gì): Phần E.

### W1. Bức tranh chung

#### W1.1. Các màn hình của module Post

| Màn hình | Ai thấy | API dùng | Hướng dẫn |
|---|---|---|---|
| Thẻ bài đăng (dùng ở mọi danh sách): ảnh, nút tim, nút sửa / xóa / gỡ | Mọi người | E7, E8 (E3, E4, E9 tùy role) | W6.1 |
| Bảng tin `/feed` | Mọi người | E5 | W6.2 |
| Tab "Bài đăng" trên trang nghệ sĩ `/artists/:artistId` | Mọi người | E6 | W6.3 |
| Form đăng bài | Nghệ sĩ | E1 | W6.4 |
| Bài đăng của tôi `/artist/posts`, sửa nội dung, xóa | Nghệ sĩ | E2, E3, E4 | W6.5 |
| Nút "Gỡ bài" trên mỗi thẻ | Quản trị viên | E9 | W6.6 |

#### W1.2. Cấu trúc thư mục gợi ý

Thêm vào cấu trúc đã có ở `docs/user.md` W2.3 và `docs/song.md` W1.2:

| Thư mục | File | Dùng để | Xem |
|---|---|---|---|
| `api/` | `postApi.js` | 9 hàm gọi 9 API của module Post | W3 |
| | `viPost.js` | Bảng dịch message riêng của module Post | W5.1 |
| `utils/` | `post.js` | Kiểm tra ảnh trước khi gửi, "5 phút trước", đã sửa chưa | W4 |
| `post/` | `PostCard.jsx` | Thẻ 1 bài đăng | W6.1 |
| | `usePostList.js` | Danh sách bài có "Tải thêm", dùng chung cho 3 trang | W6.2 |
| | `PostComposer.jsx` | Form đăng bài | W6.4 |
| `pages/` | `FeedPage.jsx` | Bảng tin | W6.2 |
| `pages/artist/` | `MyPostsPage.jsx` | Bài đăng của tôi | W6.5 |

#### W1.3. Ba điều phải nhớ khi làm module Post

| Điều | Vì sao |
|---|---|
| Nút tim cập nhật ngay khi bấm, không chờ server | E7, E8 không trả số lượt thích mới. Chờ server rồi mới đổi thì nút có cảm giác chậm |
| Hiện nút theo role: Đăng bài cho `ARTIST`, Sửa / Xóa cho chủ bài, Gỡ bài cho `ADMIN` | Gọi sai role là 403 |
| Ảnh không sửa được sau khi đăng | Ghi rõ trên form đăng bài, để nghệ sĩ kiểm tra ảnh trước khi bấm Đăng |

---

### W2. Chuẩn bị

Dùng lại nguyên các file ở 2 tài liệu kia:

| File | Ở đâu |
|---|---|
| `src/api/client.js` | `docs/user.md` W3.1, sửa thêm ở `docs/song.md` W3.1 |
| `src/auth/AuthContext.jsx` (cho biết `user.id`, `user.role`) | `docs/user.md` W4.2 |
| `src/auth/RequireAuth.jsx` (chặn trang theo role) | `docs/user.md` W4.3 |
| `src/api/errors.js`, `src/api/viSong.js` | `docs/user.md` W5.1, `docs/song.md` W5.1 (mở rộng tiếp ở W5.1 dưới đây) |
| `src/utils/media.js` (`mediaUrl`, `formatDateTime`) | `docs/song.md` W4 |

Khai báo thêm 2 trang (cùng chỗ khai báo `<Routes>` ở `docs/user.md` W4.3):

```jsx
<Route path="/feed" element={<RequireAuth><FeedPage /></RequireAuth>} />
<Route path="/artist/posts" element={<RequireAuth roles={["ARTIST"]}><MyPostsPage /></RequireAuth>} />
```

Tab "Bài đăng" nằm trong trang nghệ sĩ có sẵn (`/artists/:artistId`, `docs/song.md` W6.5), không cần route mới.

---

### W3. File gọi API: `src/api/postApi.js`

```js
import client from "./client";

// Mọi hàm trả thẳng dữ liệu (res.data), lỗi thì ném ra để màn hình tự bắt
const data = (res) => res.data;

// ===== Nghệ sĩ (E1 → E4) =====
export const artistPostApi = {
  create: (content, images = []) => {                                                    // E1
    const form = new FormData();
    form.append("content", content);
    images.forEach((file) => form.append("images", file)); // lặp key, đúng thứ tự
    return client.post("/api/artist/posts", form, { timeout: 60000 }).then(data);
  },
  mine: (page = 0, size = 20) => client.get("/api/artist/posts", { params: { page, size } }).then(data), // E2
  update: (postId, content) => client.put(`/api/artist/posts/${postId}`, { content }).then(data),        // E3
  remove: (postId) => client.delete(`/api/artist/posts/${postId}`).then(data),                           // E4
};

// ===== Mọi người (E5 → E8) =====
export const postApi = {
  feed: (page = 0, size = 20) => client.get("/api/posts", { params: { page, size } }).then(data),        // E5
  ofArtist: (artistId, page = 0, size = 20) =>
    client.get(`/api/posts/artists/${artistId}`, { params: { page, size } }).then(data),                 // E6
  like: (postId) => client.post(`/api/posts/${postId}/like`).then(data),                                 // E7
  unlike: (postId) => client.delete(`/api/posts/${postId}/like`).then(data),                             // E8
};

// ===== Quản trị viên (E9) =====
export const adminPostApi = {
  remove: (postId) => client.delete(`/api/admin/posts/${postId}`).then(data),                            // E9
};
```

| Chỗ | Giải thích |
|---|---|
| 3 nhóm hàm | Giống 3 Controller ở backend, nhìn tên là biết ai gọi được |
| `images.forEach(... append("images", file))` | Mỗi ảnh 1 phần cùng tên `images`. Không ảnh thì không `append` gì |
| `timeout: 60000` ở `create` | 4 ảnh 2MB trên mạng chậm có thể lâu hơn 20 giây mặc định của `client.js` |
| `params: { page, size }` | axios tự ghép thành `?page=0&size=20` |
| Không tự đặt `Content-Type` | Gửi `FormData` thì axios tự điền `multipart/form-data` kèm `boundary` |

---

### W4. Hàm tiện ích: `src/utils/post.js`

```js
// Giới hạn của backend, để kiểm tra trước khi gửi
export const POST_LIMITS = {
  contentMax: 2000,
  maxImages: 4,
  imageMaxBytes: 2 * 1024 * 1024,
  imageTypes: ["image/jpeg", "image/png", "image/webp"],
};

// Kiểm tra danh sách ảnh (mảng File). Trả câu lỗi, hoặc null nếu hợp lệ
export function checkImages(files) {
  if (files.length > POST_LIMITS.maxImages) return "Mỗi bài đăng tối đa 4 ảnh";
  for (const file of files) {
    if (!POST_LIMITS.imageTypes.includes(file.type)) return `Ảnh "${file.name}" không phải JPG, PNG hoặc WEBP`;
    if (file.size > POST_LIMITS.imageMaxBytes) return `Ảnh "${file.name}" lớn hơn 2MB`;
  }
  return null;
}

// Giờ của server ("2026-11-30T09:00:00.418237", giờ Việt Nam) → đối tượng Date đúng thời điểm
function parseServerTime(value) {
  return new Date(value.slice(0, 19) + "+07:00");
}

// "5 phút trước", "3 giờ trước", "2 ngày trước"; quá 7 ngày thì hiện ngày tháng
export function timeAgo(value) {
  const seconds = Math.max(0, (Date.now() - parseServerTime(value).getTime()) / 1000);
  if (seconds < 60) return "Vừa xong";
  if (seconds < 3600) return `${Math.floor(seconds / 60)} phút trước`;
  if (seconds < 86400) return `${Math.floor(seconds / 3600)} giờ trước`;
  if (seconds < 7 * 86400) return `${Math.floor(seconds / 86400)} ngày trước`;
  const [y, m, d] = value.split("T")[0].split("-");
  return `${d}/${m}/${y}`;
}

// Bài đã được sửa nội dung chưa
export function isEdited(post) {
  return post.updatedAt !== post.createdAt;
}

// Gộp trang mới vào danh sách đang hiện, bỏ bài trùng id (bài mới chen lên đầu lúc đang cuộn)
export function mergePosts(oldList, newList) {
  const seen = new Set(oldList.map((p) => p.id));
  return [...oldList, ...newList.filter((p) => !seen.has(p.id))];
}
```

| Hàm | Vì sao cần |
|---|---|
| `checkImages` | Server xét loại file khai báo (`file.type`) và dung lượng từng ảnh. Kiểm tra trước đỡ phải tải lên rồi mới biết sai |
| `parseServerTime` | Giờ server không có múi giờ. Gắn `+07:00` thì máy đặt ở múi giờ nào cũng tính đúng "bao lâu trước" |
| `isEdited` | Bài chưa sửa thì `updatedAt` bằng đúng từng chữ số `createdAt` (E0.6), so chuỗi là đủ |
| `mergePosts` | E5 sắp mới nhất trước: có bài mới đăng trong lúc cuộn thì trang sau lặp lại 1 bài |

---

### W5. Xử lý lỗi

#### W5.1. Thêm bảng dịch của module Post vào `src/api/errors.js`

Tạo file `src/api/viPost.js`. Chỉ gồm các message chưa có trong bảng của module User và Song (lỗi ảnh, lỗi đăng nhập... đã có sẵn):

```js
// Bảng dịch message riêng của module Post (W5.3): message gốc của server → câu hiển thị
// Message dùng chung (lỗi ảnh, đăng nhập, quyền...) đã có trong VI_USER, VI_SONG
export const VI_POST = {
  // ----- Kiểm tra dữ liệu gửi lên (ô nhập sai mẫu) -----
  "Content is required": "Vui lòng nhập nội dung bài đăng",
  "Content must not exceed 2000 characters": "Nội dung tối đa 2000 ký tự",
  "Maximum 4 images": "Mỗi bài đăng tối đa 4 ảnh",
  // ----- Bài đăng -----
  "Post does not exist": "Bài đăng không tồn tại hoặc đã bị xóa",
  "Only active artists can manage posts": "Chỉ nghệ sĩ đang hoạt động mới đăng, sửa, xóa được bài",
};
```

Sửa `src/api/errors.js` (bản đã sửa ở `docs/song.md` W5.1, hoặc `docs/playlist.md` W5.1 nếu đã làm module Playlist), 2 chỗ:

| # | Chỗ | Sửa thành |
|---|---|---|
| 1 | Đầu file | Thêm dòng `import { VI_POST } from "./viPost";` |
| 2 | `export const VI = { ...VI_USER, ...VI_SONG };` (hoặc có thêm `...VI_PLAYLIST`) | Thêm `...VI_POST` vào cuối, ví dụ `export const VI = { ...VI_USER, ...VI_SONG, ...VI_PLAYLIST, ...VI_POST };` |

`translateMessage`, `getErrorMessage` không phải sửa gì: message có phần thay đổi của module Post (`Invalid parameter: <tên>`, `Invalid value for <tên trường>`) đã được `VI_PATTERNS` của module Song lo.

#### W5.2. Lỗi cần xử lý riêng ở module Post

Ngoài 4 lỗi chung ở `docs/user.md` W5.2 (401, 403, 429, lỗi mạng):

| Lỗi | Gặp ở | Làm gì |
|---|---|---|
| `Post does not exist` khi thích / bỏ thích | Nút tim | Bài vừa bị xóa hoặc nghệ sĩ vừa bị khóa: bỏ bài khỏi danh sách đang hiện, báo nhẹ "Bài đăng không còn" |
| `Post does not exist` khi sửa / xóa | Trang "Bài đăng của tôi" | Bài đã bị xóa ở tab khác hoặc bị Admin gỡ: bỏ khỏi danh sách |
| `Post does not exist` khi Admin gỡ | Nút "Gỡ bài" | Bài đã bị gỡ rồi: bỏ khỏi danh sách, không báo lỗi |
| 403 ở API nghệ sĩ | Form đăng bài, trang "Bài đăng của tôi" | Role vừa bị đổi: gọi lại hồ sơ (`reloadProfile`, `docs/user.md` W4.2), chuyển về trang chủ |
| Lỗi ảnh (`Image must not exceed 2MB`...) | Form đăng bài | Hiện dưới khu chọn ảnh. Không xóa nội dung đã gõ |

#### W5.3. Bảng dịch toàn bộ message của module Post

Đây là mọi message module Post có thể trả về khi lỗi: 18 message, đúng từng chữ trong code. Cột "Có sẵn ở" cho biết câu tiếng Việt nằm ở bảng nào (`VI_USER`, `VI_SONG` có từ trước, `VI_POST` mới thêm ở W5.1).

**1. Kiểm tra dữ liệu gửi lên (ô nhập sai mẫu)**

| `message` server trả về | Mã | Hiện cho người dùng | Có sẵn ở | Nên làm |
|---|---|---|---|---|
| `Content is required` | 400 | Vui lòng nhập nội dung bài đăng | `VI_POST` | Báo đỏ ô nội dung, khóa nút Đăng khi ô trống |
| `Content must not exceed 2000 characters` | 400 | Nội dung tối đa 2000 ký tự | `VI_POST` | Hiện bộ đếm x/2000 dưới ô nội dung |
| `Maximum 4 images` | 400 | Mỗi bài đăng tối đa 4 ảnh | `VI_POST` | Không cho chọn thêm khi đã đủ 4 ảnh |
| `Invalid value for <tên trường>` | 400 | Dữ liệu gửi lên không hợp lệ | `VI_PATTERNS` (Song) | Lỗi code frontend: key `images` phải là file, không phải chữ |
| `Invalid parameter: <tên>` | 400 | Đường dẫn hoặc tham số không hợp lệ | `VI_PATTERNS` (Song) | Lỗi code frontend: `postId`, `artistId`, `page`, `size` phải là số |
| `Invalid request data` | 400 | Dữ liệu gửi lên không hợp lệ | `VI_SONG` | Lỗi code frontend: kiểm tra JSON gửi lên (E3) |

**2. Bài đăng**

| `message` server trả về | Mã | Hiện cho người dùng | Có sẵn ở | Nên làm |
|---|---|---|---|---|
| `Post does not exist` | 400 | Bài đăng không tồn tại hoặc đã bị xóa | `VI_POST` | Bỏ bài khỏi danh sách đang hiện, tải lại danh sách |
| `Only active artists can manage posts` | 400 | Chỉ nghệ sĩ đang hoạt động mới đăng, sửa, xóa được bài | `VI_POST` | Gọi lại hồ sơ (role có thể vừa đổi), ẩn khu vực nghệ sĩ |
| `User does not exist` | 400 | Không tìm thấy tài khoản | `VI_SONG` | Gần như không gặp. Đăng xuất, đăng nhập lại |

**3. Ảnh**

| `message` server trả về | Mã | Hiện cho người dùng | Có sẵn ở | Nên làm |
|---|---|---|---|---|
| `Image must not exceed 2MB` | 400 | Ảnh tối đa 2MB | `VI_SONG` | Kiểm tra dung lượng từng ảnh trước khi gửi |
| `Only JPG, PNG or WEBP images are allowed` | 400 | Chỉ nhận ảnh JPG, PNG hoặc WEBP | `VI_SONG` | Kiểm tra loại ảnh trước khi gửi |
| `Invalid or corrupted image file` | 400 | File không phải ảnh hợp lệ hoặc đã bị hỏng | `VI_SONG` | Báo chọn ảnh khác |
| `File is too large` | 413 | File quá lớn | `VI_SONG` | Kiểm tra dung lượng trước khi gửi (mỗi ảnh tối đa 2MB) |

**4. Đăng nhập, quyền, hệ thống**

| `message` server trả về | Mã | Hiện cho người dùng | Có sẵn ở | Nên làm |
|---|---|---|---|---|
| `Unauthorized, please login` | 401 | Vui lòng đăng nhập lại | `VI_SONG` | Xóa token, chuyển về trang đăng nhập |
| `Your session has ended. Your account may have been logged in on another device` | 401 | Phiên đăng nhập đã kết thúc (có thể tài khoản vừa đăng nhập ở nơi khác). Vui lòng đăng nhập lại | `VI_SONG` | Xóa token, báo cho người dùng, chuyển về trang đăng nhập |
| `You do not have permission to access this resource` | 403 | Bạn không có quyền thực hiện thao tác này | `VI_SONG` | Gọi lại hồ sơ (role có thể vừa đổi), ẩn nút đăng bài / gỡ bài |
| `Too many requests. Please try again in N seconds` | 429 | Bạn thao tác quá nhanh, vui lòng thử lại sau N giây | Xử lý riêng mã 429 | Đọc header Retry-After, khóa nút đúng số giây |
| `Internal server error` | 500 | Hệ thống đang gặp sự cố, vui lòng thử lại sau | `VI_SONG` | Báo backend kèm thời điểm và API bị lỗi |

Câu trả về khi **thành công** (không cần dịch, không hiện cho người dùng): `Post has been deleted`, `Post liked`, `Post unliked`, `Post has been removed`.

---

### W6. Từng màn hình

Mọi đoạn code dưới đây dùng `getErrorMessage`, `getRawMessage` (ở `src/api/errors.js`) để hiện lỗi và `useAuth` (`docs/user.md` W4.2) để biết người đang xem là ai.

#### W6.1. Thẻ bài đăng: `src/post/PostCard.jsx`

1 thẻ dùng ở mọi danh sách (bảng tin, trang nghệ sĩ, bài của tôi). Thẻ tự lo nút tim; các nút Sửa, Xóa, Gỡ bài báo lên trang cha qua `onChanged`, `onRemoved`.

```jsx
import { useState } from "react";
import { Link } from "react-router-dom";
import { postApi, artistPostApi, adminPostApi } from "../api/postApi";
import { getErrorMessage, getRawMessage } from "../api/errors";
import { useAuth } from "../auth/AuthContext";
import { mediaUrl } from "../utils/media";
import { isEdited, POST_LIMITS, timeAgo } from "../utils/post";

// post: 1 PostResponse. onChanged(post): bài đã đổi. onRemoved(postId): bài đã mất
export default function PostCard({ post, onChanged, onRemoved }) {
  const { user } = useAuth();
  const [liking, setLiking] = useState(false);
  const [editing, setEditing] = useState(false);
  const [draft, setDraft] = useState(post.content);
  const [error, setError] = useState("");

  const isMine = user?.role === "ARTIST" && user.id === post.artistId;
  const isAdmin = user?.role === "ADMIN";

  // Nút tim: đổi giao diện ngay, gọi server sau, lỗi thì trả lại như cũ
  async function toggleLike() {
    if (liking) return;
    const before = post;
    const after = {
      ...post,
      likedByMe: !post.likedByMe,
      likeCount: post.likeCount + (post.likedByMe ? -1 : 1),
    };
    onChanged(after);
    setLiking(true);
    try {
      if (before.likedByMe) await postApi.unlike(post.id);   // E8
      else await postApi.like(post.id);                       // E7
    } catch (e) {
      if (getRawMessage(e) === "Post does not exist") onRemoved(post.id);
      else { onChanged(before); setError(getErrorMessage(e)); }
    } finally {
      setLiking(false);
    }
  }

  async function saveEdit() {                                 // E3
    if (draft.trim() === "") return setError("Vui lòng nhập nội dung bài đăng");
    try {
      onChanged(await artistPostApi.update(post.id, draft));
      setEditing(false);
      setError("");
    } catch (e) {
      if (getRawMessage(e) === "Post does not exist") onRemoved(post.id);
      else setError(getErrorMessage(e));
    }
  }

  async function remove(asAdmin) {                            // E4 hoặc E9
    if (!window.confirm(asAdmin ? "Gỡ bài này? Không thể hoàn tác." : "Xóa bài này? Không thể hoàn tác.")) return;
    try {
      await (asAdmin ? adminPostApi.remove(post.id) : artistPostApi.remove(post.id));
      onRemoved(post.id);
    } catch (e) {
      if (getRawMessage(e) === "Post does not exist") onRemoved(post.id); // đã bị xóa từ trước
      else setError(getErrorMessage(e));
    }
  }

  return (
    <article className="post-card">
      <header>
        <img src={mediaUrl(post.artistAvatarUrl) ?? "/default-avatar.png"} alt="" width={40} height={40} />
        <Link to={`/artists/${post.artistId}`}>{post.artistName}</Link>
        <small>{timeAgo(post.createdAt)}{isEdited(post) && " · (đã chỉnh sửa)"}</small>
        {isMine && !editing && <button onClick={() => setEditing(true)}>Sửa</button>}
        {isMine && <button onClick={() => remove(false)}>Xóa</button>}
        {isAdmin && <button onClick={() => remove(true)}>Gỡ bài</button>}
      </header>

      {editing ? (
        <div>
          <textarea value={draft} onChange={(e) => setDraft(e.target.value)} maxLength={POST_LIMITS.contentMax} />
          <small>{draft.length}/{POST_LIMITS.contentMax}</small>
          <button onClick={() => { setEditing(false); setDraft(post.content); }}>Hủy</button>
          <button onClick={saveEdit}>Lưu</button>
        </div>
      ) : (
        <p style={{ whiteSpace: "pre-wrap" }}>{post.content}</p>
      )}

      {post.imageUrls.length > 0 && (
        <div className={`post-images count-${post.imageUrls.length}`}>
          {post.imageUrls.map((url) => (
            <img key={url} src={mediaUrl(url)} alt="" loading="lazy" />
          ))}
        </div>
      )}

      <footer>
        <button onClick={toggleLike} aria-pressed={post.likedByMe}>
          {post.likedByMe ? "♥" : "♡"} {post.likeCount}
        </button>
      </footer>
      {error && <p className="error">{error}</p>}
    </article>
  );
}
```

| Chỗ | Giải thích |
|---|---|
| `toggleLike` | Cập nhật ngay (`onChanged(after)`), rồi mới gọi E7 / E8. Lỗi thì trả lại `before`. Server không trả số mới nên phải tự cộng / trừ |
| `if (liking) return` | Không cho bấm khi request trước chưa xong, để số trên màn hình không nhảy lung tung |
| `isMine` | So `user.id` với `post.artistId`. Chỉ chủ bài thấy Sửa, Xóa (người khác bấm cũng chỉ nhận `Post does not exist`) |
| `isAdmin` | Chỉ `ADMIN` thấy "Gỡ bài" |
| `whiteSpace: "pre-wrap"` | Giữ xuống dòng của nội dung. React tự hiện chữ thường, không chạy mã lạ trong nội dung |
| `loading="lazy"` | Ảnh ở dưới chưa cuộn tới thì chưa tải |
| Sửa chỉ có ô nội dung | Ảnh không sửa được (E3) |

Lưới ảnh gợi ý (CSS): 1 ảnh thì rộng hết thẻ; 2 ảnh chia đôi; 3 ảnh: 1 lớn bên trái, 2 nhỏ bên phải; 4 ảnh: lưới 2 × 2. Dùng `object-fit: cover` cho ảnh vuông vức. Bấm ảnh thì mở ảnh to (tùy chọn).

#### W6.2. Bảng tin: `src/post/usePostList.js` và `src/pages/FeedPage.jsx`

3 danh sách (bảng tin, bài của 1 nghệ sĩ, bài của tôi) giống hệt nhau, chỉ khác hàm gọi API. Gom phần chung vào 1 hook:

```js
import { useEffect, useState } from "react";
import { getErrorMessage } from "../api/errors";
import { mergePosts } from "../utils/post";

// fetchPage(page): hàm gọi API trả 1 PageResponse. deps: tải lại từ đầu khi các giá trị này đổi
export function usePostList(fetchPage, deps = []) {
  const [posts, setPosts] = useState([]);
  const [page, setPage] = useState(0);
  const [hasMore, setHasMore] = useState(false);
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState("");

  async function load(nextPage) {
    setLoading(true);
    try {
      const data = await fetchPage(nextPage);
      setPosts((old) => (nextPage === 0 ? data.content : mergePosts(old, data.content)));
      setPage(nextPage);
      setHasMore(nextPage < data.totalPages - 1);
      setError("");
    } catch (e) {
      setError(getErrorMessage(e));
    } finally {
      setLoading(false);
    }
  }

  useEffect(() => { load(0); }, deps);

  return {
    posts, loading, error, hasMore,
    loadMore: () => !loading && load(page + 1),
    reload: () => load(0),
    addFirst: (post) => setPosts((list) => [post, ...list]),                              // bài vừa đăng
    replace: (post) => setPosts((list) => list.map((p) => (p.id === post.id ? post : p))), // bài vừa đổi
    remove: (postId) => setPosts((list) => list.filter((p) => p.id !== postId)),          // bài vừa mất
  };
}
```

```jsx
import { useAuth } from "../auth/AuthContext";
import { postApi } from "../api/postApi";
import { usePostList } from "../post/usePostList";
import PostCard from "../post/PostCard";
import PostComposer from "../post/PostComposer";

export default function FeedPage() {
  const { user } = useAuth();
  const list = usePostList((page) => postApi.feed(page, 20));          // E5

  return (
    <div>
      <h1>Bảng tin</h1>
      {user?.role === "ARTIST" && <PostComposer onPosted={list.addFirst} />}
      {list.error && <p className="error">{list.error}</p>}
      {!list.loading && list.posts.length === 0 && <p>Chưa có bài đăng nào.</p>}
      {list.posts.map((post) => (
        <PostCard key={post.id} post={post} onChanged={list.replace} onRemoved={list.remove} />
      ))}
      {list.hasMore && <button onClick={list.loadMore} disabled={list.loading}>Tải thêm</button>}
    </div>
  );
}
```

- Form đăng bài chỉ hiện cho nghệ sĩ.
- Muốn tự tải khi cuộn gần cuối (thay nút "Tải thêm"): dùng `IntersectionObserver` theo dõi 1 phần tử ở cuối danh sách, khi phần tử đó hiện ra thì gọi `list.loadMore()`.

#### W6.3. Tab "Bài đăng" trên trang nghệ sĩ

Trang nghệ sĩ có sẵn ở `docs/song.md` W6.5 (tên, ảnh, bài hát). Thêm 1 tab:

```jsx
import { useParams } from "react-router-dom";
import { postApi } from "../api/postApi";
import { usePostList } from "../post/usePostList";
import PostCard from "../post/PostCard";

function ArtistPostsTab() {
  const { artistId } = useParams();
  const list = usePostList((page) => postApi.ofArtist(artistId, page, 20), [artistId]);   // E6

  if (!list.loading && list.posts.length === 0) return <p>Nghệ sĩ chưa đăng bài nào.</p>;
  return (
    <div>
      {list.posts.map((post) => (
        <PostCard key={post.id} post={post} onChanged={list.replace} onRemoved={list.remove} />
      ))}
      {list.hasMore && <button onClick={list.loadMore} disabled={list.loading}>Tải thêm</button>}
    </div>
  );
}
```

- `[artistId]`: bấm sang trang nghệ sĩ khác thì tải lại từ đầu.
- E6 trả trang rỗng (không báo lỗi) cả khi nghệ sĩ không tồn tại hay bị khóa. Phần đầu trang nghệ sĩ (`docs/song.md` E5) đã báo `Artist does not exist` cho các trường hợp đó.

#### W6.4. Form đăng bài: `src/post/PostComposer.jsx`

```jsx
import { useEffect, useState } from "react";
import { artistPostApi } from "../api/postApi";
import { getErrorMessage } from "../api/errors";
import { checkImages, POST_LIMITS } from "../utils/post";

// onPosted(post): đăng xong, đưa bài mới lên đầu danh sách
export default function PostComposer({ onPosted }) {
  const [content, setContent] = useState("");
  const [images, setImages] = useState([]);        // mảng File, đúng thứ tự chọn
  const [previews, setPreviews] = useState([]);    // địa chỉ tạm để xem trước
  const [error, setError] = useState("");
  const [sending, setSending] = useState(false);

  // Tạo / dọn địa chỉ xem trước mỗi khi danh sách ảnh đổi
  useEffect(() => {
    const urls = images.map((file) => URL.createObjectURL(file));
    setPreviews(urls);
    return () => urls.forEach((u) => URL.revokeObjectURL(u));
  }, [images]);

  function pickImages(e) {
    const picked = [...e.target.files];
    e.target.value = ""; // cho phép chọn lại đúng file vừa chọn
    const next = [...images, ...picked];
    const problem = checkImages(next);
    if (problem) return setError(problem);
    setError("");
    setImages(next);
  }

  function removeImage(index) {
    setImages(images.filter((_, i) => i !== index));
  }

  async function submit(e) {
    e.preventDefault();
    if (content.trim() === "") return setError("Vui lòng nhập nội dung bài đăng");
    setSending(true);
    setError("");
    try {
      const post = await artistPostApi.create(content, images);   // E1
      onPosted(post);
      setContent("");
      setImages([]);
    } catch (err) {
      setError(getErrorMessage(err));   // giữ nguyên nội dung và ảnh để sửa rồi gửi lại
    } finally {
      setSending(false);
    }
  }

  return (
    <form onSubmit={submit} className="post-composer">
      <textarea
        placeholder="Chia sẻ điều gì đó với người nghe..."
        value={content}
        onChange={(e) => setContent(e.target.value)}
        maxLength={POST_LIMITS.contentMax}
      />
      <small>{content.length}/{POST_LIMITS.contentMax}</small>

      <div className="previews">
        {previews.map((url, i) => (
          <div key={url}>
            <img src={url} alt="" width={80} height={80} />
            <button type="button" onClick={() => removeImage(i)}>×</button>
          </div>
        ))}
      </div>

      <label>
        Thêm ảnh ({images.length}/{POST_LIMITS.maxImages})
        <input type="file" multiple accept="image/jpeg,image/png,image/webp"
               onChange={pickImages} disabled={images.length >= POST_LIMITS.maxImages} />
      </label>
      <small>Ảnh không sửa được sau khi đăng.</small>

      {error && <p className="error">{error}</p>}
      <button type="submit" disabled={sending || content.trim() === ""}>{sending ? "Đang đăng..." : "Đăng"}</button>
    </form>
  );
}
```

| Chỗ | Giải thích |
|---|---|
| `multiple` | Cho chọn nhiều ảnh 1 lần. Chọn tiếp lần sau thì cộng dồn, tối đa 4 |
| `checkImages(next)` | Kiểm tra cả danh sách sau khi cộng dồn: số ảnh, loại, dung lượng (W4) |
| `URL.createObjectURL` | Xem trước ảnh ngay trên máy. Dọn bằng `revokeObjectURL` để không tốn bộ nhớ |
| `disabled={sending ...}` | Bấm Đăng 2 lần sẽ đăng 2 bài giống nhau |
| Lỗi thì giữ nội dung | Người dùng chỉ cần bỏ ảnh sai rồi bấm lại, không phải gõ lại |

#### W6.5. Bài đăng của tôi: `src/pages/artist/MyPostsPage.jsx`

```jsx
import { artistPostApi } from "../../api/postApi";
import { usePostList } from "../../post/usePostList";
import PostCard from "../../post/PostCard";
import PostComposer from "../../post/PostComposer";

export default function MyPostsPage() {
  const list = usePostList((page) => artistPostApi.mine(page, 20));     // E2

  return (
    <div>
      <h1>Bài đăng của tôi</h1>
      <PostComposer onPosted={list.addFirst} />
      {list.error && <p className="error">{list.error}</p>}
      {!list.loading && list.posts.length === 0 && <p>Bạn chưa đăng bài nào.</p>}
      {list.posts.map((post) => (
        <PostCard key={post.id} post={post} onChanged={list.replace} onRemoved={list.remove} />
      ))}
      {list.hasMore && <button onClick={list.loadMore} disabled={list.loading}>Tải thêm</button>}
    </div>
  );
}
```

- Nút Sửa, Xóa tự hiện trên mọi thẻ vì đều là bài của mình (`isMine` ở W6.1).
- Trang được chặn bằng `RequireAuth roles={["ARTIST"]}` (W2). Gặp 403 (role vừa bị đổi): gọi lại hồ sơ, chuyển về trang chủ.
- Sửa xong (E3) thẻ tự thay bằng bài mới; xóa xong (E4) thẻ tự biến mất. Không phải tải lại cả trang.

#### W6.6. Quản trị viên gỡ bài

Đã có sẵn trong `PostCard` (W6.1): tài khoản `ADMIN` thấy nút "Gỡ bài" trên mọi thẻ ở bảng tin và trang nghệ sĩ.

- Hỏi xác nhận trước khi gọi E9. Gỡ là xóa hẳn, không khôi phục được.
- Gặp `Post does not exist`: bài đã bị xóa từ trước, cứ bỏ khỏi danh sách.
- Chưa có trang danh sách bài riêng cho Admin, chưa ghi lý do gỡ (mục 14).

---

### W7. Lỗi hay gặp khi làm web

| Triệu chứng | Nguyên nhân | Cách sửa |
|---|---|---|
| Đăng bài báo 415, hoặc server không đọc được form | Gửi JSON, hoặc tự đặt `Content-Type` cho `FormData` | Dùng `artistPostApi.create` (W3) |
| Đăng bài báo `Content is required` dù đã gõ | Gõ sai key: `text`, `body`, `message` | Key đúng là `content` |
| Ảnh không lên dù đã chọn | Gõ sai key: `image`, `files`, `images[]` | Key đúng là `images`, lặp lại cho từng ảnh |
| Đăng bài báo `Maximum 4 images` dù chỉ chọn 4 ảnh | Có thêm 1 phần `images` rỗng (`append` cả khi không có file) | Chỉ `append` những file thật |
| Đăng bài báo `Only JPG, PNG or WEBP images are allowed` | Ảnh GIF, HEIC, hoặc ảnh không rõ loại | `checkImages` (W4), `accept="image/jpeg,image/png,image/webp"` |
| Bấm tim mà số không đổi | Chờ server trả số mới (server không trả) | Tự cộng / trừ ngay khi bấm (W6.1) |
| Bấm tim nhanh nhiều lần thì số lệch với server | Không khóa nút khi request trước chưa xong | Biến `liking` (W6.1) |
| Sửa bài xong ảnh biến mất | Tự ghép bài mới từ form thay vì dùng response | Dùng đúng response của E3 |
| Hiện "(đã chỉnh sửa)" ở mọi bài | So `updatedAt` với `createdAt` sau khi đổi sang `Date` hoặc cắt bớt | So nguyên chuỗi (`isEdited`, W4) |
| "5 phút trước" lệch 7 tiếng | `new Date(createdAt)` trên máy không đặt múi giờ Việt Nam | `timeAgo` gắn `+07:00` (W4) |
| Nội dung dính thành 1 dòng | Không giữ xuống dòng | `white-space: pre-wrap` |
| Bài bị lặp khi bấm "Tải thêm" | Có bài mới đăng chen lên đầu | `mergePosts` bỏ bài trùng `id` (W4) |
| Người nghe thấy nút "Đăng bài" rồi bấm thì 403 | Không ẩn theo role | Chỉ hiện khi `user.role === "ARTIST"` |
| Nghệ sĩ thấy nút Sửa trên bài của nghệ sĩ khác | Chỉ xét role, quên so `artistId` | `isMine` (W6.1) |
| Ảnh vỡ | Quên ghép `BASE_URL` | `mediaUrl(url)` |

---

### W8. Checklist trước khi bàn giao web

- [ ] Bảng tin hiện đúng bài mới nhất trước, có "Tải thêm", không lặp bài.
- [ ] Mỗi thẻ: ảnh đại diện (có ảnh mặc định), nghệ danh bấm được sang trang nghệ sĩ, "5 phút trước", "(đã chỉnh sửa)" khi có, nội dung giữ xuống dòng, lưới 1–4 ảnh.
- [ ] Nút tim đổi ngay khi bấm, lỗi thì trả lại; không cho bấm khi request trước chưa xong.
- [ ] Trang nghệ sĩ có tab "Bài đăng"; nghệ sĩ chưa đăng bài thì hiện thông báo trống.
- [ ] Chỉ nghệ sĩ thấy form đăng bài; bộ đếm 2000 ký tự; tối đa 4 ảnh; kiểm tra loại và 2MB từng ảnh; có ảnh xem trước, bỏ được từng ảnh.
- [ ] Nút Đăng khóa khi ô trống và khi đang gửi; đăng xong bài mới lên đầu danh sách; lỗi thì giữ nguyên nội dung.
- [ ] Chỉ chủ bài thấy Sửa, Xóa; sửa chỉ đổi nội dung; xóa có hỏi xác nhận.
- [ ] Chỉ Admin thấy "Gỡ bài"; có hỏi xác nhận.
- [ ] `Post does not exist` ở mọi nút: bài tự biến mất khỏi danh sách.
- [ ] Mọi message lỗi hiện bằng tiếng Việt (bảng W5.3).
- [ ] Chạy thật trên Vercel: ảnh hiện được, đăng được bài có ảnh.

---

## PHẦN M — HƯỚNG DẪN CHO BẠN LÀM MOBILE APP (REACT NATIVE)

Phần này viết cho bạn làm app điện thoại bằng React Native, theo kiểu **Expo**. Phần này nối tiếp Phần M của `docs/user.md` và `docs/song.md`: địa chỉ server, cho phép gọi `http`, lưu token, `client.js` (cùng 2 hàm `withQuery`, `uploadForm`), `AuthContext`, xử lý lỗi đã có ở đó.

Luồng màn hình và cách xử lý từng lỗi giống hệt web: đọc W6 và bảng dịch W5.3. Phần M chỉ nói những chỗ mobile khác web.

### M1. Mobile khác web ở đâu (với module Post)?

| Việc | Web (Phần W) | Mobile |
|---|---|---|
| Gọi API | axios | `request`, `withQuery`, `uploadForm` (M3) |
| Chọn ảnh | `<input type="file" multiple>`, gửi đối tượng `File` | `expo-image-picker` chọn nhiều ảnh, đổi sang JPG bằng `expo-image-manipulator`, gửi `{ uri, name, type }` (M4) |
| Ảnh HEIC của iPhone | Hiếm gặp | Hay gặp: phải đổi sang JPG trước khi gửi (M4) |
| Danh sách dài | Nút "Tải thêm" | `FlatList` tự tải khi cuộn gần cuối, kéo xuống để làm mới (M6) |
| Lưới ảnh | CSS | `View` + `Image` có `width`, `height` (M5) |
| Hỏi xác nhận | `window.confirm` | `Alert.alert` (M5) |
| Nút tim | `button` | `Pressable`, cùng cách cập nhật ngay (M5) |

---

### M2. Chuẩn bị

| Dùng lại | Ở đâu |
|---|---|
| `src/api/client.js` có `request`, `withQuery`, `uploadForm` | `docs/user.md` M5.1, `docs/song.md` M2.3 |
| `src/api/errors.js` | `docs/user.md` M6, mở rộng ở `docs/song.md` M3 |
| `src/utils/media.js` | `docs/song.md` W4 (dùng được nguyên trên mobile) |
| `expo-image-picker`, `expo-image-manipulator` | Đã cài ở `docs/user.md` M8 |

Thêm vào app:

1. **Bảng dịch.** Chép file `src/api/viPost.js` của web (W5.1) sang. Trong `src/api/errors.js` của app, gộp `VI_POST` vào object `VI`.
2. **Hàm tiện ích.** Chép `src/utils/post.js` của web (W4) sang. Dùng được nguyên `timeAgo`, `isEdited`, `mergePosts`, `POST_LIMITS`. `checkImages` không cần, vì ảnh luôn được đổi sang JPG nhỏ trước khi gửi (M4).
3. **Màn hình.** Khai báo thêm trong phần "đã đăng nhập" của `RootNavigator` (`docs/user.md` M7):

```jsx
<Stack.Screen name="Feed" component={FeedScreen} options={{ title: "Bảng tin" }} />
<Stack.Screen name="ComposePost" component={ComposePostScreen} options={{ title: "Đăng bài" }} />
<Stack.Screen name="MyPosts" component={MyPostsScreen} options={{ title: "Bài đăng của tôi" }} />
```

---

### M3. File gọi API: `src/api/postApi.js`

Tên hàm giống hệt web (W3). Khác: dùng `request`, `withQuery`, `uploadForm`, và ảnh là `{ uri, name, type }` thay cho `File`.

```js
import { request, uploadForm, withQuery } from "./client";

// ===== Nghệ sĩ (E1 → E4) =====
export const artistPostApi = {
  create: (content, images = [], onProgress) => {                                        // E1
    const form = new FormData();
    form.append("content", content);
    images.forEach((img) => form.append("images", img)); // img = { uri, name, type } (M4)
    return uploadForm("POST", "/api/artist/posts", form, onProgress);
  },
  mine: (page = 0, size = 20) => request("GET", withQuery("/api/artist/posts", { page, size })),    // E2
  update: (postId, content) => request("PUT", `/api/artist/posts/${postId}`, { body: { content } }), // E3
  remove: (postId) => request("DELETE", `/api/artist/posts/${postId}`),                             // E4
};

// ===== Mọi người (E5 → E8) =====
export const postApi = {
  feed: (page = 0, size = 20) => request("GET", withQuery("/api/posts", { page, size })),           // E5
  ofArtist: (artistId, page = 0, size = 20) =>
    request("GET", withQuery(`/api/posts/artists/${artistId}`, { page, size })),                    // E6
  like: (postId) => request("POST", `/api/posts/${postId}/like`),                                   // E7
  unlike: (postId) => request("DELETE", `/api/posts/${postId}/like`),                               // E8
};

// ===== Quản trị viên (E9) =====
export const adminPostApi = {
  remove: (postId) => request("DELETE", `/api/admin/posts/${postId}`),                              // E9
};
```

| Chỗ | Giải thích |
|---|---|
| `uploadForm` cho E1 | Gửi `FormData` có báo tiến trình (0 → 100) và không có giới hạn 20 giây (`docs/song.md` M2.3). 4 ảnh trên 4G có thể mất vài giây |
| `request(..., { body })` cho E3 | `request` tự đổi `body` thành JSON và đặt `Content-Type: application/json` (`docs/user.md` M5.1) |
| Lỗi | `request`, `uploadForm` ném `ApiError` có `status`, `message`. Dịch bằng `getErrorMessage` (`docs/user.md` M6), lấy message gốc bằng `getRawMessage` |

---

### M4. Chọn tối đa 4 ảnh: `src/post/pickPostImages.js`

Cùng 2 cái bẫy như ảnh đại diện (`docs/user.md` M8): iPhone chụp ảnh HEIC (backend không nhận), ảnh điện thoại thường nặng hơn 2MB. Cách chắc ăn: thu nhỏ và đổi sang JPG ngay trên điện thoại.

```js
import * as ImagePicker from "expo-image-picker";
import { ImageManipulator, SaveFormat } from "expo-image-manipulator";

// Chọn thêm tối đa `remaining` ảnh. Trả mảng { uri, name, type } sẵn sàng gửi, hoặc [] nếu bấm hủy
export async function pickPostImages(remaining) {
  if (remaining <= 0) return [];
  const picked = await ImagePicker.launchImageLibraryAsync({
    mediaTypes: ["images"],
    allowsMultipleSelection: true,
    selectionLimit: remaining,   // không cho chọn quá số ảnh còn lại
    quality: 1,
  });
  if (picked.canceled) return [];

  const result = [];
  for (const [i, asset] of picked.assets.slice(0, remaining).entries()) {
    // Thu nhỏ còn rộng tối đa 1280 điểm ảnh, lưu JPG chất lượng 80%: thường vài trăm KB
    const context = ImageManipulator.manipulate(asset.uri);
    if (asset.width > 1280) context.resize({ width: 1280 });
    const rendered = await context.renderAsync();
    const jpg = await rendered.saveAsync({ format: SaveFormat.JPEG, compress: 0.8 });
    result.push({ uri: jpg.uri, name: `post-${Date.now()}-${i}.jpg`, type: "image/jpeg" });
  }
  return result;
}
```

| Chỗ | Giải thích |
|---|---|
| `allowsMultipleSelection`, `selectionLimit` | Chọn nhiều ảnh 1 lần, giới hạn đúng số ảnh còn được thêm. Android cũ có thể bỏ qua `selectionLimit`, nên vẫn cắt bằng `slice(0, remaining)` |
| `width > 1280` thì thu nhỏ | Ảnh bài đăng hiện to hơn ảnh đại diện, nên giữ rộng hơn (1280 thay vì 512), vẫn dưới 2MB rất nhiều |
| `type: "image/jpeg"` | Phải đúng chữ này (không phải `"image/jpg"`). Server xét loại file khai báo (E1) |
| Chọn nhiều ảnh không cho cắt | `allowsEditing` không dùng được cùng lúc với chọn nhiều ảnh, nên ảnh giữ nguyên tỷ lệ |

Expo SDK cũ (trước SDK 52) viết khác 2 chỗ: xem ghi chú cuối `docs/user.md` M8.

---

### M5. Thẻ bài đăng: `src/post/PostCard.js`

Logic giống W6.1 (nút tim cập nhật ngay, Sửa / Xóa cho chủ bài, Gỡ bài cho Admin). Phần khác là cách vẽ:

```jsx
import { useState } from "react";
import { Alert, Image, Pressable, Text, useWindowDimensions, View } from "react-native";
import { postApi, artistPostApi, adminPostApi } from "../api/postApi";
import { getErrorMessage, getRawMessage } from "../api/errors";
import { useAuth } from "../auth/AuthContext";
import { mediaUrl } from "../utils/media";
import { isEdited, timeAgo } from "../utils/post";

export default function PostCard({ post, onChanged, onRemoved, onOpenArtist }) {
  const { user } = useAuth();
  const { width } = useWindowDimensions();
  const [liking, setLiking] = useState(false);
  const isMine = user?.role === "ARTIST" && user.id === post.artistId;
  const isAdmin = user?.role === "ADMIN";

  async function toggleLike() {
    if (liking) return;
    const before = post;
    onChanged({ ...post, likedByMe: !post.likedByMe, likeCount: post.likeCount + (post.likedByMe ? -1 : 1) });
    setLiking(true);
    try {
      if (before.likedByMe) await postApi.unlike(post.id); else await postApi.like(post.id);   // E8 / E7
    } catch (e) {
      if (getRawMessage(e) === "Post does not exist") onRemoved(post.id);
      else { onChanged(before); Alert.alert("Lỗi", getErrorMessage(e)); }
    } finally {
      setLiking(false);
    }
  }

  function confirmRemove(asAdmin) {                                                            // E9 / E4
    Alert.alert(asAdmin ? "Gỡ bài" : "Xóa bài", "Không thể hoàn tác. Tiếp tục?", [
      { text: "Hủy", style: "cancel" },
      { text: asAdmin ? "Gỡ" : "Xóa", style: "destructive", onPress: async () => {
          try {
            await (asAdmin ? adminPostApi.remove(post.id) : artistPostApi.remove(post.id));
            onRemoved(post.id);
          } catch (e) {
            if (getRawMessage(e) === "Post does not exist") onRemoved(post.id);
            else Alert.alert("Lỗi", getErrorMessage(e));
          }
        } },
    ]);
  }

  // Lưới ảnh: 1 ảnh rộng hết, 2–4 ảnh chia 2 cột
  const n = post.imageUrls.length;
  const size = n === 1 ? width - 32 : (width - 40) / 2;

  return (
    <View style={{ padding: 16 }}>
      <Pressable onPress={() => onOpenArtist(post.artistId)} style={{ flexDirection: "row", alignItems: "center" }}>
        <Image source={post.artistAvatarUrl ? { uri: mediaUrl(post.artistAvatarUrl) } : require("../../assets/default-avatar.png")}
               style={{ width: 40, height: 40, borderRadius: 20 }} />
        <Text> {post.artistName} · {timeAgo(post.createdAt)}{isEdited(post) ? " · (đã chỉnh sửa)" : ""}</Text>
      </Pressable>
      <Text>{post.content}</Text>
      <View style={{ flexDirection: "row", flexWrap: "wrap", gap: 8 }}>
        {post.imageUrls.map((url) => (
          <Image key={url} source={{ uri: mediaUrl(url) }} style={{ width: size, height: size }} resizeMode="cover" />
        ))}
      </View>
      <View style={{ flexDirection: "row", gap: 16 }}>
        <Pressable onPress={toggleLike} disabled={liking}>
          <Text>{post.likedByMe ? "♥" : "♡"} {post.likeCount}</Text>
        </Pressable>
        {isMine && <Pressable onPress={() => confirmRemove(false)}><Text>Xóa</Text></Pressable>}
        {isAdmin && <Pressable onPress={() => confirmRemove(true)}><Text>Gỡ bài</Text></Pressable>}
      </View>
    </View>
  );
}
```

| Chỗ | Giải thích |
|---|---|
| `<Text>{post.content}</Text>` | `Text` của React Native tự giữ xuống dòng, không cần `pre-wrap` |
| `useWindowDimensions()` | Lấy chiều rộng màn hình để tính cỡ ảnh. `<Image>` bắt buộc có `width`, `height` |
| `require(...)` cho ảnh mặc định | Ảnh trong app truyền thẳng vào `source`, không bọc `{ uri }` |
| `onOpenArtist` | Màn cha tự điều hướng sang trang nghệ sĩ |

Sửa nội dung trên mobile: mở 1 màn hoặc `Modal` có `TextInput multiline` điền sẵn `post.content`, lưu bằng `artistPostApi.update` (E3), xong gọi `onChanged(response)`.

---

### M6. Bảng tin: `src/screens/FeedScreen.js`

```jsx
import { useEffect, useState } from "react";
import { ActivityIndicator, Button, FlatList, RefreshControl, Text } from "react-native";
import { postApi } from "../api/postApi";
import { getErrorMessage } from "../api/errors";
import { useAuth } from "../auth/AuthContext";
import { mergePosts } from "../utils/post";
import PostCard from "../post/PostCard";

export default function FeedScreen({ navigation }) {
  const { user } = useAuth();
  const [posts, setPosts] = useState([]);
  const [page, setPage] = useState(0);
  const [hasMore, setHasMore] = useState(true);
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState("");

  async function loadPage(nextPage) {
    if (loading) return;                         // onEndReached có thể gọi nhiều lần liên tiếp
    setLoading(true);
    try {
      const data = await postApi.feed(nextPage, 20);                   // E5
      setPosts((old) => (nextPage === 0 ? data.content : mergePosts(old, data.content)));
      setPage(nextPage);
      setHasMore(nextPage < data.totalPages - 1);
      setError("");
    } catch (e) {
      setError(getErrorMessage(e));
    } finally {
      setLoading(false);
    }
  }

  useEffect(() => { loadPage(0); }, []);

  const replace = (post) => setPosts((list) => list.map((p) => (p.id === post.id ? post : p)));
  const remove = (postId) => setPosts((list) => list.filter((p) => p.id !== postId));

  return (
    <FlatList
      data={posts}
      keyExtractor={(p) => String(p.id)}
      renderItem={({ item }) => (
        <PostCard post={item} onChanged={replace} onRemoved={remove}
                  onOpenArtist={(artistId) => navigation.navigate("Artist", { artistId })} />
      )}
      ListHeaderComponent={
        <>
          {user?.role === "ARTIST" && <Button title="Đăng bài" onPress={() => navigation.navigate("ComposePost")} />}
          {error !== "" && <Text style={{ color: "red" }}>{error}</Text>}
        </>
      }
      ListEmptyComponent={!loading ? <Text>Chưa có bài đăng nào.</Text> : null}
      onEndReached={() => hasMore && loadPage(page + 1)}
      onEndReachedThreshold={0.5}
      refreshControl={<RefreshControl refreshing={loading && page === 0} onRefresh={() => loadPage(0)} />}
      ListFooterComponent={loading && page > 0 ? <ActivityIndicator /> : null}
    />
  );
}
```

- Cùng khuôn danh sách tự tải ở `docs/song.md` M7. Màn "Bài đăng của tôi" (E2) và tab "Bài đăng" trên màn nghệ sĩ (E6) chỉ đổi hàm `postApi.feed` thành `artistPostApi.mine` hoặc `postApi.ofArtist`.
- `"Artist"` là tên màn nghệ sĩ của app (đặt theo tên bạn đã khai báo khi làm module Song).
- Quay về từ màn đăng bài: tải lại trang đầu để thấy bài mới (dùng `useFocusEffect`, hoặc truyền bài mới qua tham số điều hướng).

---

### M7. Màn đăng bài: `src/screens/ComposePostScreen.js`

```jsx
import { useState } from "react";
import { Button, Image, Pressable, Text, TextInput, View } from "react-native";
import { artistPostApi } from "../api/postApi";
import { getErrorMessage } from "../api/errors";
import { pickPostImages } from "../post/pickPostImages";
import { POST_LIMITS } from "../utils/post";

export default function ComposePostScreen({ navigation }) {
  const [content, setContent] = useState("");
  const [images, setImages] = useState([]);       // mảng { uri, name, type }
  const [progress, setProgress] = useState(null); // 0 → 100 khi đang gửi
  const [error, setError] = useState("");

  async function addImages() {
    const more = await pickPostImages(POST_LIMITS.maxImages - images.length);
    setImages([...images, ...more]);
  }

  async function submit() {
    if (content.trim() === "") return setError("Vui lòng nhập nội dung bài đăng");
    setError("");
    setProgress(0);
    try {
      await artistPostApi.create(content, images, setProgress);         // E1
      navigation.goBack();
    } catch (e) {
      setError(getErrorMessage(e));   // giữ nguyên nội dung và ảnh
    } finally {
      setProgress(null);
    }
  }

  const sending = progress !== null;
  return (
    <View style={{ padding: 16, gap: 12 }}>
      <TextInput multiline placeholder="Chia sẻ điều gì đó với người nghe..." value={content}
                 onChangeText={setContent} maxLength={POST_LIMITS.contentMax} style={{ minHeight: 120 }} />
      <Text>{content.length}/{POST_LIMITS.contentMax}</Text>

      <View style={{ flexDirection: "row", gap: 8 }}>
        {images.map((img, i) => (
          <Pressable key={img.uri} onLongPress={() => setImages(images.filter((_, k) => k !== i))}>
            <Image source={{ uri: img.uri }} style={{ width: 72, height: 72 }} />
          </Pressable>
        ))}
      </View>
      <Button title={`Thêm ảnh (${images.length}/${POST_LIMITS.maxImages})`} onPress={addImages}
              disabled={sending || images.length >= POST_LIMITS.maxImages} />
      <Text>Nhấn giữ 1 ảnh để bỏ. Ảnh không sửa được sau khi đăng.</Text>

      {error !== "" && <Text style={{ color: "red" }}>{error}</Text>}
      <Button title={sending ? `Đang đăng... ${progress}%` : "Đăng"} onPress={submit}
              disabled={sending || content.trim() === ""} />
    </View>
  );
}
```

- `uploadForm` báo tiến trình qua `setProgress`: hiện phần trăm trên nút, khóa nút trong lúc gửi.
- Xem trước ảnh bằng `uri` của file JPG đã đổi trên máy, chưa gửi lên server.
- Đăng xong quay về màn trước; màn đó tải lại để thấy bài mới (M6).

---

### M8. Lỗi hay gặp khi làm mobile

| Triệu chứng | Nguyên nhân | Cách sửa |
|---|---|---|
| Đăng bài báo `Only JPG, PNG or WEBP images are allowed` | Ảnh HEIC của iPhone, hoặc khai `type: "image/jpg"` | `pickPostImages` (M4), `type: "image/jpeg"` |
| Đăng bài báo `Image must not exceed 2MB` | Gửi ảnh gốc của máy ảnh | Thu nhỏ trước (M4) |
| Ảnh không lên dù đã chọn | Key không phải `images`, hoặc `append` cả mảng 1 lần | `forEach` từng ảnh với key `images` (M3) |
| Chọn được hơn 4 ảnh | Android cũ bỏ qua `selectionLimit` | Cắt bằng `slice(0, remaining)` (M4) |
| Ảnh không hiện | Quên ghép `BASE_URL`; bản build thật chưa cho phép `http`; `<Image>` thiếu `width`, `height` | `mediaUrl(...)`; `docs/user.md` M3; thêm kích thước |
| Bảng tin tải trùng trang | `onEndReached` gọi nhiều lần | Chặn bằng biến `loading` (M6) |
| Bài bị lặp khi cuộn | Có bài mới chen lên đầu | `mergePosts` (W4) |
| Số tim nhảy lung tung khi bấm nhanh | Không khóa nút khi đang gửi | `disabled={liking}` (M5) |
| "5 phút trước" sai trên máy đặt múi giờ khác | Dùng `new Date(createdAt)` | `timeAgo` (W4) |

---

### M9. Checklist trước khi bàn giao app

- [ ] Bảng tin tự tải khi cuộn, kéo xuống để làm mới, không lặp bài.
- [ ] Thẻ bài: ảnh đại diện, nghệ danh bấm được, thời gian, "(đã chỉnh sửa)", nội dung giữ xuống dòng, lưới ảnh đúng kích thước.
- [ ] Nút tim đổi ngay khi bấm, lỗi thì trả lại.
- [ ] Chỉ nghệ sĩ thấy nút Đăng bài; chọn được nhiều ảnh, tối đa 4; ảnh iPhone (HEIC) đăng được; có tiến trình khi gửi.
- [ ] Chỉ chủ bài thấy Sửa, Xóa; chỉ Admin thấy Gỡ bài; xóa và gỡ có hỏi xác nhận.
- [ ] `Post does not exist`: bài tự biến mất khỏi danh sách.
- [ ] Mọi message lỗi hiện bằng tiếng Việt (bảng W5.3).

---

## PHẦN C — ĐỌC CODE TỪNG FILE CỦA MODULE POST

### C0. Cách đọc phần này

- Code trích là code thật trên nhánh `main`, đã bỏ comment và dòng `import`. File thật có comment tiếng Việt rất chi tiết, nên mở song song trong IntelliJ.
- Getter / setter viết tay theo 1 khuôn như module User (`docs/user.md` A5.2), chỉ nhắc khi có điểm đặc biệt.
- Module có 12 file, đọc từ dưới lên:

| Mục | Nội dung |
|---|---|
| C1 | `Post` (bảng `posts`, `post_images`) |
| C2 | `PostLike` (bảng `post_likes`) |
| C3 | `PostRepository` |
| C4 | `PostLikeRepository` |
| C5 | DTO request (`CreatePostRequest`, `UpdatePostRequest`) |
| C6 | DTO response (`PostResponse`) |
| C7 | `PostMapper` |
| C8 | `PostService`: khai báo và hàm phụ trợ |
| C9 | `PostService`: đăng bài |
| C10 | `PostService`: bài của tôi, sửa, xóa |
| C11 | `PostService`: bảng tin, bài của 1 nghệ sĩ |
| C12 | `PostService`: thích, bỏ thích |
| C13 | `PostService`: Admin gỡ bài |
| C14 | 3 Controller |
| C15 | Theo dấu: đăng bài → thích → thích lần 2 → bỏ thích → Admin gỡ |
| C16 | Ví dụ luyện tập: tự thêm 1 API mới |
| C17 | Bài tập tự kiểm tra (có đáp án) |

---

### C1. `entity/Post.java` — bảng `posts` và `post_images`

```java
@Entity
@Table(
        name = "posts",
        indexes = {
                @Index(name = "idx_posts_created_at", columnList = "created_at")
        }
)
public class Post {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "artist_id", nullable = false)
    private User artist;
    @Column(name = "content", nullable = false, columnDefinition = "TEXT")
    private String content;
    @ElementCollection
    @CollectionTable(name = "post_images", joinColumns = @JoinColumn(name = "post_id"))
    @OrderColumn(name = "position")
    @Column(name = "image_url", nullable = false)
    private List<String> imageUrls = new ArrayList<>();
    @Column(name = "like_count", nullable = false)
    private int likeCount = 0;
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;
    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;
    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = createdAt;
    }
    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }
    protected Post() {}
    public Post(User artist, String content, List<String> imageUrls) {
        this.artist = artist;
        this.content = content;
        this.imageUrls = new ArrayList<>(imageUrls);
    }
```

| Chỗ | Giải thích |
|---|---|
| `indexes = { @Index(... "created_at") }` | Tạo index trên `created_at` cho bảng tin (mục 6.1) |
| `@ManyToOne(fetch = FetchType.LAZY) ... User artist` | Nhiều bài thuộc 1 nghệ sĩ. Cột `artist_id`. Chỉ tải nghệ sĩ khi code gọi `getArtist()` |
| `columnDefinition = "TEXT"` | Cột kiểu `TEXT` (mặc định của `String` là `VARCHAR(255)`, không đủ cho 2000 ký tự) |
| `@ElementCollection ...` | Danh sách ảnh lưu ở bảng phụ `post_images`, có cột thứ tự `position` (A1) |
| `private int likeCount = 0` | Kiểu `int` (không phải `Integer`), mặc định 0, không bao giờ `null` |
| `updatedAt = createdAt` | Lúc đăng, 2 thời điểm bằng đúng nhau. Frontend dựa vào đó để biết bài chưa sửa (E0.6) |
| `@PreUpdate` | Chỉ chạy khi Hibernate thấy dữ liệu thật sự đổi. Sửa nội dung giống hệt cũ thì không chạy |
| `protected Post() {}` | Hibernate cần 1 constructor không tham số. `protected`: code khác không tự tạo bài rỗng được |
| `new ArrayList<>(imageUrls)` | Chép ra danh sách mới, để danh sách gốc bên ngoài có đổi cũng không ảnh hưởng bài |

Không có `setLikeCount`, `setImageUrls`: lượt thích chỉ đổi bằng câu `UPDATE` (C3), ảnh không sửa được. Chỉ có `setContent`.

---

### C2. `entity/PostLike.java` — bảng `post_likes`

```java
@Entity
@Table(
        name = "post_likes",
        uniqueConstraints = {
                @UniqueConstraint(name = "uk_post_likes_post_user", columnNames = {"post_id", "user_id"})
        }
)
public class PostLike {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "post_id", nullable = false)
    private Post post;
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;
    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
    }
    protected PostLike() {}
    public PostLike(Post post, User user) {
        this.post = post;
        this.user = user;
    }
```

- Cùng khuôn với `PlaylistSong` (`docs/playlist.md` C2): bảng nối có `id` riêng và thêm cột thời gian.
- `@UniqueConstraint(... {"post_id", "user_id"})`: cặp (bài, người) không trùng (`docs/playlist.md` A2). Đây là lớp chặn cuối cùng khi bấm đúp (A3).
- Không có setter nào: 1 lượt thích tạo ra rồi chỉ có thể bị xóa, không sửa.

---

### C3. `repository/PostRepository.java`

```java
public interface PostRepository extends JpaRepository<Post, Long> {
    String VISIBLE_CONDITION =
            "p.artist.accountStatus = com.winhmm.myspotify.enums.AccountStatus.ACTIVE "
                    + "AND p.artist.role = com.winhmm.myspotify.enums.Role.ARTIST";
    @Query("SELECT p FROM Post p WHERE " + VISIBLE_CONDITION)
    Page<Post> findVisible(Pageable pageable);
    @Query("SELECT p FROM Post p WHERE p.artist.id = :artistId AND " + VISIBLE_CONDITION)
    Page<Post> findVisibleByArtist(@Param("artistId") Long artistId, Pageable pageable);
    @Query("SELECT p FROM Post p WHERE p.id = :postId AND " + VISIBLE_CONDITION)
    Optional<Post> findVisibleById(@Param("postId") Long postId);
    Page<Post> findByArtistId(Long artistId, Pageable pageable);
    Optional<Post> findByIdAndArtistId(Long id, Long artistId);
    @Modifying
    @Transactional
    @Query("UPDATE Post p SET p.likeCount = p.likeCount + 1 WHERE p.id = :postId")
    int incrementLikeCount(@Param("postId") Long postId);
    @Modifying
    @Transactional
    @Query("UPDATE Post p SET p.likeCount = p.likeCount - 1 WHERE p.id = :postId AND p.likeCount > 0")
    int decrementLikeCount(@Param("postId") Long postId);
}
```

| Hàm | Dùng ở | Ghi chú |
|---|---|---|
| `VISIBLE_CONDITION` | 3 hàm `findVisible...` | A4 |
| `findVisible(pageable)` | Bảng tin (E5) | `Pageable` mang theo trang, cỡ trang, sắp xếp (A6). Spring tự chạy thêm câu `COUNT` |
| `findVisibleByArtist(...)` | Bài của 1 nghệ sĩ (E6) | Nghệ sĩ không tồn tại / bị khóa thì trang rỗng |
| `findVisibleById(...)` | Thích, bỏ thích (E7, E8) | Bài của nghệ sĩ bị khóa coi như không tồn tại |
| `findByArtistId(...)` | Bài của tôi (E2) | Hàm sinh từ tên (`docs/user.md` A9.5), không cần điều kiện hiển thị vì người gọi chính là nghệ sĩ đang hoạt động |
| `findByIdAndArtistId(...)` | Sửa, xóa (E3, E4) | Tìm theo cả id bài và id chủ: bài của người khác thì "không tìm thấy" |
| `incrementLikeCount`, `decrementLikeCount` | Thích, bỏ thích | `UPDATE` thẳng trong database (A2). Trả số dòng bị đổi |

`@Transactional` trên 2 hàm `UPDATE`: câu `UPDATE` bắt buộc chạy trong transaction. Hàm `likePost` gọi tới chúng lại không có `@Transactional` (A3), nên transaction phải được mở ngay ở repository.

---

### C4. `repository/PostLikeRepository.java`

```java
public interface PostLikeRepository extends JpaRepository<PostLike, Long> {
    boolean existsByPostIdAndUserId(Long postId, Long userId);
    @Modifying
    @Transactional
    @Query("DELETE FROM PostLike pl WHERE pl.post.id = :postId AND pl.user.id = :userId")
    int deleteByPostIdAndUser(@Param("postId") Long postId, @Param("userId") Long userId);
    @Query("SELECT pl.post.id FROM PostLike pl WHERE pl.user.id = :userId AND pl.post.id IN :postIds")
    List<Long> findLikedPostIds(@Param("userId") Long userId, @Param("postIds") Collection<Long> postIds);
    @Modifying
    @Query("DELETE FROM PostLike pl WHERE pl.post.id = :postId")
    int deleteAllByPostId(@Param("postId") Long postId);
}
```

| Hàm | Dùng ở | Ghi chú |
|---|---|---|
| `existsByPostIdAndUserId` | Thích (E7), sửa (E3) | "Đã thích chưa?". Sinh từ tên |
| `deleteByPostIdAndUser` | Bỏ thích (E8) | Trả số dòng đã xóa: 1 là vừa bỏ thích, 0 là chưa từng thích. Tên hàm cố ý không theo quy tắc đặt tên (thiếu `Id` ở cuối), vì có `@Query` nên Spring không đọc tên |
| `findLikedPostIds` | Mọi danh sách (E2, E5, E6) | 1 câu cho cả trang (A5) |
| `deleteAllByPostId` | Xóa, gỡ bài (E4, E9) | 1 câu xóa mọi lượt thích của bài (`docs/playlist.md` A5). Không có `@Transactional` vì hàm gọi tới (`deletePost`, `removePostByAdmin`) đã có |

---

### C5. DTO request

```java
public class CreatePostRequest {
    @NotBlank(message = "Content is required")
    @Size(max = 2000, message = "Content must not exceed 2000 characters")
    private String content;
    @Size(max = 4, message = "Maximum 4 images")
    private List<MultipartFile> images = new ArrayList<>();
```

```java
public class UpdatePostRequest {
    @NotBlank(message = "Content is required")
    @Size(max = 2000, message = "Content must not exceed 2000 characters")
    private String content;
```

| Điểm | Giải thích |
|---|---|
| Form-data (`CreatePostRequest`) | Có file ảnh, nhận bằng `@ModelAttribute` (`docs/song.md` A11). Spring gọi `setContent`, `setImages` theo tên key |
| JSON (`UpdatePostRequest`) | Không có file, nhận bằng `@RequestBody` |
| `@NotBlank` | Không `null`, không rỗng, không toàn khoảng trắng (cả dấu cách lẫn xuống dòng) |
| `@Size(max = 2000)` trên chuỗi | Đếm ký tự trước khi Service cắt 2 đầu |
| `@Size(max = 4)` trên danh sách | Đếm số phần tử, kể cả phần rỗng (A8) |
| Không có trường ảnh ở `UpdatePostRequest` | Ảnh không sửa được |

---

### C6. DTO response: `PostResponse`

10 trường, Builder viết tay giống `SongResponse` (`docs/song.md` C8.1):

```java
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
```

Getter của `likedByMe` viết là:

```java
public boolean isLikedByMe() { return likedByMe; }
```

Jackson (thư viện đổi object sang JSON) đọc `isLikedByMe()` của kiểu `boolean` thành trường `likedByMe` (bỏ chữ `is`). Tên JSON vì vậy là `likedByMe`, đúng như mong muốn. So với `PlaylistDetailResponse`, nơi muốn giữ chữ `is` trong JSON (`isOwner`) nên getter phải viết `getIsOwner()` (`docs/playlist.md` A7).

Vì sao không trả thẳng entity `Post`? Entity có `artist` là cả 1 `User` (kèm email, mật khẩu đã băm...), có quan hệ tải lười dễ gây lỗi khi đổi sang JSON, và không có `likedByMe`. DTO chỉ chứa đúng những gì frontend cần.

---

### C7. `mapper/PostMapper.java`

```java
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
```

```java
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
```

| Chỗ | Giải thích |
|---|---|
| `likedByMe` truyền từ ngoài vào | Entity không biết "ai đang xem". Service tính rồi đưa vào |
| `new ArrayList<>(post.getImageUrls())` | Chép sang danh sách Java thường, tách khỏi danh sách do Hibernate quản lý |
| `artist.getArtistName()`, `getAvatarUrl()` | Lấy lúc trả về, không cất trong bảng `posts`: nghệ sĩ đổi nghệ danh, ảnh thì mọi bài tự đổi theo |
| `likedPostIds.contains(...)` | Tập id bài đã thích của trang (A5) |
| `new PageResponse<>(...)` | Khuôn 1 trang dùng chung với module Song |

`private PostMapper() {}`: class chỉ có hàm `static`, không cho tạo object.

---

### C8. `PostService` — khai báo và hàm phụ trợ

```java
private static final int MAX_IMAGES = 4;
private static final int MAX_PAGE_SIZE = 50;
private static final String IMAGE_FOLDER = "posts";
```

| Hằng số | Nghĩa |
|---|---|
| `MAX_IMAGES` | Tối đa 4 ảnh thật mỗi bài |
| `MAX_PAGE_SIZE` | Mỗi trang tối đa 50 bài |
| `IMAGE_FOLDER` | Ảnh lưu vào thư mục con `posts` (`/uploads/posts/...`) |

4 phụ thuộc nhận qua constructor: `PostRepository`, `PostLikeRepository`, `UserRepository`, `FileStorageService`.

**`getArtist`**: người gọi phải là nghệ sĩ đang hoạt động.

```java
private User getArtist(Long artistId) {
    User artist = userRepository.findById(artistId)
            .orElseThrow(() -> new IllegalArgumentException("User does not exist"));
    if(artist.getRole() != Role.ARTIST || artist.getAccountStatus() != AccountStatus.ACTIVE) {
        throw new IllegalArgumentException("Only active artists can manage posts");
    }
    return artist;
}
```

Lớp chặn thứ 2 sau `@PreAuthorize("hasRole('ARTIST')")`. Thường không bao giờ tới được (role đã được kiểm tra lại mỗi request), trừ khi tài khoản bị đổi đúng trong lúc request đang chạy. Service tự giữ luật của mình, kể cả khi sau này được gọi từ chỗ khác ngoài Controller.

**`getMyPost`**: bài phải là của người gọi.

```java
private Post getMyPost(Long artistId, Long postId) {
    return postRepository.findByIdAndArtistId(postId, artistId)
            .orElseThrow(() -> new IllegalArgumentException("Post does not exist"));
}
```

Không có / không phải của mình đều báo cùng 1 câu: người khác không dò được bài nào tồn tại.

**`pageable`**: A6.

**`likedPostIds`**: A5.

```java
private Set<Long> likedPostIds(Long userId, Page<Post> posts) {
    List<Long> postIds = new ArrayList<>();
    for(Post post : posts.getContent()) {
        postIds.add(post.getId());
    }
    if(postIds.isEmpty()) {
        return new HashSet<>();
    }
    return new HashSet<>(postLikeRepository.findLikedPostIds(userId, postIds));
}
```

**`removePost`**: dùng chung cho nghệ sĩ xóa và Admin gỡ.

```java
private void removePost(Post post) {
    List<String> imageUrls = new ArrayList<>(post.getImageUrls());
    postLikeRepository.deleteAllByPostId(post.getId());
    postRepository.delete(post);
    postRepository.flush();
    for(String url : imageUrls) {
        fileStorageService.delete(url);
    }
}
```

| Bước | Vì sao |
|---|---|
| Chép danh sách ảnh ra trước | Sau khi xóa bài, danh sách gắn với entity không còn dùng được |
| Xóa `post_likes` trước | Khóa ngoại `post_likes.post_id` trỏ tới bài. Xóa bài trước thì MySQL từ chối |
| `delete(post)` | Hibernate tự xóa các dòng `post_images` (A1) rồi xóa dòng `posts` |
| `flush()` | Gửi ngay các câu xóa xuống MySQL. Lỗi thì lỗi ở đây, ảnh trên ổ đĩa chưa bị xóa oan (`docs/playlist.md` A5) |
| Xóa file sau cùng | File không hoàn tác được, nên để tới khi database chắc chắn đã xóa xong |

---

### C9. `createPost` — đăng bài

```java
public PostResponse createPost(Long artistId, String content, List<MultipartFile> images) {
    User artist = getArtist(artistId);
    List<MultipartFile> realImages = new ArrayList<>();
    if(images != null) {
        for(MultipartFile image : images) {
            if(image != null && !image.isEmpty()) {
                realImages.add(image);
            }
        }
    }
    if(realImages.size() > MAX_IMAGES) {
        throw new IllegalArgumentException("Maximum " + MAX_IMAGES + " images");
    }
    List<String> savedUrls = new ArrayList<>();
    try {
        for(MultipartFile image : realImages) {
            savedUrls.add(fileStorageService.saveImage(image, IMAGE_FOLDER));
        }
        Post post = postRepository.save(new Post(artist, content.trim(), savedUrls));
        return PostMapper.toPostResponse(post, false);
    } catch(RuntimeException e) {
        for(String url : savedUrls) {
            fileStorageService.delete(url);
        }
        throw e;
    }
}
```

| Bước | Giải thích |
|---|---|
| `getArtist(artistId)` | Nghệ sĩ đang hoạt động (C8) |
| Lọc `realImages` | Bỏ phần `null`, phần rỗng (0 byte) |
| `> MAX_IMAGES` | Đếm lại sau khi lọc. `"Maximum " + 4 + " images"` ghép ra đúng câu `Maximum 4 images` như DTO |
| `saveImage(image, IMAGE_FOLDER)` | Kiểm tra (2MB, loại, ảnh thật) rồi lưu, trả đường dẫn `/uploads/posts/...` |
| `content.trim()` | Cắt khoảng trắng 2 đầu |
| `save(new Post(...))` | 1 lần `save` lưu cả `posts` lẫn `post_images` trong 1 transaction của chính hàm `save`, nên hàm này không cần `@Transactional` |
| `toPostResponse(post, false)` | Bài mới chưa ai thích |
| `catch` | Xóa đúng những ảnh đã lưu, rồi ném lại lỗi gốc (A8) |

Kiểm tra mẫu (`@Valid`) và role (`@PreAuthorize`) đã chạy ở Controller trước khi vào hàm này.

---

### C10. Bài của tôi, sửa, xóa

```java
public PageResponse<PostResponse> getMyPosts(Long artistId, int page, int size) {
    getArtist(artistId);
    Page<Post> posts = postRepository.findByArtistId(artistId, pageable(page, size));
    return PostMapper.toPageResponse(posts, likedPostIds(artistId, posts));
}
```

```java
public PostResponse updatePost(Long artistId, Long postId, String content) {
    getArtist(artistId);
    Post post = getMyPost(artistId, postId);
    post.setContent(content.trim());
    Post saved = postRepository.save(post);
    boolean likedByMe = postLikeRepository.existsByPostIdAndUserId(postId, artistId);
    return PostMapper.toPostResponse(saved, likedByMe);
}
```

```java
@Transactional
public void deletePost(Long artistId, Long postId) {
    getArtist(artistId);
    Post post = getMyPost(artistId, postId);
    removePost(post);
}
```

| Hàm | Điểm cần để ý |
|---|---|
| `getMyPosts` | `likedPostIds(artistId, ...)`: nghệ sĩ cũng có thể đã thích bài của chính mình |
| `updatePost` | Chỉ đổi nội dung. `save` xong `@PreUpdate` (C1) tự đổi `updatedAt`, nếu nội dung thật sự khác. Phải hỏi lại `likedByMe` vì response cần đủ 10 trường |
| `deletePost` | `@Transactional`: xóa lượt thích và xóa bài cùng thành công hoặc cùng hoàn tác (C8 `removePost`) |

---

### C11. Bảng tin, bài của 1 nghệ sĩ

```java
public PageResponse<PostResponse> getFeed(Long userId, int page, int size) {
    Page<Post> posts = postRepository.findVisible(pageable(page, size));
    return PostMapper.toPageResponse(posts, likedPostIds(userId, posts));
}
public PageResponse<PostResponse> getArtistPosts(Long userId, Long artistId, int page, int size) {
    Page<Post> posts = postRepository.findVisibleByArtist(artistId, pageable(page, size));
    return PostMapper.toPageResponse(posts, likedPostIds(userId, posts));
}
```

- `userId` là người **đang xem** (để tính `likedByMe`), `artistId` là nghệ sĩ có bài cần lấy.
- Không kiểm tra `artistId` có tồn tại: không có thì trang rỗng, không báo lỗi.
- Số câu SQL cho 1 trang 20 bài: 1 câu lấy bài, 1 câu `COUNT`, 1 câu `likedByMe`, cộng các câu tải lười khi Mapper chạm tới nghệ sĩ (mỗi nghệ sĩ khác nhau 1 câu) và ảnh (mỗi bài 1 câu). Chấp nhận được với 20 bài; hướng cải thiện ở mục 14.

---

### C12. Thích, bỏ thích

`likePost` đã đọc từng dòng ở N4 (File 2). Ý chính: kiểm tra trước, bắt lỗi trùng, cộng bằng `UPDATE`, cố ý không có `@Transactional` (A3).

```java
public void unlikePost(Long userId, Long postId) {
    postRepository.findVisibleById(postId)
            .orElseThrow(() -> new IllegalArgumentException("Post does not exist"));
    int deleted = postLikeRepository.deleteByPostIdAndUser(postId, userId);
    if(deleted > 0) {
        postRepository.decrementLikeCount(postId);
    }
}
```

| Bước | Giải thích |
|---|---|
| `findVisibleById` | Bài phải đang hiển thị |
| `deleteByPostIdAndUser` | Xóa thẳng, không hỏi trước "đã thích chưa": số dòng bị xóa đã trả lời câu đó |
| `if(deleted > 0)` | Chỉ trừ khi đúng là vừa xóa được 1 dòng. 2 request bỏ thích cùng lúc: MySQL chỉ cho 1 request xóa được, request kia xóa 0 dòng, nên chỉ trừ đúng 1 lần |

Cả 2 hàm trả `void`: Controller tự trả câu thông báo.

---

### C13. Admin gỡ bài

```java
@Transactional
public void removePostByAdmin(Long postId) {
    Post post = postRepository.findById(postId)
            .orElseThrow(() -> new IllegalArgumentException("Post does not exist"));
    removePost(post);
}
```

- Dùng `findById` (có sẵn), không dùng `findVisibleById`: Admin gỡ được cả bài đang ẩn của nghệ sĩ bị khóa.
- Không nhận id của Admin: không ghi lại ai gỡ (mục 14).

---

### C14. 3 Controller

**`ArtistPostController`** (`/api/artist/posts`, chỉ `ARTIST`):

```java
@PreAuthorize("hasRole('ARTIST')")
@RestController
@RequestMapping("/api/artist/posts")
public class ArtistPostController {
```

```java
@PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
public ResponseEntity<PostResponse> createPost(Authentication authentication,
                                               @Valid @ModelAttribute CreatePostRequest request) {
    PostResponse post = postService.createPost(
            me(authentication),
            request.getContent(),
            request.getImages());
    return ResponseEntity.ok(post);
}
```

```java
@PutMapping("/{postId}")
public ResponseEntity<PostResponse> updatePost(Authentication authentication,
                                               @PathVariable Long postId,
                                               @Valid @RequestBody UpdatePostRequest request) {
    PostResponse post = postService.updatePost(me(authentication), postId, request.getContent());
    return ResponseEntity.ok(post);
}
```

```java
@DeleteMapping("/{postId}")
public ResponseEntity<Map<String, String>> deletePost(Authentication authentication,
                                                      @PathVariable Long postId) {
    postService.deletePost(me(authentication), postId);
    return ResponseEntity.ok(Map.of("message", "Post has been deleted"));
}
```

**`PostController`** (`/api/posts`, mọi tài khoản đã đăng nhập):

```java
@GetMapping
public ResponseEntity<PageResponse<PostResponse>> getFeed(Authentication authentication,
                                                          @RequestParam(defaultValue = "0") int page,
                                                          @RequestParam(defaultValue = "20") int size) {
    return ResponseEntity.ok(postService.getFeed(me(authentication), page, size));
}
```

**`AdminPostController`** (`/api/admin/posts`, chỉ `ADMIN`):

```java
@DeleteMapping("/{postId}")
public ResponseEntity<Map<String, String>> removePost(@PathVariable Long postId) {
    postService.removePostByAdmin(postId);
    return ResponseEntity.ok(Map.of("message", "Post has been removed"));
}
```

| Điểm | Giải thích |
|---|---|
| `@PreAuthorize` ở đầu class | Áp cho mọi hàm của class (A7) |
| `consumes = MediaType.MULTIPART_FORM_DATA_VALUE` | API đăng bài chỉ nhận form-data. Gửi JSON thì 415 |
| `@Valid @ModelAttribute` / `@Valid @RequestBody` | Đọc form-data / JSON vào DTO rồi kiểm tra annotation. Sai thì 400, hàm không chạy |
| `@RequestParam(defaultValue = "0") int page` | Không gửi `page` thì là 0. Gửi chữ thì 400 `Invalid parameter: page` |
| `me(authentication)` | Email trong token → `UserService.getByEmail` → id. Không bao giờ nhận id người gọi từ frontend |
| `AdminPostController` không có `me` | Không cần biết Admin nào gỡ |
| Hàm `void` của Service | Controller tự trả `Map.of("message", ...)` |

Phần còn lại (`getMyPosts`, `getArtistPosts`, `likePost`, `unlikePost`) cùng khuôn. `likePost` đã đọc ở N4 (File 1).

---

### C15. Theo dấu: đăng bài → thích → thích lần 2 → bỏ thích → Admin gỡ

Mây Chiều (id 3, `ARTIST`) đăng bài có 2 ảnh. Lan (id 21) thích. Quản trị viên gỡ bài.

#### Bước 1 — Mây Chiều đăng bài

```http
POST /api/artist/posts
Authorization: Bearer <token của Mây Chiều>
Content-Type: multipart/form-data

content = Tối nay 20:00 mình ra bài mới!
images  = anh1.jpg
images  = anh2.png
```

```text
@Valid: content có chữ, dưới 2000 ký tự; images có 2 phần (<= 4)
@PreAuthorize("hasRole('ARTIST')"): đúng ARTIST
me(): SELECT * FROM users WHERE email = '...'                           → 3
PostService.createPost (C9)
  getArtist: SELECT * FROM users WHERE id = 3                          → ARTIST, ACTIVE
  realImages = 2 ảnh
  saveImage(anh1.jpg) → /uploads/posts/0a1b....jpg   (file ghi xuống ổ đĩa)
  saveImage(anh2.png) → /uploads/posts/5e6f....png
  save:  INSERT INTO posts (artist_id, content, like_count, created_at, updated_at)
                VALUES (3, 'Tối nay 20:00 mình ra bài mới!', 0, <bây giờ>, <bây giờ>)   → id 5
         INSERT INTO post_images (post_id, position, image_url) VALUES (5, 0, '/uploads/posts/0a1b....jpg')
         INSERT INTO post_images (post_id, position, image_url) VALUES (5, 1, '/uploads/posts/5e6f....png')
200 { id: 5, likeCount: 0, likedByMe: false, imageUrls: [2 ảnh], updatedAt = createdAt }
```

Nếu `anh2.png` là file PDF đổi đuôi: `saveImage` thứ 2 báo `Invalid or corrupted image file`, khối `catch` xóa file `0a1b....jpg` vừa lưu, không có dòng nào trong `posts`.

#### Bước 2 — Lan mở bảng tin

```text
GET /api/posts?page=0&size=20
PostService.getFeed (C11)
  SELECT p.* FROM posts p JOIN users a ON a.id = p.artist_id
    WHERE a.account_status = 'ACTIVE' AND a.role = 'ARTIST'
    ORDER BY p.created_at DESC, p.id DESC LIMIT 20                     → [5, 4, 2...]
  SELECT COUNT(*) ... (cùng điều kiện)                                  → tổng số bài
  SELECT post_id FROM post_likes WHERE user_id = 21 AND post_id IN (5, 4, 2...)   → []
  Mapper: tải nghệ sĩ, tải ảnh từng bài
200 { content: [ { id: 5, likedByMe: false, likeCount: 0, ... }, ... ], page: 0, ... }
```

#### Bước 3 — Lan thích bài 5

```text
POST /api/posts/5/like
PostService.likePost (C12, N4)
  SELECT * FROM users WHERE id = 21
  findVisibleById(5): SELECT p.* ... WHERE p.id = 5 AND <đang hiển thị>   → có
  SELECT 1 FROM post_likes WHERE post_id = 5 AND user_id = 21           → chưa có
  INSERT INTO post_likes (post_id, user_id, created_at) VALUES (5, 21, <bây giờ>)
  UPDATE posts SET like_count = like_count + 1 WHERE id = 5             → like_count = 1
200 { "message": "Post liked" }
```

#### Bước 4 — Lan bấm thích lần nữa

```text
POST /api/posts/5/like
  SELECT 1 FROM post_likes WHERE post_id = 5 AND user_id = 21           → đã có → return
200 { "message": "Post liked" }          (like_count vẫn 1)
```

Nếu 2 request bước 3 tới cùng lúc: cả 2 thấy "chưa có", request sau bị `uk_post_likes_post_user` chặn khi `INSERT`, `catch(DataIntegrityViolationException)` cho dừng. `like_count` vẫn đúng 1.

#### Bước 5 — Lan bỏ thích

```text
DELETE /api/posts/5/like
PostService.unlikePost (C12)
  findVisibleById(5)                                                    → có
  DELETE FROM post_likes WHERE post_id = 5 AND user_id = 21             → xóa 1 dòng
  UPDATE posts SET like_count = like_count - 1 WHERE id = 5 AND like_count > 0   → 0
200 { "message": "Post unliked" }
```

#### Bước 6 — Lan (người nghe) thử sửa bài 5

```text
PUT /api/artist/posts/5   {"content": "Bài của tôi"}
@Valid: content hợp lệ
@PreAuthorize("hasRole('ARTIST')"): Lan là USER → AccessDeniedException
GlobalExceptionHandler → 403 {"message": "You do not have permission to access this resource"}
(chưa có gì bị thay đổi)
```

#### Bước 7 — Quản trị viên gỡ bài 5

```text
DELETE /api/admin/posts/5
@PreAuthorize("hasRole('ADMIN')"): đúng ADMIN
PostService.removePostByAdmin (C13)                                     → BEGIN
  SELECT * FROM posts WHERE id = 5                                      → có
  removePost (C8):
    DELETE FROM post_likes WHERE post_id = 5                           → 0 dòng
    DELETE FROM post_images WHERE post_id = 5                          → 2 dòng (Hibernate tự làm)
    DELETE FROM posts WHERE id = 5                                     (gửi ngay nhờ flush)
    Xóa file /uploads/posts/0a1b....jpg, /uploads/posts/5e6f....png
                                                                        → COMMIT
200 { "message": "Post has been removed" }
```

Lan mở lại bảng tin: bài 5 không còn. Lan bấm tim ở thẻ cũ còn trên màn hình: `Post does not exist`, app bỏ thẻ đó đi (W6.1).

---

### C16. Ví dụ luyện tập: tự thêm 1 API mới

> **Lưu ý:** Đây là bài tập. Code dưới đây chưa có trong dự án, viết ra để tập.

Yêu cầu: thêm API xem 1 bài đăng theo id, dùng khi mở bài từ đường link chia sẻ.

| Mục | Giá trị |
|---|---|
| API | `GET /api/posts/{postId}` |
| Ai gọi | Mọi tài khoản đã đăng nhập |
| Trả về | 1 `PostResponse` |
| Lỗi | Không có hoặc không đang hiển thị: 400 `Post does not exist` |

**Bước 1 — Service.** Thêm vào `PostService`:

```java
// ví dụ minh họa: chưa có trong dự án
public PostResponse getPost(Long userId, Long postId) {
    Post post = postRepository.findVisibleById(postId)
            .orElseThrow(() -> new IllegalArgumentException("Post does not exist"));
    boolean likedByMe = postLikeRepository.existsByPostIdAndUserId(postId, userId);
    return PostMapper.toPostResponse(post, likedByMe);
}
```

Dùng lại hoàn toàn các hàm có sẵn: `findVisibleById` (C3), `existsByPostIdAndUserId` (C4), `toPostResponse` (C7). Không cần sửa repository.

**Bước 2 — Controller.** Thêm vào `PostController`:

```java
// ví dụ minh họa: chưa có trong dự án
@GetMapping("/{postId}")
public ResponseEntity<PostResponse> getPost(Authentication authentication,
                                            @PathVariable Long postId) {
    return ResponseEntity.ok(postService.getPost(me(authentication), postId));
}
```

`GET /api/posts/{postId}` không đụng `GET /api/posts/artists/{artistId}`: `/artists/3` có 2 đoạn, `{postId}` chỉ khớp 1 đoạn.

**Bước 3 — Thử.** `GET /api/posts/5`: ra bài 5. `GET /api/posts/999`: 400 `Post does not exist`. `GET /api/posts/abc`: 400 `Invalid parameter: postId`.

**Bước 4 — Git:** nhánh riêng → commit → Pull Request (`docs/user.md` C26).

**Câu hỏi thêm:** vì sao dùng `findVisibleById` mà không dùng `findById`? (Đáp: để bài của nghệ sĩ bị khóa không mở được bằng đường link, giống luật của bảng tin, mục 7.3.)

---

### C17. Bài tập tự kiểm tra (có đáp án)

1. Bảng `post_images` không có class Java riêng. Vậy ai `INSERT` vào bảng này?
2. Bỏ `@OrderColumn(name = "position")` thì có chuyện gì?
3. Vì sao `likePost` không có `@Transactional`, còn `deletePost` thì có?
4. Lan bấm thích bài 5 (chưa thích) 3 lần rất nhanh. `like_count` tăng bao nhiêu? Vì sao?
5. Nghệ sĩ A gọi `PUT /api/artist/posts/{id bài của B}`. Nhận lỗi gì? Vì sao không phải 403?
6. Người nghe gọi `POST /api/artist/posts` với `content` rỗng. Nhận 400 hay 403?
7. Postman gửi 5 phần `images`, trong đó 1 phần không chọn file. Kết quả?
8. Nghệ sĩ bị khóa: bài của họ còn trong database không? Admin gỡ được không? Người khác thích được không?
9. Vì sao `decrementLikeCount` có thêm `AND p.likeCount > 0`?
10. Vì sao `removePost` chép danh sách ảnh ra trước khi xóa bài, và xóa file sau `flush()`?
11. Trong `getFeed`, nếu hỏi `existsByPostIdAndUserId` cho từng bài thay vì `findLikedPostIds`, 1 trang 20 bài tốn thêm bao nhiêu câu SQL?
12. Nghệ sĩ sửa nội dung giống hệt cũ. `updatedAt` có đổi không?
13. Frontend hiện "(đã chỉnh sửa)" dựa vào đâu?
14. Vì sao JSON có trường `likedByMe` chứ không phải `isLikedByMe`?

**Đáp án**

1. Hibernate tự làm khi `save(post)`, nhờ `@ElementCollection` (A1).
2. Ảnh có thể trả về sai thứ tự; bảng phụ không có cột `position`, khóa chính cũng đổi (C1).
3. `likePost` cần bắt lỗi trùng của `INSERT`; trong 1 transaction thì lỗi đó làm cả transaction phải hoàn tác, frontend nhận 500 (A3). `deletePost` cần xóa lượt thích và xóa bài cùng thành công hoặc cùng hoàn tác (C10).
4. Tăng 1. Lần 2, 3 thấy "đã thích" và dừng; nếu tới đúng cùng lúc thì UNIQUE chặn (A3, C15 bước 4).
5. 400 `Post does not exist`. A vẫn là `ARTIST` nên qua được `@PreAuthorize`; `findByIdAndArtistId` không tìm thấy bài vì bài không phải của A (C3, C8).
6. 400 `Content is required`. Kiểm tra mẫu chạy trước kiểm tra role (A7).
7. 400 `Maximum 4 images`: `@Size(max = 4)` đếm cả phần rỗng (A8, C5).
8. Còn. Admin gỡ được (C13). Không thích được: `Post does not exist` (mục 7.3).
9. Để `like_count` không bao giờ âm, kể cả khi dữ liệu lỡ lệch (A2).
10. Sau khi xóa, danh sách ảnh gắn với entity không còn dùng được. Xóa file sau `flush()` để database lỗi thì ảnh chưa bị xóa oan (C8).
11. Thêm 19 câu (20 câu thay cho 1 câu) (A5).
12. Không. `@PreUpdate` chỉ chạy khi dữ liệu thật sự đổi (C1, C10).
13. `updatedAt` khác `createdAt`. Lúc đăng 2 giá trị bằng đúng nhau (C1).
14. Getter `isLikedByMe()` của kiểu `boolean`: Jackson bỏ chữ `is` (C6).

## PHẦN D — TÓM TẮT FRONTEND, TEST, VẬN HÀNH VÀ PHỤ LỤC

---

## 9. TÓM TẮT CHO FRONTEND (WEB VÀ MOBILE)

Hướng dẫn đầy đủ: Phần W (web React), Phần M (mobile React Native), Phần E (từng API). Mục này là bản tóm tắt: những việc frontend nào cũng phải làm đúng.

### 9.1. Đường dẫn ảnh và giá trị `null`

- `imageUrls[i]`, `artistAvatarUrl` là đường dẫn tương đối (`/uploads/...`). Ghép địa chỉ server trước khi dùng (`mediaUrl`, `docs/song.md` W4). Không cần token (E0.7).
- `artistAvatarUrl` có thể `null`: hiện ảnh mặc định. `imageUrls` không bao giờ `null`, bài không ảnh thì là `[]`.
- Tên trường đúng chính xác: `content`, `imageUrls`, `artistId`, `artistName`, `artistAvatarUrl`, `likeCount`, `likedByMe`, `createdAt`, `updatedAt`.

### 9.2. Hiện nút theo role

| Nút | Hiện khi |
|---|---|
| Đăng bài | `user.role === "ARTIST"` |
| Sửa, Xóa trên 1 thẻ | `user.role === "ARTIST"` và `user.id === post.artistId` |
| Gỡ bài trên 1 thẻ | `user.role === "ADMIN"` |
| Tim | Luôn hiện |

`user` là hồ sơ của người đang đăng nhập (`docs/user.md` E7).

### 9.3. Đăng bài

- `FormData`: `content`, và `images` lặp lại cho từng ảnh. Không tự đặt `Content-Type` (E1).
- Kiểm tra trước: nội dung 1–2000 ký tự, tối đa 4 ảnh, mỗi ảnh JPG / PNG / WEBP tối đa 2MB (web: W6.4; mobile đổi ảnh sang JPG: M4).
- Khóa nút Đăng trong lúc gửi. Lỗi thì giữ nguyên nội dung và ảnh.
- Ghi chú "Ảnh không sửa được sau khi đăng".

### 9.4. Nút tim

- Đổi giao diện ngay khi bấm (`likedByMe` đảo lại, `likeCount` ± 1), rồi mới gọi E7 / E8. Lỗi thì trả lại như cũ (W6.1, M5).
- Không cho bấm khi request trước chưa xong.
- `Post does not exist`: bỏ bài khỏi danh sách.

### 9.5. Danh sách bài

- E2, E5, E6 trả 1 trang, mới đăng trước. Web: nút "Tải thêm" (W6.2). Mobile: tự tải khi cuộn (M6). Gộp trang thì bỏ bài trùng `id`.
- Hiện "5 phút trước" bằng `timeAgo` (W4), "(đã chỉnh sửa)" khi `updatedAt !== createdAt`. Nội dung giữ xuống dòng.

### 9.6. Sửa, xóa, gỡ

- Sửa chỉ đổi nội dung (E3). Response là bài mới: thay đúng thẻ đó.
- Xóa (E4), gỡ (E9): hỏi xác nhận, thành công thì bỏ thẻ khỏi danh sách.

### 9.7. Lỗi

- Mọi lỗi có dạng `{ "message": "..." }`. Dịch bằng bảng W5.3 (gộp `VI_POST` vào `errors.js`: W5.1).
- Lỗi chung (401, 429, 500, lỗi mạng): E0.5. Lỗi cần xử lý riêng: W5.2.
- Lỗi hay gặp do code frontend: W7 (web), M8 (mobile).

---

## 10. HƯỚNG DẪN TEST BẰNG POSTMAN

### 10.1. Chuẩn bị

1. **3 tài khoản** đang hoạt động: A (`ARTIST`), **B** (`ARTIST` khác), **U** (`USER`). Thêm 1 tài khoản **Admin** nếu test gỡ bài và khóa tài khoản. Đăng nhập cả 4 qua `POST /api/auth/login`, lưu token của từng người.
2. Ảnh để thử: 1 ảnh JPG dưới 2MB, 1 ảnh PNG dưới 2MB, 1 ảnh lớn hơn 2MB, 1 file `.txt` đổi đuôi thành `.jpg`, 1 ảnh GIF.
3. Postman: tạo Environment có biến `baseUrl = http://localhost:8080` (hoặc VPS), `tokenA`, `tokenB`, `tokenU`, `tokenAdmin`. Mỗi request: tab Authorization → Bearer Token → `{{tokenA}}`...

> **Cẩn thận:** Bài đăng hiện ngay với mọi người. Nên test trên máy của bạn (13.4). Test trên máy chủ thật thì xóa hết bài thử sau khi xong.

### 10.2. Kịch bản chính (chạy theo thứ tự)

| # | Ai | Request | Kết quả mong đợi |
|---|---|---|---|
| 1 | A | `POST /api/artist/posts`, form-data `content` = `Bài thử 1`, `images` = ảnh JPG, `images` = ảnh PNG | 200, `imageUrls` có 2 đường dẫn đúng thứ tự, `likeCount: 0`, `likedByMe: false`, `updatedAt` = `createdAt`. Ghi lại `id` (gọi là P1) |
| 2 | A | Mở `{{baseUrl}}` + `imageUrls[0]` trên trình duyệt | Thấy ảnh, không cần token |
| 3 | A | `POST /api/artist/posts`, chỉ `content` = `Bài thử 2` | 200, `imageUrls: []`. Ghi lại `id` (P2) |
| 4 | U | `GET /api/posts?page=0&size=20` | P2 đứng trước P1 (mới trước), cả 2 có `likedByMe: false` |
| 5 | U | `POST /api/posts/{P1}/like` | 200 `Post liked` |
| 6 | U | `GET /api/posts` | P1 có `likeCount: 1`, `likedByMe: true` |
| 7 | U | `POST /api/posts/{P1}/like` lần 2 | 200 `Post liked`, gọi lại bước 6: `likeCount` vẫn 1 |
| 8 | B | `GET /api/posts` | P1 có `likeCount: 1`, `likedByMe: false` (B chưa thích) |
| 9 | U | `DELETE /api/posts/{P1}/like` | 200 `Post unliked`, `likeCount` về 0 |
| 10 | U | `DELETE /api/posts/{P1}/like` lần 2 | 200 `Post unliked`, `likeCount` vẫn 0 |
| 11 | A | `PUT /api/artist/posts/{P1}`, JSON `{ "content": "Bài thử 1 (đã sửa)" }` | 200, nội dung mới, `imageUrls` giữ nguyên, `updatedAt` khác `createdAt` |
| 12 | A | `GET /api/artist/posts` | Có P1, P2 |
| 13 | U | `GET /api/posts/artists/{id của A}` | Có P1, P2. `GET /api/posts/artists/{id của U}`: `content: []` |
| 14 | A | `DELETE /api/artist/posts/{P2}` | 200 `Post has been deleted`. Gọi lại bước 12: không còn P2 |
| 15 | Admin | `DELETE /api/admin/posts/{P1}` | 200 `Post has been removed`. Mở lại đường dẫn ảnh ở bước 2: 404 (file đã xóa) |

### 10.3. Dữ liệu sai (đăng bài, sửa bài)

| # | Gửi | Kết quả |
|---|---|---|
| 1 | Không có `content` | 400 `Content is required` |
| 2 | `content` = 3 dấu cách | 400 `Content is required` |
| 3 | `content` 2001 ký tự | 400 `Content must not exceed 2000 characters` |
| 4 | 5 ảnh | 400 `Maximum 4 images` |
| 5 | 4 ảnh và 1 dòng `images` chưa chọn file | 400 `Maximum 4 images` (phần rỗng cũng bị đếm) |
| 6 | 1 dòng `images` chưa chọn file, không ảnh nào khác | 200, `imageUrls: []` (phần rỗng bị bỏ qua) |
| 7 | Ảnh lớn hơn 2MB | 400 `Image must not exceed 2MB` |
| 8 | Ảnh GIF | 400 `Only JPG, PNG or WEBP images are allowed` |
| 9 | File `.txt` đổi đuôi `.jpg` (Postman khai `image/jpeg`) | 400 `Invalid or corrupted image file` |
| 10 | Ảnh JPG hợp lệ rồi file `.txt` giả | 400 `Invalid or corrupted image file`; kiểm tra thư mục `uploads/posts/`: không có file mới nào còn lại |
| 11 | Key `images` kiểu Text, giá trị `abc` | 400 `Invalid value for images` |
| 12 | Body raw JSON thay vì form-data | 415 |
| 13 | `PUT /api/artist/posts/{id}` với `{}` | 400 `Content is required` |
| 14 | `PUT /api/artist/posts/{id}` với JSON hỏng `{"content":` | 400 `Invalid request data` |
| 15 | `GET /api/posts?page=abc` | 400 `Invalid parameter: page` |
| 16 | `GET /api/posts?size=1000` | 200, `size: 50` |
| 17 | `POST /api/posts/abc/like` | 400 `Invalid parameter: postId` |
| 18 | `POST /api/posts/999999/like` | 400 `Post does not exist` |

### 10.4. Quyền

| # | Ai | Request | Kết quả |
|---|---|---|---|
| 1 | U | `POST /api/artist/posts` (dữ liệu đúng) | 403 |
| 2 | U | `GET /api/artist/posts` | 403 |
| 3 | B | `PUT /api/artist/posts/{bài của A}` | 400 `Post does not exist` |
| 4 | B | `DELETE /api/artist/posts/{bài của A}` | 400 `Post does not exist` |
| 5 | A | `DELETE /api/admin/posts/{bài của A}` | 403 |
| 6 | Admin | `PUT /api/artist/posts/{bài của A}` | 403 |
| 7 | Admin | `POST /api/artist/posts` | 403 |
| 8 | A | `POST /api/posts/{bài của A}/like` (thích bài của chính mình) | 200 |
| 9 | Không token | `GET /api/posts` | 401 |

### 10.5. Bài của nghệ sĩ bị khóa

1. A đăng 1 bài (P3). U thích P3.
2. Admin khóa A: `PUT /api/admin/users/{id của A}/lock` (`docs/user.md` E19).
3. U gọi `GET /api/posts`: không còn P3. `GET /api/posts/artists/{id của A}`: `content: []`.
4. U gọi `POST /api/posts/{P3}/like` và `DELETE /api/posts/{P3}/like`: 400 `Post does not exist`.
5. Mở khóa A: `PUT /api/admin/users/{id của A}/unlock` (`docs/user.md` E20).
6. U gọi `GET /api/posts`: P3 hiện lại, `likeCount: 1`, `likedByMe: true`.
7. Khóa A lần nữa, rồi Admin gọi `DELETE /api/admin/posts/{P3}`: 200 (gỡ được cả bài đang ẩn).

Có thể thay bước khóa bằng đổi role A về `USER` (`PUT /api/admin/users/{id}/role`, `docs/user.md` E24): kết quả giống hệt.

### 10.6. Kiểm tra trực tiếp trong MySQL (tùy chọn)

```bash
mysql -u myspotify -p myspotify_db
```

```sql
SELECT id, artist_id, LEFT(content, 30), like_count, created_at, updated_at FROM posts ORDER BY id DESC LIMIT 10;
SELECT * FROM post_images ORDER BY post_id, position;
SELECT * FROM post_likes ORDER BY post_id;
```

Sau mỗi bước ở 10.2, `like_count` của mỗi bài phải bằng số dòng của bài đó trong `post_likes` (câu 4 ở N3.2).

---

## 11. BẢO MẬT VÀ PHÂN QUYỀN

### 11.1. Ma trận quyền

| API | Chưa đăng nhập | `USER` | `ARTIST` | `ADMIN` |
|---|---|---|---|---|
| E1 Đăng bài | 401 | 403 | Được | 403 |
| E2 Bài của tôi | 401 | 403 | Được (bài của mình) | 403 |
| E3 Sửa, E4 Xóa | 401 | 403 | Chỉ bài của mình (bài người khác: 400) | 403 |
| E5 Bảng tin, E6 Bài của 1 nghệ sĩ | 401 | Được | Được | Được |
| E7 Thích, E8 Bỏ thích | 401 | Được | Được | Được |
| E9 Gỡ bài | 401 | 403 | 403 | Được |
| Ảnh `/uploads/posts/...` | Được | Được | Được | Được |

### 11.2. Các lớp bảo vệ

| Lớp | Chặn gì | Ở đâu |
|---|---|---|
| 1. Token + phiên | Chưa đăng nhập, token giả / hết hạn, phiên bị thay | `JwtAuthenticationFilter` (`docs/user.md` C11) |
| 2. Giới hạn tần suất | Quá 100 request / 60 giây | `RateLimitFilter` (`docs/user.md` C12) |
| 3. Role | Người nghe gọi API nghệ sĩ, người không phải Admin gọi API gỡ bài | `@PreAuthorize` ở đầu 2 Controller (A7) |
| 4. Nghệ sĩ đang hoạt động | Tài khoản bị đổi role / khóa đúng lúc request đang chạy | `PostService.getArtist` (C8) |
| 5. Đúng chủ bài | Nghệ sĩ sửa, xóa bài của nghệ sĩ khác | `findByIdAndArtistId` (C3) |
| 6. Bài đang hiển thị | Thích bài của nghệ sĩ bị khóa | `VISIBLE_CONDITION` (A4) |
| 7. Kiểm tra ảnh | File giả, file quá lớn, sai loại | `FileStorageService.saveImage` |
| 8. Ràng buộc database | Thích trùng | `uk_post_likes_post_user` |

### 11.3. Ví dụ tấn công và cách hệ thống chặn

| Thử | Kết quả |
|---|---|
| Người nghe tự gọi `POST /api/artist/posts` bằng Postman | 403 ở lớp 3 |
| Nghệ sĩ B đoán id bài của A rồi gọi `DELETE /api/artist/posts/{id}` | 400 `Post does not exist` ở lớp 5. B cũng không biết được bài đó có tồn tại hay không |
| Gửi file `.exe` đổi tên thành `.jpg`, khai `image/jpeg` | 400 `Invalid or corrupted image file`: server đọc vài byte đầu của file để kiểm tra (lớp 7) |
| Gửi nội dung chứa `<script>...</script>` | Server lưu nguyên chữ. Không nguy hiểm khi frontend hiện bằng chữ thường (React, `Text` của React Native). Nguy hiểm nếu frontend dùng `dangerouslySetInnerHTML` / `innerHTML`: không bao giờ làm vậy |
| Gửi 1000 request thích / bỏ thích liên tục để "bơm" số | Thích lần 2 không tăng số (A3). Quá 100 request / phút thì 429 |
| Gửi `artistId` của người khác trong body để đăng bài dưới tên họ | Không có trường đó: id người đăng luôn lấy từ token |

---

## 12. XỬ LÝ ĐỒNG THỜI (NHIỀU REQUEST CÙNG LÚC)

| Tình huống | Điều gì xảy ra | Kết quả |
|---|---|---|
| 1 người bấm thích 2 lần đúng cùng lúc | Cả 2 request thấy "chưa thích"; request sau bị UNIQUE chặn khi `INSERT`, bị bắt và bỏ qua (A3) | Cả 2 trả 200, `like_count` + 1 |
| 100 người thích cùng 1 bài cùng lúc | Mỗi request cộng bằng `UPDATE ... + 1` thẳng trong database (A2) | Đủ 100 lượt |
| 1 người bỏ thích 2 lần cùng lúc | MySQL chỉ cho 1 request xóa được dòng; request kia xóa 0 dòng nên không trừ (C12) | `like_count` - 1 |
| Thêm dòng thích xong thì mất kết nối database trước khi cộng | `save` và `incrementLikeCount` không chung transaction | `like_count` thiếu 1 so với `post_likes` (rất hiếm, câu 4 ở N3.2 phát hiện được) |
| Nghệ sĩ xóa bài đúng lúc người khác bấm thích | Request thích qua được bước tìm bài; `INSERT` bị khóa ngoại chặn vì bài vừa bị xóa, bị bắt giống lỗi trùng | Request thích trả 200 `Post liked` dù bài đã mất. Lần tải sau bài không còn trên bảng tin |
| Nghệ sĩ sửa bài ở 2 tab cùng lúc | Không có cột `version` (khác bảng `songs`) | Lần lưu sau ghi đè lần trước, không báo lỗi |
| Bấm Đăng 2 lần | 2 request độc lập | 2 bài giống nhau. Frontend phải khóa nút |

---

## 13. CẤU HÌNH, DEPLOY VÀ DATABASE

### 13.1. Không có cấu hình riêng

Module Post không thêm khóa cấu hình mới. Dùng lại:

- `app.upload-dir` (thư mục lưu ảnh; ảnh bài đăng nằm ở `<upload-dir>/posts/`).
- `spring.servlet.multipart.max-file-size=100MB`, `max-request-size=110MB` (giới hạn upload chung; ảnh còn bị giới hạn riêng 2MB).
- Rate limit chung.

### 13.2. Deploy và tạo bảng

1. Làm trên nhánh tính năng (module này: nhánh `posts`), mở Pull Request, merge vào `main` (Pull Request #12).
2. GitHub Actions tự build và chạy `deploy.sh` trên VPS.

Về 3 bảng `posts`, `post_images`, `post_likes` trên VPS:

- Các tài liệu khác ghi VPS dùng `ddl-auto=validate` (Hibernate chỉ kiểm tra, không tự tạo bảng).
- Lúc deploy module Post, 3 bảng đã có sẵn trên VPS và khớp với entity (đã kiểm tra bằng `DESCRIBE`), nên không phải tạo thêm.
- Môi trường mới (VPS mới, database mới) có `validate`: chạy SQL ở mục 6.5 trước khi deploy, nếu không ứng dụng không khởi động được.

### 13.3. Lưu ý khi xóa dữ liệu bằng SQL

- **Xóa 1 bài bằng tay:** xóa `post_likes` và `post_images` của bài trước, rồi mới xóa `posts`. File ảnh trên VPS phải tự xóa trong `/home/myspotify/uploads/posts/`.

  ```sql
  DELETE FROM post_likes WHERE post_id = 5;
  DELETE FROM post_images WHERE post_id = 5;
  DELETE FROM posts WHERE id = 5;
  ```

- **Xóa hẳn 1 tài khoản bằng SQL** (bình thường tài khoản chỉ bị xóa mềm): xóa lượt thích của người đó, xóa bài của người đó (theo thứ tự ở trên), rồi mới xóa `users`.
- **Sửa `like_count` bị lệch:**

  ```sql
  UPDATE posts p SET like_count = (SELECT COUNT(*) FROM post_likes pl WHERE pl.post_id = p.id);
  ```

### 13.4. Chạy thử trên máy của bạn

1. Chạy được backend trên máy theo `docs/user.md` mục 21.7.
2. Có ít nhất 1 tài khoản `ARTIST`: tạo người dùng, xin làm nghệ sĩ, dùng Admin duyệt (`docs/user.md` mục 13), hoặc làm theo `docs/song.md` mục 24.5.
3. Lần chạy đầu, `ddl-auto=update` tự tạo 3 bảng. Kiểm tra:

   ```sql
   SHOW CREATE TABLE post_likes;
   SHOW CREATE TABLE post_images;
   ```

   Phải thấy `UNIQUE KEY uk_post_likes_post_user (post_id, user_id)` và khóa chính `(post_id, position)`.
4. Chạy kịch bản 10.2. Sau mỗi bước, xem dữ liệu bằng các câu ở 10.6 và xem thư mục `uploads/posts/` trong project.

---

## 14. GIỚI HẠN ĐÃ BIẾT VÀ HƯỚNG PHÁT TRIỂN

### 14.1. Giới hạn hiện tại

| # | Giới hạn | Ảnh hưởng | Hướng cải thiện |
|---|---|---|---|
| 1 | Không sửa được ảnh | Muốn đổi ảnh phải xóa bài (mất lượt thích) rồi đăng lại | API thêm / bỏ ảnh, giữ tối đa 4 |
| 2 | Không có bình luận, chia sẻ | Người nghe chỉ thích được | Bảng `post_comments` |
| 3 | Chưa có "theo dõi nghệ sĩ" | Bảng tin là bài của mọi nghệ sĩ | Bảng `follows`, bảng tin chỉ lấy nghệ sĩ đang theo dõi |
| 4 | Chưa có API xem 1 bài theo id | Chưa làm được đường link chia sẻ 1 bài | `GET /api/posts/{postId}` (bài luyện tập C16) |
| 5 | Admin không có danh sách bài riêng, không lọc, không tìm | Bài của nghệ sĩ đang bị khóa (đang ẩn) Admin không thấy để gỡ, trừ khi biết id | `GET /api/admin/posts` có lọc theo nghệ sĩ, trạng thái |
| 6 | Gỡ bài không ghi lý do, không lưu ai gỡ, không báo nghệ sĩ | Nghệ sĩ không biết vì sao bài mất | Xóa mềm kèm lý do, giống gỡ bài hát (`docs/song.md` E29) |
| 7 | `save` lượt thích và cộng `like_count` không chung transaction | Rất hiếm khi lệch 1 | Câu `UPDATE` sửa lệch (13.3) chạy định kỳ |
| 8 | Không có cột `version` | 2 tab sửa cùng 1 bài: lần sau ghi đè lần trước | `@Version` như bảng `songs` |
| 9 | Mapper tải nghệ sĩ và ảnh từng bài bằng câu riêng | Trang 20 bài có thể hơn 20 câu SQL | `@EntityGraph` / `JOIN FETCH` / `@BatchSize` |
| 10 | Không giới hạn số bài mỗi nghệ sĩ, không chống spam | 1 nghệ sĩ đăng liên tục chiếm cả bảng tin | Giới hạn số bài / giờ |
| 11 | Không lọc từ ngữ | Bài phản cảm hiện tới khi Admin gỡ | Lọc từ ngữ khi đăng, cho người dùng báo cáo bài |
| 12 | Thích bài vừa bị xóa vẫn trả 200 (mục 12) | Người dùng thấy "đã thích" 1 bài không còn | Bắt riêng lỗi khóa ngoại, trả `Post does not exist` |

### 14.2. Ý tưởng mở rộng

- Theo dõi nghệ sĩ, bảng tin cá nhân hóa, thông báo khi nghệ sĩ đang theo dõi đăng bài.
- Bình luận, trả lời bình luận.
- Đính kèm 1 bài hát vào bài đăng (nút phát ngay trong bảng tin).
- Ghim bài lên đầu trang nghệ sĩ.
- Hẹn giờ đăng bài (giống `releaseAt` của bài hát).
- Người dùng báo cáo bài vi phạm, Admin xem danh sách báo cáo.

---

## 15. CÂU HỎI THƯỜNG GẶP

**H: Mình chưa học Spring Boot, đọc từ đâu?**
Đ: Phần A của `docs/user.md` (kiến thức chung) → Phần A của `docs/song.md` (truy vấn, phân trang, upload file) → Phần A của tài liệu này → lộ trình thứ 2 ở mục 1.2.

**H: Người nghe muốn đăng bài thì làm sao?**
Đ: Phải xin làm nghệ sĩ và được Admin duyệt (`docs/user.md` mục 13, E16). Chỉ `ARTIST` đăng được bài.

**H: Bài đăng có cần Admin duyệt như bài hát không?**
Đ: Không. Đăng là hiện ngay. Admin chỉ gỡ sau khi thấy vi phạm.

**H: Sửa ảnh của bài đã đăng được không?**
Đ: Không. Chỉ sửa được nội dung. Muốn đổi ảnh thì xóa bài, đăng lại (mất lượt thích cũ).

**H: Bấm thích 2 lần có bị tính 2 không?**
Đ: Không. Lần 2 vẫn trả 200 nhưng không tăng số (A3, mục 7.6).

**H: Vì sao thích xong server không trả số lượt thích mới?**
Đ: Để API nhẹ và nhanh. Frontend tự cộng / trừ ngay khi bấm (W6.1). Lần tải danh sách sau sẽ có số chính xác.

**H: Nghệ sĩ sửa, xóa bài của nghệ sĩ khác thì sao lại nhận 400 chứ không phải 403?**
Đ: Server tìm bài theo cả id bài và id người gọi. Với người gọi, bài đó "không tồn tại". Cách này cũng không để lộ bài nào có thật (mục 7.7).

**H: Admin có sửa được bài không?**
Đ: Không. Admin chỉ gỡ (xóa hẳn) được. API sửa, xóa ở `/api/artist/posts` chỉ dành cho nghệ sĩ là chủ bài.

**H: Nghệ sĩ bị khóa thì bài của họ đi đâu?**
Đ: Vẫn trong database nhưng bị ẩn khỏi bảng tin và không thích được. Mở khóa thì hiện lại, lượt thích còn nguyên (mục 7.3).

**H: Nghệ sĩ tự thích bài của mình được không?**
Đ: Được. Không có luật cấm.

**H: Bảng tin có lọc theo nghệ sĩ mình theo dõi không?**
Đ: Chưa. Bảng tin là bài của mọi nghệ sĩ đang hoạt động (mục 14).

**H: Xóa bài có xóa ảnh trên máy chủ không?**
Đ: Có. Cả nghệ sĩ xóa lẫn Admin gỡ đều xóa file ảnh (mục 7.9).

**H: Vì sao bài không có ảnh vẫn có `imageUrls: []` chứ không phải `null`?**
Đ: Entity khởi tạo danh sách rỗng, Mapper chép ra danh sách mới. Frontend cứ dùng `post.imageUrls.length`, không phải kiểm tra `null`.

**H: `createdAt` có số lẻ dài sau giây?**
Đ: Là phần lẻ của giây (micro giây), bình thường. Hiển thị thì cắt bớt hoặc dùng `timeAgo` (W4).

**H: `images` gửi thế nào trong Postman?**
Đ: Body → form-data → mỗi ảnh 1 dòng cùng key `images`, đổi kiểu dòng sang File rồi chọn ảnh. Đừng để dòng `images` trống (N5, mục 10.3).

---

## 16. PHỤ LỤC

### 16.1. Bảng tổng hợp API

| # | Method | URL | Ai gọi | Thẻ |
|---|---|---|---|---|
| 1 | POST | `/api/artist/posts` | `ARTIST` | E1 |
| 2 | GET | `/api/artist/posts` | `ARTIST` | E2 |
| 3 | PUT | `/api/artist/posts/{postId}` | `ARTIST`, bài của mình | E3 |
| 4 | DELETE | `/api/artist/posts/{postId}` | `ARTIST`, bài của mình | E4 |
| 5 | GET | `/api/posts` | Đã đăng nhập | E5 |
| 6 | GET | `/api/posts/artists/{artistId}` | Đã đăng nhập | E6 |
| 7 | POST | `/api/posts/{postId}/like` | Đã đăng nhập | E7 |
| 8 | DELETE | `/api/posts/{postId}/like` | Đã đăng nhập | E8 |
| 9 | DELETE | `/api/admin/posts/{postId}` | `ADMIN` | E9 |

### 16.2. Bảng message lỗi nghiệp vụ và nơi phát sinh

| Message | Phát sinh ở |
|---|---|
| `Content is required`, `Content must not exceed 2000 characters` | `CreatePostRequest`, `UpdatePostRequest` (`@NotBlank`, `@Size`) |
| `Maximum 4 images` | `CreatePostRequest` (`@Size`) và `PostService.createPost` |
| `Post does not exist` | `PostService.getMyPost`, `likePost`, `unlikePost`, `removePostByAdmin` |
| `Only active artists can manage posts` | `PostService.getArtist` |
| `User does not exist` | `PostService.getArtist`, `likePost`; `UserService.getByEmail` |
| `Image must not exceed 2MB`, `Only JPG, PNG or WEBP images are allowed`, `Invalid or corrupted image file` | `FileStorageService.saveImage` |
| `Invalid value for ...`, `Invalid parameter: ...`, `Invalid request data`, `File is too large`, 403, 401, 500 | `GlobalExceptionHandler` |
| `Post has been deleted`, `Post liked`, `Post unliked`, `Post has been removed` (thành công) | 3 Controller |

### 16.3. Bản đồ "muốn sửa X thì mở file nào"

| Muốn thay đổi | Mở file |
|---|---|
| Thêm / sửa API, đường dẫn | 3 file trong `controller/` (theo người gọi) |
| Quy tắc nghiệp vụ (ai sửa, thích thế nào...) | `service/PostService.java` |
| Số ảnh tối đa | `PostService.MAX_IMAGES` và `@Size(max = 4)` trong `CreatePostRequest` |
| Độ dài nội dung | `@Size(max = 2000)` trong 2 DTO request |
| Số bài tối đa mỗi trang | `PostService.MAX_PAGE_SIZE` |
| Thư mục lưu ảnh | `PostService.IMAGE_FOLDER` |
| Thứ tự bài | `PostService.pageable` |
| Điều kiện "bài đang hiển thị" | `PostRepository.VISIBLE_CONDITION` |
| Trường JSON trả về | `dto/post/PostResponse.java` + `mapper/PostMapper.java` |
| Dung lượng, loại ảnh | `FileStorageService.saveImage` (ảnh hưởng cả ảnh đại diện, ảnh bìa bài hát, ảnh bìa playlist) |
| Thông báo lỗi chung | `exception/GlobalExceptionHandler.java` |

### 16.4. Tài liệu liên quan

- `docs/user.md`: tài khoản, đăng nhập, xin làm nghệ sĩ, khóa tài khoản. Phần N, Phần A là kiến thức chung; Phần W, Phần M là phần nền của hướng dẫn frontend.
- `docs/song.md`: trang nghệ sĩ (`GET /api/songs/artists/{artistId}`), phân trang, hàm tiện ích `media.js`, bảng dịch lỗi mà W5.1 mở rộng.
- `docs/playlist.md`: module Playlist; cùng khuôn bảng nối có ràng buộc duy nhất và xóa hàng loạt.
- Swagger: `http://157.66.100.87:8080/swagger-ui.html`, xem danh sách API. Chưa có chỗ dán token nên chưa thử được các API của module Post (N5).
- Comment trong từng file code của module: giải thích chi tiết từng dòng, viết cho người chưa học Spring.

### 16.5. Bản đồ file → mục giải thích

| File | Nghiệp vụ (Phần B) | Giải thích code (Phần C) |
|---|---|---|
| `entity/Post.java` | 6.1, 6.2, 7.5 | C1, A1 |
| `entity/PostLike.java` | 6.3, 7.6 | C2, A3 |
| `repository/PostRepository.java` | 7.3, 7.4, 7.6 | C3, A2, A4, A6 |
| `repository/PostLikeRepository.java` | 7.6 | C4, A5 |
| `dto/post/CreatePostRequest.java`, `UpdatePostRequest.java` | 7.1, 7.2 | C5, A8 |
| `dto/post/PostResponse.java` | 4 | C6 |
| `mapper/PostMapper.java` | 4 | C7 |
| `service/PostService.java` | 7 | C8 → C13, A2, A3, A5, A6, A8 |
| `controller/ArtistPostController.java`, `PostController.java`, `AdminPostController.java` | 4, 11 | C14, A7, N4 |

### 16.6. Kiểu dữ liệu TypeScript cho frontend

Viết đúng theo các class DTO trong `dto/post/` và `dto/song/PageResponse.java`.

```ts
export interface MessageResponse { message: string; }   // E4, E7, E8, E9 và mọi lỗi

export interface PageResponse<T> {                      // E2, E5, E6 (E0.8)
  content: T[];
  page: number;           // đánh số từ 0
  size: number;
  totalElements: number;
  totalPages: number;
}

export interface PostResponse {                         // E1, E3 và phần tử của các trang
  id: number;
  content: string;
  imageUrls: string[];          // 0–4 đường dẫn tương đối, đúng thứ tự, không bao giờ null
  artistId: number;
  artistName: string;           // nghệ danh
  artistAvatarUrl: string | null;
  likeCount: number;
  likedByMe: boolean;           // người đang xem đã thích chưa
  createdAt: string;            // giờ Việt Nam, "2026-11-30T09:00:00.418237"
  updatedAt: string;            // bằng createdAt nếu chưa sửa
}

export interface UpdatePostInput { content: string; }   // E3, gửi JSON

// E1 gửi FormData: "content" (chuỗi) và "images" (lặp lại, mỗi lần 1 file, tối đa 4)
```

### 16.7. Bảng tra: chức năng → API → nghiệp vụ → code

| Chức năng | Thẻ API | Nghiệp vụ | Hàm xử lý chính | Code | Web | Mobile |
|---|---|---|---|---|---|---|
| Đăng bài | E1 | 7.1, 7.2, 7.5 | `PostService.createPost` | C9, A8 | W6.4 | M4, M7 |
| Bài đăng của tôi | E2 | 7.4 | `PostService.getMyPosts` | C10 | W6.5 | M6 |
| Sửa nội dung | E3 | 7.2, 7.7 | `PostService.updatePost` | C10 | W6.1 | M5 |
| Xóa bài | E4 | 7.7, 7.9 | `PostService.deletePost` | C10, C8 | W6.1 | M5 |
| Bảng tin | E5 | 7.3, 7.4 | `PostService.getFeed` | C11, A5, A6 | W6.2 | M6 |
| Bài của 1 nghệ sĩ | E6 | 7.3, 7.4 | `PostService.getArtistPosts` | C11 | W6.3 | M6 |
| Thích | E7 | 7.6 | `PostService.likePost` | C12, N4, A3 | W6.1 | M5 |
| Bỏ thích | E8 | 7.6 | `PostService.unlikePost` | C12 | W6.1 | M5 |
| Gỡ bài vi phạm | E9 | 7.8, 7.9 | `PostService.removePostByAdmin` | C13, C8 | W6.6 | M5 |
