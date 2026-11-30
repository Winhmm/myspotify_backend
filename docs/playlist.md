# MODULE PLAYLIST — TÀI LIỆU ĐẦY ĐỦ

Nghiệp vụ, API, hướng dẫn frontend web, hướng dẫn mobile và giải thích code của module playlist.

| Thông tin | Nội dung |
|---|---|
| Dự án | MySpotify Backend (Spring Boot 4.1.1, MySQL, Redis, MongoDB). `pom.xml` khai Java 17, VPS chạy JDK 25 |
| Package gốc | `com.winhmm.myspotify` |
| Cập nhật lần cuối | 01/12/2026 |
| Khớp với code | Nhánh `main`, commit `fec248e`. Code module Playlist không thay đổi kể từ commit `69878a4` (08/11/2026) |
| Tài liệu liên quan | `docs/user.md` (tài khoản, đăng nhập; Phần N và Phần A của tài liệu đó là kiến thức chung, nên đọc trước), `docs/song.md` (bài hát, điều kiện "đang phát hành", trình phát nhạc; module Playlist dùng lại bài hát của module này) |

## BẠN LÀ AI? BẮT ĐẦU TỪ ĐÂU?

| Bạn là | Bắt đầu ở | Sau đó |
|---|---|---|
| Người chưa biết gì về công nghệ | Phần N của `docs/user.md`, rồi Phần N của tài liệu này | Mục 2, 7 trong Phần B |
| Bạn làm frontend web (React) | Phần W | Tra từng API ở Phần E |
| Bạn làm frontend mobile (React Native) | Phần M | W5, W6, rồi tra từng API ở Phần E |
| Tester | Mục 12 | Phần E: mỗi API có sẵn các trường hợp lỗi để thử |
| Người làm backend | Phần B | Phần C |

Lộ trình đọc chi tiết cho từng người: mục 1.2.

---

## MỤC LỤC

**Mở đầu**

- 0. [Có gì mới trong bản cập nhật này](#0-có-gì-mới-trong-bản-cập-nhật-này)
- 1. [Cách đọc tài liệu này](#1-cách-đọc-tài-liệu-này)

**[Phần N. Nhập môn module Playlist cho người chưa biết gì về công nghệ](#phần-n--nhập-môn-module-playlist-cho-người-chưa-biết-gì-về-công-nghệ)**

- N1. [Module Playlist trong 5 phút](#n1-module-playlist-trong-5-phút)
- N2. [Một playlist gồm những gì? Cất ở đâu?](#n2-một-playlist-gồm-những-gì-cất-ở-đâu)
- N3. [SQL thực hành với dữ liệu playlist](#n3-sql-thực-hành-với-dữ-liệu-playlist)
- N4. [Theo tính năng "Thêm bài vào playlist" đi xuyên qua 4 file code](#n4-theo-tính-năng-thêm-bài-vào-playlist-đi-xuyên-qua-4-file-code)
- N5. [Tự bấm thử: tạo playlist, thêm bài, xem, xóa](#n5-tự-bấm-thử-tạo-playlist-thêm-bài-xem-xóa)
- N6. [Từ điển "đời thường ↔ kỹ thuật" của module Playlist](#n6-từ-điển-đời-thường--kỹ-thuật-của-module-playlist)

**[Phần A. Kiến thức nền riêng cho module Playlist](#phần-a--kiến-thức-nền-riêng-cho-module-playlist)**

- A1. [Bảng nối có thêm thông tin: dùng 1 entity riêng thay vì @ManyToMany](#a1-bảng-nối-có-thêm-thông-tin-dùng-1-entity-riêng-thay-vì-manytomany)
- A2. [Ràng buộc duy nhất trên nhiều cột: @UniqueConstraint](#a2-ràng-buộc-duy-nhất-trên-nhiều-cột-uniqueconstraint)
- A3. [JOIN FETCH: đọc kèm dữ liệu liên quan trong cùng 1 câu SQL](#a3-join-fetch-đọc-kèm-dữ-liệu-liên-quan-trong-cùng-1-câu-sql)
- A4. [Dùng lại điều kiện của repository khác, và truy vấn trả về 1 cột](#a4-dùng-lại-điều-kiện-của-repository-khác-và-truy-vấn-trả-về-1-cột)
- A5. [Xóa hàng loạt và thứ tự xóa khi có khóa ngoại](#a5-xóa-hàng-loạt-và-thứ-tự-xóa-khi-có-khóa-ngoại)
- A6. [Báo lỗi 403 từ trong Service: AccessDeniedException](#a6-báo-lỗi-403-từ-trong-service-accessdeniedexception)
- A7. [Boolean khác boolean, và tên trường bắt đầu bằng is](#a7-boolean-khác-boolean-và-tên-trường-bắt-đầu-bằng-is)
- A8. [Service trả thẳng DTO](#a8-service-trả-thẳng-dto)

**[Phần B. Nghiệp vụ và API](#phần-b--nghiệp-vụ-và-api)**

- 2. [Module Playlist giải quyết bài toán gì?](#2-module-playlist-giải-quyết-bài-toán-gì)
- 3. [Từ điển thuật ngữ](#3-từ-điển-thuật-ngữ)
- 4. [Danh sách chức năng và API](#4-danh-sách-chức-năng-và-api)
- 5. [Kiến trúc và vị trí các file](#5-kiến-trúc-và-vị-trí-các-file)
- 6. [Dữ liệu: MySQL và ổ đĩa](#6-dữ-liệu-mysql-và-ổ-đĩa)
- 7. [Quy tắc nghiệp vụ chi tiết](#7-quy-tắc-nghiệp-vụ-chi-tiết)
- 8. [Chi tiết từng API](#8-chi-tiết-từng-api)
- 9. [Cấu trúc JSON trả về](#9-cấu-trúc-json-trả-về)
- 10. [Xử lý lỗi](#10-xử-lý-lỗi)

**[Phần E. Từ điển API: 10 thẻ, mỗi API 1 thẻ](#phần-e--từ-điển-api-10-thẻ-mỗi-api-1-thẻ)**

- E0. [Những điều chung cho cả 10 API](#e0-những-điều-chung-cho-cả-10-api)
- E1. [Tạo playlist](#e1-tạo-playlist): `POST /api/playlists`
- E2. [Playlist của tôi](#e2-playlist-của-tôi): `GET /api/playlists/me`
- E3. [Playlist công khai của 1 người](#e3-playlist-công-khai-của-1-người): `GET /api/playlists/users/{userId}`
- E4. [Chi tiết 1 playlist](#e4-chi-tiết-1-playlist): `GET /api/playlists/{playlistId}`
- E5. [Sửa tên, mô tả, công khai / riêng tư](#e5-sửa-tên-mô-tả-công-khai--riêng-tư): `PUT /api/playlists/{playlistId}`
- E6. [Đổi ảnh bìa](#e6-đổi-ảnh-bìa): `PUT /api/playlists/{playlistId}/cover`
- E7. [Gỡ ảnh bìa riêng](#e7-gỡ-ảnh-bìa-riêng): `DELETE /api/playlists/{playlistId}/cover`
- E8. [Thêm 1 bài vào playlist](#e8-thêm-1-bài-vào-playlist): `POST /api/playlists/{playlistId}/songs/{songId}`
- E9. [Bỏ 1 bài khỏi playlist](#e9-bỏ-1-bài-khỏi-playlist): `DELETE /api/playlists/{playlistId}/songs/{songId}`
- E10. [Xóa playlist](#e10-xóa-playlist): `DELETE /api/playlists/{playlistId}`
- E11. [Bảng tra nhanh 10 API](#e11-bảng-tra-nhanh-10-api)

**[Phần W. Hướng dẫn cho bạn làm frontend web (React)](#phần-w--hướng-dẫn-cho-bạn-làm-frontend-web-react)**

- W1. [Bức tranh chung](#w1-bức-tranh-chung)
- W2. [Chuẩn bị](#w2-chuẩn-bị)
- W3. [File gọi API: src/api/playlistApi.js](#w3-file-gọi-api-srcapiplaylistapijs)
- W4. [Hàm tiện ích: src/utils/playlist.js](#w4-hàm-tiện-ích-srcutilsplaylistjs)
- W5. [Xử lý lỗi và dữ liệu dùng chung](#w5-xử-lý-lỗi-và-dữ-liệu-dùng-chung)
- W6. [Từng màn hình](#w6-từng-màn-hình)
- W7. [Lỗi hay gặp khi làm web](#w7-lỗi-hay-gặp-khi-làm-web)
- W8. [Checklist trước khi bàn giao web](#w8-checklist-trước-khi-bàn-giao-web)

**[Phần M. Hướng dẫn cho bạn làm mobile app (React Native)](#phần-m--hướng-dẫn-cho-bạn-làm-mobile-app-react-native)**

- M1. [Mobile khác web ở đâu (với module Playlist)?](#m1-mobile-khác-web-ở-đâu-với-module-playlist)
- M2. [Chuẩn bị](#m2-chuẩn-bị)
- M3. [File gọi API: src/api/playlistApi.js](#m3-file-gọi-api-srcapiplaylistapijs)
- M4. [Chọn ảnh bìa: src/playlist/pickCover.js](#m4-chọn-ảnh-bìa-srcplaylistpickcoverjs)
- M5. [Màn tạo playlist: src/screens/CreatePlaylistScreen.js](#m5-màn-tạo-playlist-srcscreenscreateplaylistscreenjs)
- M6. [Màn chi tiết playlist: src/screens/PlaylistScreen.js](#m6-màn-chi-tiết-playlist-srcscreensplaylistscreenjs)
- M7. ["Thêm vào playlist": src/playlist/AddToPlaylistSheet.js](#m7-thêm-vào-playlist-srcplaylistaddtoplaylistsheetjs)
- M8. [Hàng chờ trên trình phát: viết lại src/player/PlayerContext.js](#m8-hàng-chờ-trên-trình-phát-viết-lại-srcplayerplayercontextjs)
- M9. [Lỗi hay gặp khi làm mobile](#m9-lỗi-hay-gặp-khi-làm-mobile)
- M10. [Checklist trước khi bàn giao app](#m10-checklist-trước-khi-bàn-giao-app)

**[Phần C. Đọc code từng file](#phần-c--đọc-code-từng-file-của-module-playlist)**

- C0. [Cách đọc phần này](#c0-cách-đọc-phần-này)
- C1. [entity/Playlist.java — bảng playlists](#c1-entityplaylistjava--bảng-playlists)
- C2. [entity/PlaylistSong.java — bảng playlist_songs](#c2-entityplaylistsongjava--bảng-playlist_songs)
- C3. [repository/PlaylistRepository.java](#c3-repositoryplaylistrepositoryjava)
- C4. [repository/PlaylistSongRepository.java](#c4-repositoryplaylistsongrepositoryjava)
- C5. [DTO request](#c5-dto-request)
- C6. [DTO response](#c6-dto-response)
- C7. [mapper/PlaylistMapper.java](#c7-mapperplaylistmapperjava)
- C8. [PlaylistService — khai báo và hàm phụ trợ](#c8-playlistservice--khai-báo-và-hàm-phụ-trợ)
- C9. [createPlaylist — tạo playlist](#c9-createplaylist--tạo-playlist)
- C10. [Xem danh sách và chi tiết](#c10-xem-danh-sách-và-chi-tiết)
- C11. [Sửa thông tin, ảnh bìa](#c11-sửa-thông-tin-ảnh-bìa)
- C12. [Thêm và bỏ bài](#c12-thêm-và-bỏ-bài)
- C13. [deletePlaylist — xóa playlist](#c13-deleteplaylist--xóa-playlist)
- C14. [controller/PlaylistController.java](#c14-controllerplaylistcontrollerjava)
- C15. [Theo dấu: tạo → thêm bài → bài bị ẩn → xem lại → xóa](#c15-theo-dấu-tạo--thêm-bài--bài-bị-ẩn--xem-lại--xóa)
- C16. [Ví dụ luyện tập: tự thêm 1 API mới](#c16-ví-dụ-luyện-tập-tự-thêm-1-api-mới)
- C17. [Bài tập tự kiểm tra (có đáp án)](#c17-bài-tập-tự-kiểm-tra-có-đáp-án)

**[Phần D. Tóm tắt frontend, test, vận hành và phụ lục](#phần-d--frontend-test-vận-hành-và-phụ-lục)**

- 11. [Tóm tắt cho frontend (web và mobile)](#11-tóm-tắt-cho-frontend-web-và-mobile)
- 12. [Hướng dẫn test bằng Postman](#12-hướng-dẫn-test-bằng-postman)
- 13. [Bảo mật và phân quyền](#13-bảo-mật-và-phân-quyền)
- 14. [Xử lý đồng thời (nhiều request cùng lúc)](#14-xử-lý-đồng-thời-nhiều-request-cùng-lúc)
- 15. [Cấu hình, deploy và database](#15-cấu-hình-deploy-và-database)
- 16. [Giới hạn đã biết và hướng phát triển](#16-giới-hạn-đã-biết-và-hướng-phát-triển)
- 17. [Câu hỏi thường gặp](#17-câu-hỏi-thường-gặp)
- 18. [Phụ lục](#18-phụ-lục)

---

## 0. CÓ GÌ MỚI TRONG BẢN CẬP NHẬT NÀY

### 0.1. Bản 01/12/2026 (bản này)

Bản này viết lại cho cả người chưa biết gì về công nghệ và 2 bạn làm frontend, theo cùng khuôn với `docs/user.md` và `docs/song.md`.

Code module Playlist không thay đổi. Mọi nội dung cũ đã được đối chiếu lại với code trên `main`.

Bốn phần mới:

| Phần mới | Dành cho | Nội dung |
|---|---|---|
| Phần N: Nhập môn | Người chưa từng học lập trình | Module Playlist trong 5 phút (không dùng thuật ngữ), 1 playlist gồm những gì và cất ở đâu, vì sao bài bị ẩn tự biến mất rồi tự hiện lại, SQL thực hành với dữ liệu playlist, theo tính năng "Thêm bài vào playlist" xuyên qua 4 file code, tự bấm thử, từ điển "đời thường ↔ kỹ thuật" |
| Phần E: Từ điển API | Frontend web, mobile, tester | Mỗi API trong 10 API có 1 "thẻ" riêng: gửi gì, nhận gì, lỗi có thể gặp kèm đúng câu message, frontend nên làm gì với từng lỗi, server làm gì bên trong, lệnh `curl` để thử |
| Phần W: Hướng dẫn frontend web | Bạn làm web React | File gọi API viết sẵn đủ 10 hàm, danh sách "Playlist của tôi" dùng chung, hộp tạo playlist có chọn bài, trang chi tiết, sửa / đổi ảnh / xóa, menu "Thêm vào playlist", trang cá nhân, trình phát có hàng chờ để phát cả playlist, bảng dịch toàn bộ message lỗi sang tiếng Việt, lỗi hay gặp, checklist |
| Phần M: Hướng dẫn mobile app | Bạn làm React Native | Chọn ảnh bìa và đổi sang JPG (tránh ảnh HEIC của iPhone), màn tạo playlist, màn chi tiết bằng `FlatList`, bảng "Thêm vào playlist" trượt từ dưới lên, hàng chờ phát cho `expo-audio` |

Các thay đổi khác:

| Ở đâu | Thay đổi |
|---|---|
| Mục 11 | Rút gọn thành "tóm tắt cho frontend". Phần chi tiết chuyển sang Phần W và M |
| Mục 17 | Thêm câu hỏi thường gặp của frontend |
| Mục 18.4 | Đổi tên tài liệu liên quan theo đúng tên file trong repo: `docs/user.md`, `docs/song.md`. Bỏ `GENRE_FRONTEND.md` (đã gộp vào `docs/song.md`) |
| Mục 18.6, 18.7 (mới) | Kiểu dữ liệu TypeScript của mọi response (chuyển từ mục 11.2 cũ); bảng tra từ chức năng ra API, nghiệp vụ, code |
| Cách trình bày | Sơ đồ vẽ bằng ký tự được thay bằng bảng và danh sách. Bớt chữ đậm và ký hiệu. Nhãn "mới" chỉ còn ở mục 0 này |

### 0.2. Bản 10/11/2026

Code không thay đổi, bản này bổ sung phần giải thích cho người chưa học Spring Boot:

| # | Bổ sung | Ở đâu |
|---|---|---|
| 1 | Phần A: 8 kiến thức nền riêng của module (bảng nối có cột thêm, ràng buộc duy nhất nhiều cột, `JOIN FETCH`, dùng lại điều kiện truy vấn, xóa hàng loạt và `flush()`, 403 từ Service, `Boolean` và tên trường `is...`, Service trả DTO) | A1 → A8 |
| 2 | Phần C: đọc code cả 12 file của module | C0 → C14 |
| 3 | Theo dấu 1 playlist từ lúc tạo → thêm bài → bài bị ẩn → người khác thử sửa → xóa, kèm câu SQL từng bước | C15 |
| 4 | Bài luyện tập tự thêm API bật / tắt công khai, 14 câu hỏi tự kiểm tra có đáp án | C16, C17 |
| 5 | Chạy thử trên máy cá nhân, bản đồ "file → mục giải thích" | 15.4, 18.5 |

### 0.3. Bản 08/11/2026

Bản đầu tiên của module Playlist: 10 API, 2 bảng `playlists`, `playlist_songs`, giới hạn 50 playlist / 200 bài, ảnh bìa riêng hoặc ảnh bài đầu tiên, bài bị ẩn tự biến mất khỏi playlist.

---

## 1. CÁCH ĐỌC TÀI LIỆU NÀY

### 1.1. Tài liệu gồm những phần nào?

| Phần | Trả lời câu hỏi | Ai cần đọc | Độ khó |
|---|---|---|---|
| N (N1 → N6) | "Playlist là gì? Cất ở đâu? Vì sao bài bị ẩn lại biến mất?" | Người chưa biết gì về công nghệ | Rất dễ |
| A (A1 → A8) | "`JOIN FETCH`, `@UniqueConstraint`, `flush()`... là gì?" | Người chưa học Spring Boot (đọc Phần A của `docs/user.md`, `docs/song.md` trước) | Trung bình |
| B (mục 2 → 10) | "Module Playlist làm gì, theo luật nào, API và JSON ra sao?" | Mọi người | Trung bình, không cần đọc code |
| E (E0 → E11) | "API này gửi gì, nhận gì, lỗi gì?" | Frontend web, mobile, tester | Tra cứu |
| W (W1 → W8) | "Làm web React cho module Playlist thế nào?" | Bạn làm web | Trung bình |
| M (M1 → M10) | "Làm app React Native cho module Playlist thế nào?" | Bạn làm mobile | Trung bình |
| C (C0 → C17) | "Code viết ra sao, từng dòng nghĩa là gì?" | Người đọc / sửa code backend | Khó nhất |
| D (mục 11 → 18) | "Test thế nào, bảo mật, vận hành, tra cứu nhanh" | Tra cứu khi cần | Tra cứu |

### 1.2. Bạn là ai? Đọc theo lộ trình nào?

| Bạn là | Đọc theo thứ tự | Có thể bỏ qua |
|---|---|---|
| Chưa biết gì về công nghệ, chỉ cần hiểu dự án (ví dụ để thuyết trình, viết báo cáo) | `docs/user.md` N1 → N3 → Phần N của tài liệu này → 2 → 3 → 7 | Phần A, C, E, W, M |
| Chưa biết gì, nhưng muốn đọc được code | Phần N và Phần A của `docs/user.md` → Phần A của `docs/song.md` → Phần N → A1 → A8 → 2 → 10 → C0 → C17 → 15.4 (tự chạy) | Phần W, M |
| Bạn làm frontend web | N1 → 2 → 4 → 7 → E0 → cả Phần W → mở Phần E tra từng API khi làm từng màn hình | Phần C, mục 5, 6, 14, 15 |
| Bạn làm frontend mobile | Như bạn làm web, nhưng đọc cả Phần M. Vẫn đọc W5 (bảng dịch lỗi) và W6 (luồng từng màn hình), vì 2 bên dùng chung | Phần C, mục 5, 6, 14, 15 |
| Tester | 2 → 4 → 7 → 8 → 10 → Phần E → 12 → C17 | Phần C (trừ C17), W, M |
| Backend sắp sửa code | Đọc hết, đặc biệt mục 5, 6, 7, 13, 14, 16 và Phần C | Không bỏ phần nào |

### 1.3. Ký hiệu dùng trong tài liệu

| Ký hiệu | Nghĩa |
|---|---|
| `chữ như thế này` | Tên trong code: class, method, cột database, tên trường JSON. Phải viết đúng từng chữ, đúng hoa thường |
| 400 `Playlist does not exist` | Server trả mã HTTP 400 kèm nội dung `{ "message": "Playlist does not exist" }` |
| "Người dùng" | Bất kỳ ai đã đăng nhập: `USER`, `ARTIST` hay `ADMIN` đều tạo và nghe playlist được |
| "Chủ playlist" | Người đã tạo playlist đó |
| "Bài đang phát hành" | Bài người nghe đang nghe được: đã duyệt, đã tới giờ phát hành, nghệ sĩ hát chính còn hoạt động (mục 3.2, 7.3) |
| `{playlistId}` trong đường dẫn | Chỗ trống, điền số thật vào. Ví dụ `/api/playlists/{playlistId}` thành `/api/playlists/3` |
| `docs/song.md` C13 | Mục C13 của tài liệu module Song. Viết "C13" không kèm tên file là mục của tài liệu này |
| Khung có chữ "Cẩn thận" hoặc "Lưu ý" ở đầu | Chỗ dễ sai, đọc kỹ |

Base URL server: `http://157.66.100.87:8080`. Mọi API của module Playlist đều cần header `Authorization: Bearer <token>`.

### 1.4. Mẹo đọc

- Module Playlist nhỏ (12 file), là module dễ đọc trọn vẹn nhất để luyện đọc code.
- Đọc Phần C thì mở file thật trong IntelliJ bên cạnh (giữ `Ctrl` rồi bấm vào tên class / method để nhảy tới).
- Tự đi hết 1 vòng "tạo playlist → thêm bài → nghệ sĩ ẩn bài → mở lại playlist" trên máy (15.4), vừa làm vừa mở MySQL xem dữ liệu đổi, là cách hiểu nhanh nhất.
- Bạn làm frontend: mỗi khi làm 1 màn hình, mở thẻ API tương ứng trong Phần E, xử lý đủ các dòng trong bảng "Lỗi riêng" của thẻ và các lỗi chung ở E0.5.

---

## PHẦN N — NHẬP MÔN MODULE PLAYLIST CHO NGƯỜI CHƯA BIẾT GÌ VỀ CÔNG NGHỆ

Phần này viết cho người chưa từng học lập trình. Đọc xong sẽ hiểu module Playlist làm gì, 1 playlist được cất ở đâu, vì sao bài bị ẩn lại tự biến mất khỏi playlist, và tự bấm thử được.

Những kiến thức chung cho mọi module đã có ở **Phần N của `docs/user.md`** và **Phần N của `docs/song.md`**, không nhắc lại ở đây:

| Muốn hiểu | Đọc ở |
|---|---|
| Máy tính nói chuyện với nhau qua mạng thế nào, frontend và backend là gì | `docs/user.md` N2 |
| Dữ liệu được cất ở đâu (MySQL, Redis) | `docs/user.md` N3 |
| SQL từ con số 0 | `docs/user.md` N4 |
| Java từ con số 0 | `docs/user.md` N5 |
| 1 bài hát gồm những gì, khi nào người nghe thấy 1 bài | `docs/song.md` N2 |
| Nghe 1 bài nhạc qua mạng diễn ra thế nào | `docs/song.md` N3 |

Thời gian đọc từng mục:

| Mục | Nội dung | Thời gian đọc |
|---|---|---|
| N1 | Module Playlist trong 5 phút, không dùng thuật ngữ | 5 phút |
| N2 | Một playlist gồm những gì, cất ở đâu | 10 phút |
| N3 | SQL thực hành với dữ liệu playlist (có bài tập) | 15 phút |
| N4 | Theo tính năng "Thêm bài vào playlist" đi xuyên qua 4 file code | 15 phút |
| N5 | Tự bấm thử: tạo playlist, thêm bài, xem, xóa | 15 phút |
| N6 | Từ điển "đời thường ↔ kỹ thuật" của module Playlist | Tra cứu |

---

### N1. Module Playlist trong 5 phút

#### N1.1. Module Playlist làm gì?

Module Playlist cho mỗi người tự gom các bài hát mình thích thành danh sách riêng, đặt tên, chọn ảnh bìa, rồi để riêng cho mình hoặc công khai cho người khác xem và nghe.

Hãy tưởng tượng mỗi người có 1 chồng đĩa nhạc tự ghép (như thời băng cát-xét "tự thu"):

| Ngoài đời (đĩa tự ghép) | Trong MySpotify | Tên kỹ thuật |
|---|---|---|
| 1 chiếc đĩa tự ghép, có tên viết tay trên vỏ | 1 playlist | `playlists` (1 dòng) |
| Chủ của chiếc đĩa | Người tạo playlist | `owner`, `ownerId` |
| Danh sách bài ghi sau vỏ đĩa, theo thứ tự | Các bài trong playlist | `playlist_songs`, `songs` |
| Tấm ảnh dán ngoài vỏ | Ảnh bìa riêng | `coverUrl`, `hasCustomCover` |
| Không dán ảnh thì nhìn thấy ảnh của bài đầu tiên | Ảnh bìa dự phòng | Ảnh của bài đầu tiên |
| Đĩa để trong ngăn kéo riêng / đĩa bày ở kệ cho bạn bè mượn nghe | Riêng tư / công khai | `isPublic` |
| Hãng thu hồi 1 bài: bài đó tạm không nghe được, nhưng tên vẫn còn ghi sau vỏ | Bài bị ẩn tự biến mất khỏi playlist, hiện lại thì về đúng chỗ cũ | "Bài đang phát hành" (mục 7.3) |
| Mỗi người có tối đa 50 đĩa, mỗi đĩa tối đa 200 bài | Giới hạn | `MAX_PLAYLISTS_PER_USER`, `MAX_SONGS_PER_PLAYLIST` |

#### N1.2. Ai làm được gì?

| Ai | Làm được gì trong module Playlist |
|---|---|
| Chủ playlist (bất kỳ ai đã đăng nhập: người nghe, nghệ sĩ, quản trị viên) | Tạo, xem, sửa tên / mô tả / công khai, đổi / gỡ ảnh bìa, thêm / bỏ bài, xóa playlist của mình |
| Người khác (đã đăng nhập) | Xem danh sách playlist công khai của 1 người, mở và nghe playlist công khai |
| Khách chưa đăng nhập | Không làm được gì |

Quản trị viên không có quyền gì thêm với playlist của người khác: cũng chỉ là "người khác".

#### N1.3. 10 chức năng, chia 3 nhóm

| Nhóm | Số chức năng | Các chức năng |
|---|---|---|
| Tạo và xem | 4 | Tạo playlist · Playlist của tôi · Playlist công khai của 1 người · Xem chi tiết 1 playlist |
| Sửa (chỉ chủ) | 5 | Sửa tên, mô tả, công khai · Đổi ảnh bìa · Gỡ ảnh bìa · Thêm 1 bài · Bỏ 1 bài |
| Xóa (chỉ chủ) | 1 | Xóa playlist |

Mỗi chức năng là 1 API. Chi tiết từng API: Phần E (thẻ E1 → E10).

#### N1.4. Những việc module Playlist không làm

| Việc | Ai làm |
|---|---|
| Đăng ký, đăng nhập, khóa tài khoản | Module User (`docs/user.md`) |
| Đăng bài, duyệt bài, ẩn bài, tìm kiếm bài, ghi lượt nghe | Module Song (`docs/song.md`) |
| Phát ra tiếng nhạc, phát lần lượt các bài trong playlist | Trình phát của frontend (W6.8, M8). Backend chỉ trả danh sách bài đúng thứ tự |
| Đổi thứ tự bài (kéo thả), theo dõi / lưu playlist của người khác, chia sẻ bằng đường link | Chưa có (mục 16) |

---

### N2. Một playlist gồm những gì? Cất ở đâu?

#### N2.1. Các phần của 1 playlist

| Phần | Bắt buộc? | Cất ở đâu | Ghi chú |
|---|---|---|---|
| Tên | Có, 1–100 ký tự | MySQL, bảng `playlists` | Được trùng tên với playlist khác |
| Mô tả | Không, tối đa 300 ký tự | MySQL, bảng `playlists` | |
| Công khai hay riêng tư | Có, mặc định riêng tư | MySQL, bảng `playlists` | |
| Chủ playlist | Có | MySQL, bảng `playlists` (cột `user_id`) | Không đổi được |
| Ảnh bìa riêng | Không | File ảnh trên ổ đĩa máy chủ, MySQL chỉ cất đường dẫn | JPG, PNG, WEBP, tối đa 2MB |
| Danh sách bài | Có ít nhất 1 bài lúc tạo | MySQL, bảng `playlist_songs` | Sau đó bỏ hết bài vẫn được |
| Thời điểm tạo, lần sửa gần nhất | Tự có | MySQL, bảng `playlists` | |

#### N2.2. Vì sao cần tới 2 bảng?

Bảng `playlists` mỗi dòng là 1 playlist:

| `id` | `user_id` | `name` | `is_public` | `cover_url` |
|---|---|---|---|---|
| 3 | 21 (Lan) | Chill buổi tối | 1 | `/uploads/playlists/7c1e....jpg` |
| 4 | 21 (Lan) | Nhạc chạy bộ | 0 | `NULL` |

Bảng `playlist_songs` mỗi dòng là "1 bài nằm trong 1 playlist":

| `id` | `playlist_id` | `song_id` | `added_at` |
|---|---|---|---|
| 10 | 3 | 15 (Chiều Mưa) | 2026-10-27 22:30:00 |
| 11 | 3 | 22 (Phố Đêm) | 2026-10-27 22:30:00 |
| 12 | 3 | 9 (Mưa Tháng Sáu) | 2026-10-28 08:15:00 |
| 13 | 4 | 15 (Chiều Mưa) | 2026-10-28 07:10:00 |

Vì sao không ghi danh sách bài ngay trong bảng `playlists`, kiểu cột `songs = "15,22,9"`?

- 1 playlist có nhiều bài, 1 bài cũng nằm trong nhiều playlist (bài 15 nằm trong cả playlist 3 lẫn 4). Kiểu quan hệ "nhiều – nhiều" này luôn cần 1 bảng ở giữa.
- Mỗi dòng ở giữa còn cần ghi lúc nào bài được thêm (`added_at`) để xếp thứ tự và hiện cột "Ngày thêm".
- Tìm "bài 15 nằm trong những playlist nào" chỉ cần `WHERE song_id = 15`, không phải cắt chuỗi.

Không có cột "ảnh bìa dự phòng": ảnh của bài đầu tiên được tính lại mỗi lần trả kết quả, nên khi bài đầu bị bỏ hoặc bị ẩn thì ảnh tự đổi theo.

#### N2.3. Bài bị ẩn thì sao?

Lan có playlist gồm A, B, C (theo thứ tự thêm). Dòng trong `playlist_songs` không bao giờ tự bị xóa. Mỗi lần mở playlist, server chỉ lấy những bài **đang phát hành** (đã duyệt, đã tới giờ, nghệ sĩ còn hoạt động: `docs/song.md` N2.3):

| Chuyện gì xảy ra | Lan thấy |
|---|---|
| Bình thường | A, B, C |
| Nghệ sĩ của B tạm ẩn bài | A, C |
| Nghệ sĩ hiện lại B | A, B, C (B về đúng chỗ cũ) |
| Quản trị viên khóa nghệ sĩ của A | B, C. Ảnh bìa dự phòng đổi sang ảnh của B |
| Quản trị viên mở khóa | A, B, C |

Bài đang bị ẩn vẫn "chiếm chỗ": giới hạn 200 bài đếm cả nó (mục 7.1).

---

### N3. SQL thực hành với dữ liệu playlist

Mục này giả sử bạn đã đọc `docs/user.md` N4 (SQL từ con số 0): biết `SELECT`, `WHERE`, `ORDER BY`, `LIMIT`, `COUNT`, `GROUP BY`, `JOIN`.

> **Cẩn thận:** Chỉ chạy các câu dưới trên database ở máy của bạn (`docs/user.md` mục 21.7). Database trên máy chủ thật chứa dữ liệu thật của mọi người. Các câu ở mục này chỉ đọc (`SELECT`), không sửa gì.

#### N3.1. Các bảng liên quan

| Bảng | 1 dòng là | Cột quan trọng |
|---|---|---|
| `playlists` | 1 playlist | `id`, `user_id`, `name`, `description`, `is_public`, `cover_url`, `created_at`, `updated_at` |
| `playlist_songs` | 1 bài nằm trong 1 playlist | `id`, `playlist_id`, `song_id`, `added_at` |
| `songs` (của module Song) | 1 bài hát | `id`, `title`, `status`, `release_at`, `artist_id`, `cover_url` |
| `users` (của module User) | 1 tài khoản | `id`, `username`, `account_status`, `role` |

Đủ các cột và ý nghĩa: mục 6.

#### N3.2. 7 câu SQL hữu ích

**Câu 1.** Mọi playlist của tài khoản 21, mới tạo trước (giống E2):

```sql
SELECT id, name, is_public, cover_url, created_at
FROM playlists
WHERE user_id = 21
ORDER BY created_at DESC, id DESC;
```

**Câu 2.** Các bài trong playlist 3, đúng thứ tự (kể cả bài đang bị ẩn):

```sql
SELECT ps.song_id, s.title, s.status, ps.added_at
FROM playlist_songs ps
JOIN songs s ON s.id = ps.song_id
WHERE ps.playlist_id = 3
ORDER BY ps.added_at, ps.id;
```

**Câu 3.** Chỉ các bài đang phát hành của playlist 3 (đúng những bài người dùng nhìn thấy):

```sql
SELECT s.id, s.title
FROM playlist_songs ps
JOIN songs s ON s.id = ps.song_id
JOIN users a ON a.id = s.artist_id
WHERE ps.playlist_id = 3
  AND s.status = 'APPROVED'
  AND s.release_at <= NOW()
  AND a.account_status = 'ACTIVE'
  AND a.role = 'ARTIST'
ORDER BY ps.added_at, ps.id;
```

Đọc: "từ bảng bài-trong-playlist, nối với bảng bài hát, nối tiếp với bảng tài khoản theo nghệ sĩ hát chính; chỉ lấy dòng của playlist 3, bài đã duyệt, đã tới giờ, nghệ sĩ còn hoạt động và còn là nghệ sĩ; xếp theo lúc thêm".

**Câu 4.** Mỗi playlist của tài khoản 21 có bao nhiêu dòng (kể cả bài bị ẩn, đây là số dùng cho giới hạn 200):

```sql
SELECT p.id, p.name, COUNT(ps.id) AS so_dong
FROM playlists p
LEFT JOIN playlist_songs ps ON ps.playlist_id = p.id
WHERE p.user_id = 21
GROUP BY p.id, p.name;
```

`LEFT JOIN` giữ lại cả playlist chưa có bài nào (đếm ra 0).

**Câu 5.** Các playlist công khai của tài khoản 21 mà người khác thấy được (giống E3):

```sql
SELECT p.id, p.name
FROM playlists p
JOIN users u ON u.id = p.user_id
WHERE p.user_id = 21
  AND p.is_public = 1
  AND u.account_status = 'ACTIVE'
ORDER BY p.created_at DESC, p.id DESC;
```

**Câu 6.** Bài 15 đang nằm trong những playlist nào:

```sql
SELECT p.id, p.name, p.user_id
FROM playlist_songs ps
JOIN playlists p ON p.id = ps.playlist_id
WHERE ps.song_id = 15;
```

**Câu 7.** 5 bài được thêm vào playlist nhiều nhất:

```sql
SELECT s.title, COUNT(*) AS so_playlist
FROM playlist_songs ps
JOIN songs s ON s.id = ps.song_id
GROUP BY s.id, s.title
ORDER BY so_playlist DESC
LIMIT 5;
```

#### N3.3. Bài tập (có đáp án)

1. Viết câu đếm xem tài khoản 21 có bao nhiêu playlist (con số dùng cho giới hạn 50).
2. Viết câu lấy các playlist không có ảnh bìa riêng.
3. Thử chạy `INSERT INTO playlist_songs (playlist_id, song_id, added_at) VALUES (3, 15, NOW());` khi bài 15 đã nằm trong playlist 3. MySQL báo gì, vì sao?
4. Câu 2 và câu 3 ở N3.2 cho ra số bài khác nhau. Khi nào?
5. Vì sao bảng `playlists` dùng `user_id` chứ không ghi thẳng `username` của chủ playlist?

**Đáp án**

1. Câu 1:

   ```sql
   SELECT COUNT(*) FROM playlists WHERE user_id = 21;
   ```

2. Câu 2:

   ```sql
   SELECT id, name FROM playlists WHERE cover_url IS NULL;
   ```

   Lưu ý: viết `IS NULL`, không viết `= NULL` (luôn ra 0 dòng).

3. MySQL báo lỗi trùng, dạng `Duplicate entry '3-15' for key ...uk_playlist_songs_playlist_song`. Bảng có ràng buộc "cặp (`playlist_id`, `song_id`) không được trùng" (mục 6.2), nên 1 bài chỉ nằm 1 lần trong 1 playlist. Đây chính là lớp chặn cuối cùng khi bấm "Thêm" 2 lần đúng cùng lúc (mục 14).
4. Khi playlist có bài đang bị ẩn, bị gỡ, chưa tới giờ, hoặc nghệ sĩ bị khóa: câu 2 vẫn liệt kê, câu 3 thì không.
5. Để thông tin tài khoản chỉ nằm ở 1 chỗ. Tên lấy ra lúc hiển thị bằng cách nối bảng `users`. Đổi thông tin tài khoản thì mọi playlist tự đổi theo, không phải sửa từng dòng.

---

### N4. Theo tính năng "Thêm bài vào playlist" đi xuyên qua 4 file code

Mục này giả sử bạn đã đọc `docs/user.md` N5 (Java từ con số 0) và `docs/song.md` N5 (theo tính năng "Ghi nhận lượt nghe").

Lan bấm "Thêm vào playlist" ở bài 9, chọn playlist 3. App gửi `POST /api/playlists/3/songs/9` kèm token. Yêu cầu đi lần lượt qua:

| Thứ tự | File | Ví như | Làm gì |
|---|---|---|---|
| 1 | `controller/PlaylistController.java` | Lễ tân | Nhận yêu cầu, lấy số 3 và số 9 trên đường dẫn, hỏi "ai đang gọi?", chuyển cho người xử lý |
| 2 | `service/PlaylistService.java` | Người xử lý | Kiểm tra từng luật: đúng chủ, bài còn phát hành, chưa có, chưa đủ 200 |
| 3 | `repository/PlaylistSongRepository.java` | Thủ kho | Trả lời "đã có chưa?", "có bao nhiêu dòng?", cất dòng mới |
| 4 | `entity/PlaylistSong.java` | Mẫu phiếu | Hình dạng của 1 dòng trong bảng `playlist_songs` |

#### File 1: `controller/PlaylistController.java`, lễ tân

```java
@PostMapping("/{playlistId}/songs/{songId}")
public ResponseEntity<PlaylistDetailResponse> addSong(Authentication authentication,
                                                      @PathVariable Long playlistId,
                                                      @PathVariable Long songId) {
    return ResponseEntity.ok(playlistService.addSong(me(authentication), playlistId, songId));
}
```

| Dòng | Nghĩa |
|---|---|
| `@PostMapping("/{playlistId}/songs/{songId}")` | "Tôi nhận các yêu cầu `POST` tới `/api/playlists/<số>/songs/<số>`" (phần `/api/playlists` ghi ở đầu class) |
| `Authentication authentication` | Thông tin người đang gọi, do bộ kiểm tra token điền sẵn |
| `@PathVariable Long playlistId`, `songId` | Lấy 2 con số trên đường dẫn (3 và 9). Không phải số thì Spring báo `Invalid parameter: ...` |
| `me(authentication)` | Hàm nhỏ trong cùng file: từ email trong token tìm ra id của Lan (21). Không bao giờ hỏi frontend "bạn là ai" |
| `ResponseEntity.ok(...)` | Trả mã 200 kèm chi tiết playlist mới |

#### File 2: `service/PlaylistService.java`, người xử lý

```java
@Transactional
public PlaylistDetailResponse addSong(Long ownerId, Long playlistId, Long songId) {
    Playlist playlist = getOwnedPlaylist(ownerId, playlistId);
    Song song = songRepository.findPublishedById(songId, LocalDateTime.now())
            .orElseThrow(() -> new IllegalArgumentException("Song does not exist"));
    if (playlistSongRepository.existsByPlaylistIdAndSongId(playlistId, songId)) {
        throw new IllegalArgumentException("Song is already in this playlist");
    }
    if (playlistSongRepository.countByPlaylistId(playlistId) >= MAX_SONGS_PER_PLAYLIST) {
        throw new IllegalArgumentException(
                "Maximum " + MAX_SONGS_PER_PLAYLIST + " songs per playlist");
    }
    playlistSongRepository.save(new PlaylistSong(playlist, song));
    playlist.markUpdated();
    playlistRepository.save(playlist);
    return buildDetail(playlist, ownerId);
}
```

Đọc thành tiếng Việt:

1. `@Transactional`: "cả hàm là 1 khối: hoặc mọi thứ được lưu, hoặc không gì được lưu".
2. `getOwnedPlaylist(...)`: tìm playlist 3. Không có thì báo `Playlist does not exist`. Có mà chủ không phải Lan thì báo "không có quyền" (403).
3. `findPublishedById(...)`: tìm bài 9 trong các bài đang phát hành. Không thấy thì báo `Song does not exist`. `.orElseThrow(...)` nghĩa là "không tìm thấy thì ném lỗi này ra".
4. `existsByPlaylistIdAndSongId(...)`: hỏi thủ kho "playlist 3 đã có bài 9 chưa?". Có rồi thì báo lỗi.
5. `countByPlaylistId(...) >= MAX_SONGS_PER_PLAYLIST`: playlist đã có từ 200 dòng trở lên thì báo lỗi.
6. `save(new PlaylistSong(playlist, song))`: điền 1 phiếu mới "bài 9 nằm trong playlist 3" và nhờ thủ kho cất.
7. `markUpdated()` rồi `save(playlist)`: ghi lại "playlist vừa được sửa lúc này".
8. `buildDetail(...)`: đọc lại danh sách bài đang phát hành, gói thành chi tiết playlist để trả về.

`throw new IllegalArgumentException("...")` là "dừng ngay và báo lỗi". Một file khác (`GlobalExceptionHandler`) bắt lỗi đó và trả cho app mã 400 kèm `{ "message": "..." }`.

#### File 3: `repository/PlaylistSongRepository.java`, thủ kho

```java
boolean existsByPlaylistIdAndSongId(Long playlistId, Long songId);
long countByPlaylistId(Long playlistId);
```

Không có dòng code nào viết cách tìm. Spring đọc tên hàm rồi tự viết câu SQL:

| Tên hàm | Spring hiểu là |
|---|---|
| `existsBy` + `PlaylistId` + `And` + `SongId` | "Có dòng nào mà `playlist_id = ?` và `song_id = ?` không?" |
| `countBy` + `PlaylistId` | "Đếm số dòng có `playlist_id = ?`" |

Hàm `save` dùng ở File 2 thì có sẵn, không phải viết.

#### File 4: `entity/PlaylistSong.java`, mẫu phiếu

```java
@Entity
@Table(
        name = "playlist_songs",
        uniqueConstraints = {
                @UniqueConstraint(name = "uk_playlist_songs_playlist_song", columnNames = {"playlist_id", "song_id"})
        }
)
public class PlaylistSong {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "playlist_id", nullable = false)
    private Playlist playlist;
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "song_id", nullable = false)
    private Song song;
    @Column(name = "added_at", nullable = false, updatable = false)
    private LocalDateTime addedAt;
    @PrePersist
    protected void onCreate() {
        addedAt = LocalDateTime.now();
    }
```

| Dòng | Nghĩa |
|---|---|
| `@Entity`, `@Table(name = "playlist_songs", ...)` | "Class này ứng với bảng `playlist_songs`" |
| `@UniqueConstraint(... {"playlist_id", "song_id"})` | "Cặp playlist – bài không được trùng" (bài tập 3 ở N3.3) |
| `@ManyToOne ... private Playlist playlist` | Mỗi phiếu thuộc về 1 playlist. Trong database chỉ cất số `playlist_id` |
| `@ManyToOne ... private Song song` | Mỗi phiếu trỏ tới 1 bài hát (`song_id`) |
| `@PrePersist ... addedAt = LocalDateTime.now()` | "Ngay trước khi cất phiếu mới, tự ghi giờ hiện tại". Nhờ vậy bài thêm sau luôn đứng sau |

Quy luật rút ra: tính năng nào cũng đi theo đúng đường lễ tân (Controller) → người xử lý (Service) → thủ kho (Repository), với Entity là "mẫu phiếu" của 1 bảng. Muốn tìm luật nghiệp vụ, mở Service. Giải thích kỹ từng file: Phần C (C2, C4, C12, C14).

---

### N5. Tự bấm thử: tạo playlist, thêm bài, xem, xóa

Trang Swagger (`http://157.66.100.87:8080/swagger-ui.html`) không thử được module Playlist, vì chưa có chỗ dán token. Dùng Postman (cách cài và các bước cơ bản: `docs/user.md` N7.2).

1. **Đăng nhập.** Method `POST`, địa chỉ `http://157.66.100.87:8080/api/auth/login`, tab Body → raw → JSON:
   ```json
   { "email": "<email của bạn>", "password": "<mật khẩu>" }
   ```
   Bấm Send, copy chuỗi `token` trong kết quả.
2. **Dán token.** Ở mọi request tiếp theo: tab Authorization → Auth Type chọn Bearer Token → dán token.
3. **Lấy vài id bài hát.** Method `GET`, địa chỉ `http://157.66.100.87:8080/api/songs?page=0&size=5`. Ghi lại `id` của 2–3 bài trong `content`.
4. **Tạo playlist.** Method `POST`, địa chỉ `http://157.66.100.87:8080/api/playlists`, tab Body → **form-data** (không phải raw), thêm các dòng (cột Key, cột Value, kiểu Text):
   - `name` = `Thử Playlist`
   - `songIds` = id bài thứ nhất
   - `songIds` = id bài thứ hai (gõ lại đúng chữ `songIds` ở 1 dòng mới)

   Bấm Send. Kết quả có `id` của playlist mới, `isPublic: false`, `songs` đúng thứ tự 2 bài vừa chọn. Ghi lại `id`.
5. **Thêm 1 bài.** Method `POST`, địa chỉ `http://157.66.100.87:8080/api/playlists/<id playlist>/songs/<id bài thứ ba>`. Bài mới nằm cuối `songs`. Bấm Send lần nữa: nhận lỗi `Song is already in this playlist`.
6. **Xem playlist của tôi.** Method `GET`, địa chỉ `http://157.66.100.87:8080/api/playlists/me`. Playlist vừa tạo đứng đầu.
7. **Xóa.** Method `DELETE`, địa chỉ `http://157.66.100.87:8080/api/playlists/<id playlist>`. Kết quả `Playlist deleted`. Gọi lại bước 6: playlist đã biến mất.

Kịch bản test đầy đủ (2 tài khoản, playlist riêng tư, lỗi 403, bài bị ẩn...): mục 12. Thẻ từng API kèm mọi lỗi: Phần E.

> **Cẩn thận:** Đây là máy chủ thật. Tạo thử xong thì xóa (bước 7), đừng để lại playlist rác. Đừng bấm Send hàng trăm lần liên tục: bạn sẽ bị chặn tạm (lỗi 429).

---

### N6. Từ điển "đời thường ↔ kỹ thuật" của module Playlist

| Từ kỹ thuật | Nghĩa đời thường |
|---|---|
| Playlist | Danh sách bài hát tự ghép |
| Chủ playlist (`owner`, `ownerId`, `ownerName`) | Người đã tạo playlist |
| `isPublic` (công khai / riêng tư) | Cho người khác xem hay không |
| `isOwner` | "Người đang xem có phải chủ không?" App dùng để hiện hay ẩn các nút sửa |
| `coverUrl` | Địa chỉ ảnh bìa trên máy chủ |
| `hasCustomCover` | Đang dùng ảnh tự tải lên (`true`) hay ảnh của bài đầu tiên (`false`) |
| `songCount` | Số bài nhìn thấy được trong playlist |
| `addedAt` | Lúc bài được thêm vào playlist |
| Bài đang phát hành | Bài người nghe đang nghe được: đã duyệt, đã tới giờ, nghệ sĩ còn hoạt động |
| Bảng trung gian (`playlist_songs`) | Bảng ở giữa ghi "bài nào nằm trong playlist nào" |
| form-data | Cách gửi kèm file, giống 1 bì thư nhiều ngăn: ngăn chữ (tên playlist), ngăn file (ảnh bìa) |
| 403 | "Tôi biết bạn là ai, nhưng bạn không được làm việc này" (sửa playlist của người khác) |
| Transaction (`@Transactional`) | Gom nhiều bước ghi thành 1 khối: hoặc xong hết, hoặc không gì cả |
| Ràng buộc duy nhất (UNIQUE) | Luật "không được trùng" do chính database canh |

---

## PHẦN A — KIẾN THỨC NỀN RIÊNG CHO MODULE PLAYLIST

Module Playlist nhỏ hơn module Song, và dùng lại gần như toàn bộ kiến thức đã giải thích ở 2 tài liệu kia:

| Kiến thức | Đọc ở |
|---|---|
| HTTP, JSON, form-data, bean, các tầng, JPA cơ bản, `@Transactional`, Redis, validation, xử lý lỗi, Spring Security, JWT | `docs/user.md` Phần A (A1 → A16) |
| Quan hệ giữa các bảng, tải lười (LAZY) và N+1, JPQL `@Query`, `@Modifying`, `@PrePersist`, upload file bằng `@ModelAttribute`, Builder | `docs/song.md` Phần A (A2 → A18) |

Phần A ở đây chỉ giải thích 8 điều mới mà module Playlist dùng.

Chưa từng học lập trình: đọc Phần N của `docs/user.md` và Phần N của tài liệu này trước.

---

### A1. Bảng nối có thêm thông tin: dùng 1 entity riêng thay vì `@ManyToMany`

Module Song nối bài hát với nghệ sĩ feat bằng `@ManyToMany` (`docs/song.md` A2.2). Bảng trung gian `song_featured_artists` chỉ có 2 cột (song_id, artist_id), Hibernate tự quản lý, không có class Java riêng.

Playlist cũng là quan hệ nhiều – nhiều (1 playlist nhiều bài, 1 bài nằm trong nhiều playlist), nhưng mỗi dòng nối cần thêm thông tin: bài được thêm lúc nào (`added_at`), dùng để sắp thứ tự bài. `@ManyToMany` không chứa được cột thêm này. Nên dự án tự tạo 1 entity cho bảng nối:

Bảng `playlists`:

| `id` | `name` |
|---|---|
| 3 | Nhạc chill |

Bảng nối `playlist_songs` (entity `PlaylistSong`), mỗi dòng có thêm cột `added_at`:

| `id` | `playlist_id` | `song_id` | `added_at` |
|---|---|---|---|
| 1 | 3 | 40 | 2026-11-10 21:00:00 |
| 2 | 3 | 12 | 2026-11-10 21:05:00 |

Bảng `songs`:

| `id` | `title` |
|---|---|
| 40 | Chiều Mưa |
| 12 | Hẹn Hò |

Thay cho 1 quan hệ nhiều – nhiều là 2 quan hệ nhiều – một: nhiều dòng `PlaylistSong` thuộc 1 `Playlist`; nhiều dòng `PlaylistSong` trỏ tới 1 `Song`.

| | `@ManyToMany` (feat của Song) | Entity riêng (`PlaylistSong`) |
|---|---|---|
| Bảng nối có cột thêm? | Không | Có (`added_at`, và `id` riêng) |
| Thêm 1 dòng nối | Gán lại cả tập `setFeaturedArtists(...)` rồi `save(song)` | `save(new PlaylistSong(playlist, song))` |
| Có repository riêng? | Không | Có (`PlaylistSongRepository`) |
| Phù hợp khi | Chỉ cần biết "ai nối với ai" | Mỗi lần nối có thêm dữ liệu riêng |

---

### A2. Ràng buộc duy nhất trên nhiều cột: `@UniqueConstraint`

`@Column(unique = true)` (`docs/user.md` A9.1) chỉ chặn trùng 1 cột. Ở đây cần: **cặp** (playlist, bài) không được trùng. Bài 40 được nằm trong playlist 3 và playlist 7, nhưng không được nằm 2 lần trong playlist 3.

```java
@Table(
        name = "playlist_songs",
        uniqueConstraints = {
                @UniqueConstraint(name = "uk_playlist_songs_playlist_song", columnNames = {"playlist_id", "song_id"})
        }
)
```

| playlist_id | song_id | Được không? |
|---|---|---|
| 3 | 40 | Được |
| 7 | 40 | Được (playlist khác) |
| 3 | 12 | Được (bài khác) |
| 3 | 40 | Không trùng cặp → MySQL từ chối → 409 `Data already exists` |

Service vẫn tự kiểm tra trước (`existsByPlaylistIdAndSongId`) để báo câu dễ hiểu hơn. Ràng buộc trong database là lưới an toàn cuối cùng khi 2 request trùng nhau xảy ra cùng 1 lúc (mục 14).

---

### A3. `JOIN FETCH`: đọc kèm dữ liệu liên quan trong cùng 1 câu SQL

`docs/song.md` A3 giải thích: quan hệ LAZY chỉ được tải khi chạm tới, mỗi lần chạm thêm 1 câu SQL (vấn đề N+1). Module Song chấp nhận điều này. Module Playlist chủ động tránh ở những chỗ biết chắc sẽ cần dữ liệu liên quan:

```java
@Query("SELECT p FROM Playlist p JOIN FETCH p.owner WHERE p.id = :playlistId")
Optional<Playlist> findWithOwnerById(@Param("playlistId") Long playlistId);
```

- `JOIN p.owner` thường: chỉ dùng bảng `users` để lọc, chủ playlist vẫn chưa được tải.
- `JOIN FETCH p.owner`: lọc và đổ luôn dữ liệu chủ playlist vào object `Playlist`. Code gọi `playlist.getOwner().getId()` ngay sau đó không phát sinh thêm câu SQL nào.

Không có `JOIN FETCH`: 2 câu SQL (câu thứ 2 chạy lúc gọi `getOwner().getUsername()`).

```sql
SELECT * FROM playlists WHERE id = 3;
SELECT * FROM users WHERE id = 7;
```

Có `JOIN FETCH`: chỉ 1 câu.

```sql
SELECT p.*, u.* FROM playlists p
JOIN users u ON u.id = p.user_id
WHERE p.id = 3;
```

Danh sách "playlist của tôi" có thể tới 50 playlist: không có `JOIN FETCH` thì đọc chủ của từng cái là 50 câu SQL phụ; có `JOIN FETCH` thì 0. Tương tự, `findPlayableSongs` dùng `JOIN FETCH ps.song` để lấy luôn các bài trong cùng câu với danh sách dòng nối.

---

### A4. Dùng lại điều kiện của repository khác, và truy vấn trả về 1 cột

#### A4.1. Dùng chung `PUBLISHED_CONDITION`

Playlist chỉ hiện bài đang phát hành. Điều kiện này đã được viết thành hằng số ở `SongRepository` (`docs/song.md` C5.1). Playlist dùng lại, không viết lại:

```java
@Query("SELECT ps FROM PlaylistSong ps JOIN FETCH ps.song s "
        + "WHERE ps.playlist.id = :playlistId AND " + SongRepository.PUBLISHED_CONDITION
        + " ORDER BY ps.addedAt ASC, ps.id ASC")
```

Điều kiện được viết với bí danh `s` cho bài hát, nên câu ở đây bắt buộc đặt bí danh bài là `s` (`JOIN FETCH ps.song s`). Luật phát hành đổi → playlist tự đổi theo, không ai phải nhớ sửa 2 nơi.

#### A4.2. Lấy đúng 1 cột, đúng 1 dòng

Ảnh bìa dự phòng của playlist = ảnh của bài đang phát hành đầu tiên. Không cần cả object `Song`, chỉ cần 1 chuỗi:

```java
@Query("SELECT s.coverUrl FROM PlaylistSong ps JOIN ps.song s WHERE ... ORDER BY ps.addedAt ASC, ps.id ASC")
List<String> findPlayableCoverUrls(@Param("playlistId") Long playlistId,
                                   @Param("now") LocalDateTime now,
                                   Pageable pageable);
```

- `SELECT s.coverUrl`: kết quả là danh sách chuỗi, không phải danh sách entity.
- Gọi với `PageRequest.of(0, 1)` → Spring thêm `LIMIT 1` → lấy đúng 1 dòng (mẹo "top N" ở `docs/song.md` A5.5).
- Truyền `Pageable` mà kiểu trả về là `List` (không phải `Page`) → Spring không chạy câu đếm tổng, đỡ 1 câu SQL.

---

### A5. Xóa hàng loạt và thứ tự xóa khi có khóa ngoại

Bảng `playlist_songs` có khóa ngoại trỏ tới `playlists`. MySQL không cho xóa 1 playlist khi vẫn còn dòng `playlist_songs` trỏ tới nó (lỗi khóa ngoại). Nên phải xóa con trước, cha sau:

```java
@Modifying
@Query("DELETE FROM PlaylistSong ps WHERE ps.playlist.id = :playlistId")
int deleteAllByPlaylistId(@Param("playlistId") Long playlistId);
```

- 1 câu `DELETE ... WHERE playlist_id = ?` xóa mọi dòng của playlist, thay vì đọc lên từng dòng rồi xóa từng cái (200 bài = 200 câu).
- `@Modifying`: câu thay đổi dữ liệu (`docs/song.md` A6).
- Không ghi `@Transactional` ở đây vì method gọi nó (`deletePlaylist`) đã có `@Transactional`.

#### `flush()`: "ghi xuống database ngay bây giờ"

Trong 1 transaction, Hibernate thường gom các thay đổi lại, đợi tới lúc commit (cuối method) mới gửi xuống MySQL. `flush()` bắt Hibernate gửi ngay.

```java
playlistSongRepository.deleteAllByPlaylistId(playlistId);   // xóa con
playlistRepository.delete(playlist);                        // xóa cha (Hibernate mới "ghi nhớ", chưa gửi)
playlistRepository.flush();                                 // gửi DELETE xuống MySQL ngay
fileStorageService.delete(coverUrl);                        // chỉ chạy nếu dòng trên không lỗi
```

Nếu MySQL từ chối câu `DELETE` (vì 1 lý do nào đó), lỗi xảy ra ngay ở `flush()`, trước khi xóa file ảnh. Không có `flush()` thì lỗi chỉ lộ ra lúc commit, sau khi ảnh đã bị xóa → playlist còn mà ảnh mất.

---

### A6. Báo lỗi 403 từ trong Service: `AccessDeniedException`

Ở module User và Song, 403 chỉ đến từ `@PreAuthorize` (sai role). Nhưng ở Playlist, mọi người dùng đã đăng nhập đều có quyền gọi API sửa playlist; vấn đề là "playlist này có phải của bạn không". Câu hỏi đó cần đọc database, chỉ Service mới trả lời được:

```java
if (!playlist.getOwner().getId().equals(ownerId)) {
    throw new AccessDeniedException("You are not the owner of this playlist");
}
```

- `AccessDeniedException` là loại lỗi có sẵn của Spring Security.
- `GlobalExceptionHandler` có handler riêng cho nó → 403 `You do not have permission to access this resource` (câu cố định của handler, không phải câu trong `throw`).

Vì sao 403 mà không phải 400? 403 nghĩa là "biết bạn là ai, nhưng bạn không được làm việc này", đúng nghĩa nhất với tình huống "sửa playlist của người khác". Bình thường frontend không hiện nút sửa khi `isOwner = false`, nên lỗi này chỉ xảy ra khi ai đó tự gọi API. (Khác với module Song: Artist gửi id bài của người khác thì nhận 400 `Song does not exist`, xem `docs/song.md` C13.1.)

---

### A7. `Boolean` khác `boolean`, và tên trường bắt đầu bằng `is`

#### A7.1. `Boolean` (object) và `boolean` (nguyên thủy)

| | `boolean` | `Boolean` |
|---|---|---|
| Giá trị | `true` / `false` | `true` / `false` / `null` |
| Dùng ở | Entity `Playlist.isPublic` (cột NOT NULL, luôn có giá trị) | DTO request (cần phân biệt "không gửi" với "gửi `false`") |

- `CreatePlaylistRequest.isPublic` là `Boolean` không có `@NotNull`: không gửi → `null` → Service hiểu là riêng tư.
- `UpdatePlaylistRequest.isPublic` là `Boolean` có `@NotNull`: sửa thì bắt buộc gửi rõ, tránh lỡ tay biến playlist công khai thành riêng tư.
- Đổi `Boolean` → quyết định: `Boolean.TRUE.equals(isPublic)` = "đúng là `true` thì `true`, còn lại (`false` hoặc `null`) đều `false`". An toàn với `null` (`docs/song.md` C11.2).

#### A7.2. Tên trường JSON / form-data do tên getter / setter quyết định

Jackson và Spring không nhìn tên field, mà nhìn tên method:

- `getIsPublic()` → trường JSON `isPublic`. `setIsPublic(...)` → key form-data `isPublic`.
- Nếu viết theo kiểu quen thuộc của Java `isPublic()` (cho `boolean`) thì Jackson hiểu là trường tên `public` (bỏ chữ `is`).

Vì vậy các DTO của Playlist cố ý đặt getter là `getIsPublic()`, `getIsOwner()`, `getHasCustomCover()`, để JSON giữ nguyên tên `isPublic`, `isOwner`, `hasCustomCover` (mục 9.5). Riêng Entity `Playlist` dùng `isPublic()` / `setPublic()` kiểu Java bình thường, vì Entity không bao giờ đi ra JSON.

---

### A8. Service trả thẳng DTO

Module User và Song: Service trả **Entity**, Controller dùng Mapper đổi sang DTO. `PlaylistService` thì trả thẳng **DTO** (`PlaylistDetailResponse`, `List<PlaylistSummaryResponse>`).

Lý do: để dựng được response, cần thêm dữ liệu ngoài Entity `Playlist`: danh sách bài đang phát hành, số bài, ảnh bìa dự phòng, "người xem có phải chủ không". Những thứ này cần truy vấn thêm, mà truy vấn là việc của Service. Nên Service tự gom đủ rồi đóng gói luôn. Controller chỉ còn nhiệm vụ nhận request và trả kết quả.

Cả 2 cách đều đúng. Quy tắc dự án đang theo: **Controller không gọi Repository**. Hễ việc dựng response cần đọc thêm database thì để Service làm.

---

**Hết Phần A.** Đọc tiếp Phần B (mục 2 → 10, nghiệp vụ và API) hoặc sang Phần C (đọc code).

---

## PHẦN B — NGHIỆP VỤ VÀ API

Phần này mô tả module làm gì, theo luật nào, API và JSON ra sao, mà không cần đọc code. Gặp từ lạ → tra Phần A (của tài liệu này, hoặc của `docs/user.md`, `docs/song.md`). Muốn xem đoạn code thật tương ứng → Phần C.

---

## 2. MODULE PLAYLIST GIẢI QUYẾT BÀI TOÁN GÌ?

### 2.1. Một câu

> Cho phép mỗi người dùng tự gom các bài hát mình thích thành danh sách riêng, đặt tên, chọn ảnh bìa, để riêng tư hoặc công khai cho người khác xem.

### 2.2. Câu chuyện minh họa

1. **Lan** đã có tài khoản MySpotify (role USER). Lan nghe nhiều bài và muốn gom các bài nhẹ nhàng để nghe trước khi ngủ.
2. Lan bấm "Tạo playlist", đặt tên "Chill buổi tối", mô tả *"Nghe trước khi ngủ"*, tìm và chọn 3 bài: **Chiều Mưa**, **Phố Đêm**, **Mưa Tháng Sáu**. Lan không tải ảnh bìa.
3. Playlist được tạo ở chế độ **riêng tư** (mặc định). Ảnh bìa tự lấy từ ảnh của bài đầu tiên (**Chiều Mưa**).
4. Hôm sau Lan nghe được bài **Gió Đầu Mùa**, bấm "Thêm vào playlist" → chọn "Chill buổi tối". Bài mới nằm cuối danh sách.
5. Lan chán bài **Phố Đêm** → bấm "Xóa khỏi playlist". Bài hát gốc vẫn còn nguyên, chỉ không còn trong playlist của Lan.
6. Lan tải lên 1 ảnh bìa riêng (ảnh bầu trời đêm). Từ giờ playlist hiện ảnh này thay cho ảnh của bài đầu tiên.
7. Lan đổi playlist sang công khai. Bạn của Lan là **Minh** mở trang cá nhân của Lan → thấy "Chill buổi tối", bấm vào xem được danh sách bài và nghe được.
8. Minh không thấy playlist riêng tư "Nhạc chạy bộ" của Lan. Minh cũng không sửa, xóa được playlist của Lan (backend chặn 403).
9. Nghệ sĩ của bài **Chiều Mưa** tạm ẩn bài. Bài tự biến mất khỏi playlist của Lan (và ảnh bìa dự phòng tự đổi sang bài khác nếu Lan chưa có ảnh riêng). Khi nghệ sĩ hiện lại, bài tự xuất hiện lại đúng vị trí cũ, Lan không phải làm gì.
10. Lan gỡ ảnh bìa riêng → playlist quay về dùng ảnh bài đầu tiên.
11. Cuối cùng Lan xóa playlist. Danh sách bài của playlist bị xóa, ảnh bìa riêng bị xóa khỏi server. Các bài hát gốc không bị ảnh hưởng.

Toàn bộ module là để làm được 11 bước trên một cách đúng quyền, đúng thứ tự, và không lộ playlist riêng tư.

### 2.3. Ai làm được gì

| Vai | Làm được gì trong module Playlist |
|---|---|
| Chủ playlist (bất kỳ tài khoản đã đăng nhập) | Tạo, xem, sửa tên/mô tả/công khai, đổi/gỡ ảnh bìa, thêm/bỏ bài, xóa playlist của mình |
| Người khác (bất kỳ tài khoản đã đăng nhập) | Xem danh sách playlist công khai của 1 người, xem chi tiết playlist công khai |
| Chưa đăng nhập | Không làm được gì (401) |

ADMIN không có quyền đặc biệt với playlist của người khác: Admin cũng chỉ là "người khác" (xem mục 16 — hướng phát triển).

### 2.4. Sáu quy tắc cốt lõi

Nếu chỉ nhớ được 6 điều, hãy nhớ 6 điều này:

1. **Mỗi tài khoản tối đa 50 playlist, mỗi playlist tối đa 200 bài.**
2. **Tạo playlist bắt buộc có ít nhất 1 bài.** Sau đó bỏ hết bài vẫn được (playlist rỗng).
3. **Chỉ thêm được bài đang phát hành, và chỉ hiện bài đang phát hành.** Bài bị ẩn/gỡ tự biến mất, phát hành lại thì tự hiện lại.
4. **Bài xếp theo thời điểm thêm vào: thêm trước đứng trước.** Không có kéo thả đổi thứ tự.
5. **Ảnh bìa: ảnh riêng → không có thì ảnh của bài đầu tiên → vẫn không có thì `null`** (frontend hiện ảnh mặc định).
6. **Chỉ chủ playlist được sửa.** Người khác chỉ xem được playlist công khai của tài khoản còn hoạt động.

---

## 3. TỪ ĐIỂN THUẬT NGỮ

Các thuật ngữ chung (API, endpoint, JSON, token, 400/401/403, Controller, Service, Repository, Entity, DTO...) đã giải thích trong `docs/song.md` mục 3. Dưới đây chỉ là thuật ngữ thêm của module Playlist.

### 3.1. Thuật ngữ kỹ thuật dùng trong tài liệu

| Thuật ngữ | Giải thích dễ hiểu |
|---|---|
| form-data (`multipart/form-data`) | Kiểu body dùng khi có gửi file (ở đây là ảnh bìa). JSON không chứa được file |
| JSON body | Kiểu body dạng chữ `{ "name": "..." }`, dùng khi không có file |
| Path variable | Giá trị nằm trong đường dẫn. `/api/playlists/3/songs/15` → `playlistId = 3`, `songId = 15` |
| Bảng trung gian | Bảng ở giữa để nối 2 bảng có quan hệ nhiều-nhiều. Ở đây: `playlist_songs` nối `playlists` và `songs` |
| Khóa ngoại (foreign key) | Cột trỏ tới `id` của bảng khác. VD `playlists.user_id` trỏ tới `users.id` |
| UNIQUE | Ràng buộc "không được trùng". Cặp (`playlist_id`, `song_id`) là UNIQUE → 1 bài chỉ nằm 1 lần trong 1 playlist |
| Transaction | Gom nhiều thao tác ghi database thành 1 khối: hoặc thành công hết, hoặc hủy hết |
| JOIN FETCH | Cách lấy dữ liệu 2 bảng trong 1 câu SQL (VD playlist + người tạo), tránh phải chạy thêm nhiều câu |

### 3.2. Thuật ngữ nghiệp vụ của module

| Thuật ngữ | Giải thích |
|---|---|
| Playlist | Danh sách bài hát do 1 người dùng tự tạo |
| Chủ playlist (`owner`) | Người tạo playlist. Chỉ người này được sửa, xóa |
| Công khai (`isPublic = true`) | Người khác xem được |
| Riêng tư (`isPublic = false`) | Chỉ chủ playlist xem được. Mặc định khi tạo |
| Bài đang phát hành | Bài người nghe đang nghe được: Admin đã duyệt + đã tới giờ phát hành + nghệ sĩ chính còn hoạt động (giống hệt điều kiện ở trang nghe nhạc, xem `docs/song.md` mục 8.4) |
| Ảnh bìa riêng (`coverUrl` trong database) | Ảnh chủ playlist tự tải lên |
| Ảnh bìa dự phòng | Ảnh bìa của bài đang phát hành đầu tiên trong playlist, dùng khi không có ảnh riêng. Không lưu vào database, mỗi lần trả kết quả lại tính |
| `hasCustomCover` | `true` = đang dùng ảnh riêng; `false` = đang dùng ảnh dự phòng (hoặc không có ảnh) |
| `isOwner` | Người đang xem có phải chủ playlist không. Frontend dùng để hiện/ẩn các nút sửa |
| Playlist rỗng | Playlist không còn bài đang phát hành nào (bị bỏ hết, hoặc mọi bài đều bị ẩn) |
| `addedAt` | Thời điểm 1 bài được thêm vào playlist. Quyết định thứ tự bài |

---

## 4. DANH SÁCH CHỨC NĂNG VÀ API

Base URL server: `http://157.66.100.87:8080`. Mọi API đều cần header `Authorization: Bearer <token>`.

| # | Chức năng | Method | URL | Body | Ai gọi | Trả về |
|---|---|---|---|---|---|---|
| 1 | Tạo playlist | POST | `/api/playlists` | form-data | Đăng nhập | `PlaylistDetailResponse` |
| 2 | Playlist của tôi | GET | `/api/playlists/me` | — | Đăng nhập | `PlaylistSummaryResponse[]` |
| 3 | Playlist công khai của 1 người | GET | `/api/playlists/users/{userId}` | — | Đăng nhập | `PlaylistSummaryResponse[]` |
| 4 | Chi tiết 1 playlist | GET | `/api/playlists/{playlistId}` | — | Chủ, hoặc ai cũng được nếu công khai | `PlaylistDetailResponse` |
| 5 | Sửa tên, mô tả, công khai | PUT | `/api/playlists/{playlistId}` | JSON | Chủ | `PlaylistDetailResponse` |
| 6 | Đổi ảnh bìa | PUT | `/api/playlists/{playlistId}/cover` | form-data `cover` | Chủ | `PlaylistDetailResponse` |
| 7 | Gỡ ảnh bìa | DELETE | `/api/playlists/{playlistId}/cover` | — | Chủ | `PlaylistDetailResponse` |
| 8 | Thêm 1 bài | POST | `/api/playlists/{playlistId}/songs/{songId}` | — | Chủ | `PlaylistDetailResponse` |
| 9 | Bỏ 1 bài | DELETE | `/api/playlists/{playlistId}/songs/{songId}` | — | Chủ | `PlaylistDetailResponse` |
| 10 | Xóa playlist | DELETE | `/api/playlists/{playlistId}` | — | Chủ | `{ "message": "Playlist deleted" }` |

Mỗi API có 1 thẻ chi tiết ở Phần E, cùng số thứ tự với bảng trên (dòng 1 là E1, dòng 10 là E10).

**Điểm tiện cho frontend:** mọi API sửa (5 → 9) đều trả về luôn chi tiết playlist mới nhất. Frontend chỉ cần thay dữ liệu đang hiển thị bằng response, không phải gọi lại API chi tiết.

Các API của module khác mà frontend sẽ dùng kèm:

| Mục đích | API | Tài liệu |
|---|---|---|
| Tìm bài để chọn khi tạo playlist / thêm bài | `GET /api/songs/search?keyword=...&page=0&size=20` | `docs/song.md` 11.2 |
| Lấy id của chính mình (để mở trang cá nhân của mình) | `GET /api/users/me/profile` (trường `id`), hoặc `userId` trong response đăng nhập | `docs/user.md` |
| Ghi nhận lượt nghe khi phát từng bài trong playlist | `POST /api/songs/{songId}/play` | `docs/song.md` 11.5 |
| Phát nhạc | Ghép `BASE_URL + song.audioUrl` | `docs/song.md` 11.4 |

---

## 5. KIẾN TRÚC VÀ VỊ TRÍ CÁC FILE

### 5.1. Kiến trúc 3 tầng

1 request đi từ trên xuống dưới qua các tầng:

| Thứ tự | Tầng | Làm gì |
|---|---|---|
| 1 | Frontend (web / app / Postman) | Gửi request HTTP (JSON hoặc form-data), kèm token |
| 2 | Tầng bảo mật | Đọc token (JWT) → kiểm tra phiên (Redis) → giới hạn tần suất. `/api/playlists/**` không nằm trong danh sách mở nên bắt buộc đăng nhập |
| 3 | `PlaylistController` | Nhận request, kiểm tra hình thức dữ liệu (`@Valid`), lấy id người gọi từ token, gọi Service, trả JSON |
| 4 | `PlaylistService` | Logic nghiệp vụ: kiểm tra chủ playlist, quyền xem, giới hạn 50 / 200, bài có đang phát hành, lưu / xóa ảnh |
| 5 | Repository | `PlaylistRepository` (bảng `playlists`), `PlaylistSongRepository` (bảng `playlist_songs`), `SongRepository` (kiểm tra bài đang phát hành), `UserRepository` (bảng `users`) |
| 6 | Nơi lưu | MySQL (`playlists`, `playlist_songs`, `songs`, `users`), ổ đĩa (ảnh bìa playlist) |

Khác module Song một chút: ở đây **Service trả thẳng DTO** (không trả entity), vì để tạo DTO còn phải hỏi database thêm (đếm bài, tìm ảnh bìa dự phòng, lấy danh sách bài) — việc hỏi database thuộc về Service, Controller không nên làm.

### 5.2. Danh sách file của module

Thư mục gốc: `src/main/java/com/winhmm/myspotify/`.

| Thư mục | File | Vai trò |
|---|---|---|
| `controller/` | `PlaylistController.java` | 10 API của playlist |
| `service/` | `PlaylistService.java` | Toàn bộ nghiệp vụ playlist |
| `repository/` | `PlaylistRepository.java` | Truy vấn bảng `playlists` |
| | `PlaylistSongRepository.java` | Truy vấn bảng `playlist_songs` |
| `entity/` | `Playlist.java` | Ánh xạ bảng `playlists` |
| | `PlaylistSong.java` | Ánh xạ bảng `playlist_songs` |
| `mapper/` | `PlaylistMapper.java` | Đổi `Playlist` sang DTO trả về |
| `dto/playlist/` | `CreatePlaylistRequest.java` | Dữ liệu tạo playlist (form-data) |
| | `UpdatePlaylistRequest.java` | Dữ liệu sửa thông tin (JSON) |
| | `PlaylistSummaryResponse.java` | 1 ô playlist trong danh sách (không kèm bài) |
| | `PlaylistDetailResponse.java` | Chi tiết playlist (kèm danh sách bài) |
| | `PlaylistSongResponse.java` | 1 bài trong playlist = `{ song, addedAt }` |

Các file dùng chung với module khác mà module Playlist phụ thuộc:

| File | Vai trò với module Playlist |
|---|---|
| `entity/User.java` | Chủ playlist là 1 `User` |
| `entity/Song.java` | Bài trong playlist là 1 `Song` |
| `repository/SongRepository.java` | `PUBLISHED_CONDITION` (điều kiện "đang phát hành"), `findPublishedById`, `findPublishedByIds` |
| `mapper/SongMapper.java` | Đổi `Song` → `SongResponse` (dùng lại, không viết mới) |
| `dto/song/SongResponse.java` | Thông tin 1 bài hát trong playlist |
| `service/FileStorageService.java` | Lưu, kiểm tra, xóa ảnh bìa |
| `service/UserService.java` | Lấy user từ email trong token |
| `exception/GlobalExceptionHandler.java` | Đổi mọi lỗi thành JSON `{ "message": "..." }` |
| `config/SecurityConfig.java` | Bắt buộc đăng nhập cho `/api/playlists/**` |

### 5.3. Ai gọi ai

| Ai gọi | Gọi ai | Để làm gì |
|---|---|---|
| `PlaylistController` | `UserService` | Đổi email trong token thành id người gọi |
| `PlaylistController` | `PlaylistService` | Mọi nghiệp vụ |
| `PlaylistService` | `PlaylistRepository` | MySQL, bảng `playlists` |
| `PlaylistService` | `PlaylistSongRepository` | MySQL, bảng `playlist_songs` |
| `PlaylistService` | `SongRepository` | MySQL, bảng `songs` |
| `PlaylistService` | `UserRepository` | MySQL, bảng `users` |
| `PlaylistService` | `FileStorageService` | Ổ đĩa (ảnh bìa) |
| `PlaylistService` | `PlaylistMapper` → `SongMapper` | Đổi sang DTO |

### 5.4. Hành trình của 1 request

Ví dụ: Lan gửi `POST /api/playlists/3/songs/15` để thêm bài 15 vào playlist 3.

1. Request tới server (cổng 8080).
2. `JwtAuthenticationFilter`: đọc token → email `lan@gmail.com` → kiểm tra phiên trong Redis. Token sai, hết hạn, hoặc tài khoản vừa đăng nhập nơi khác → 401.
3. `RateLimitFilter`: quá 100 request / 60 giây → 429.
4. `SecurityConfig`: `/api/playlists/**` bắt buộc đăng nhập (không cần role cụ thể).
5. `PlaylistController.addSong(...)`:
   - `playlistId = 3`, `songId = 15` lấy từ đường dẫn. Không phải số → 400 `Invalid parameter: ...`.
   - Id của Lan lấy từ email trong token (không lấy từ frontend).
   - Gọi `playlistService.addSong(idCủaLan, 3, 15)`.
6. `PlaylistService.addSong` (`@Transactional`: cả khối thành công hoặc hủy hết):
   - Tìm playlist 3 kèm chủ playlist. Không có → 400 `Playlist does not exist`.
   - Chủ playlist có phải Lan không? Không → 403.
   - Bài 15 có đang phát hành không? Không → 400 `Song does not exist`.
   - Bài 15 đã có trong playlist chưa? Có rồi → 400 `Song is already in this playlist`.
   - Playlist đã đủ 200 dòng chưa? Đủ rồi → 400 `Maximum 200 songs per playlist`.
   - `INSERT` 1 dòng `playlist_songs` (`added_at` = bây giờ).
   - Cập nhật `updated_at` của playlist.
   - Lấy lại danh sách bài đang phát hành → `PlaylistMapper` → `PlaylistDetailResponse`.
7. Spring đổi DTO thành JSON → trả 200.

---

## 6. DỮ LIỆU: MYSQL VÀ Ổ ĐĨA

### 6.1. Bảng `playlists`

Mỗi dòng = 1 playlist do 1 tài khoản tạo.

| Cột | Kiểu | Bắt buộc | Ý nghĩa |
|---|---|---|---|
| `id` | BIGINT, tự tăng | Có | Mã playlist |
| `user_id` | BIGINT → `users.id` | Có | Chủ playlist (trong Java tên là `owner`) |
| `name` | VARCHAR(100) | Có | Tên playlist |
| `description` | VARCHAR(300) | Không | Mô tả, `NULL` nếu không có |
| `is_public` | BIT (0/1) | Có | 1 = công khai, 0 = riêng tư. Mặc định 0 |
| `cover_url` | VARCHAR(255) | Không | Ảnh bìa riêng do chủ tải lên. `NULL` = không có ảnh riêng |
| `created_at` | DATETIME(6) | Có | Thời điểm tạo, không bao giờ đổi |
| `updated_at` | DATETIME(6) | Có | Lần thay đổi gần nhất |

Ví dụ dữ liệu:

| id | user_id | name | description | is_public | cover_url | created_at |
|---|---|---|---|---|---|---|
| 3 | 21 | Chill buổi tối | Nghe trước khi ngủ | 1 | `/uploads/playlists/7c1e2b9a-....jpg` | 2026-10-27 22:30:00 |
| 4 | 21 | Nhạc chạy bộ | NULL | 0 | NULL | 2026-10-28 07:10:00 |

→ Tài khoản 21 (Lan) có 2 playlist: 1 công khai có ảnh riêng, 1 riêng tư dùng ảnh dự phòng.

**Không có cột "danh sách bài"** trong bảng này. Bài nằm ở bảng `playlist_songs`.

**Không có cột "ảnh bìa dự phòng"**: ảnh của bài đầu tiên được tính lại mỗi lần trả kết quả. Nhờ vậy khi bài đầu bị bỏ hoặc bị ẩn, ảnh tự đổi theo mà không phải cập nhật database.

`updated_at` đổi khi: sửa tên/mô tả/công khai (nếu có thay đổi thật), đổi ảnh, gỡ ảnh, thêm bài, bỏ bài.

### 6.2. Bảng `playlist_songs`

Mỗi dòng = 1 bài hát nằm trong 1 playlist.

| Cột | Kiểu | Bắt buộc | Ý nghĩa |
|---|---|---|---|
| `id` | BIGINT, tự tăng | Có | Mã dòng |
| `playlist_id` | BIGINT → `playlists.id` | Có | Playlist chứa bài |
| `song_id` | BIGINT → `songs.id` | Có | Bài hát |
| `added_at` | DATETIME(6) | Có | Thời điểm thêm bài vào playlist |

Ràng buộc: `UNIQUE (playlist_id, song_id)` tên `uk_playlist_songs_playlist_song`.

Ví dụ playlist 3 có 3 bài:

| id | playlist_id | song_id | added_at |
|---|---|---|---|
| 10 | 3 | 15 | 2026-10-27 22:30:00 |
| 11 | 3 | 22 | 2026-10-27 22:30:00 |
| 12 | 3 | 9 | 2026-10-28 08:15:00 |

**Thứ tự bài** = `ORDER BY added_at ASC, id ASC`:

- Thêm trước đứng trước.
- Các bài thêm **cùng lúc** (lúc tạo playlist) có cùng `added_at`, nên xếp tiếp theo `id`. Dòng nào lưu trước có `id` nhỏ hơn → giữ đúng thứ tự người dùng đã chọn.

**Vì sao không dùng `@ManyToMany` như bảng `song_featured_artists`?**
`@ManyToMany` chỉ tạo được bảng trung gian có đúng 2 cột (`playlist_id`, `song_id`). Ở đây cần thêm cột `added_at` để sắp xếp, nên phải viết bảng trung gian thành 1 entity riêng (`PlaylistSong`) gồm 2 quan hệ `@ManyToOne`.

**UNIQUE dùng để làm gì?**

1. 1 bài chỉ nằm 1 lần trong 1 playlist. Service kiểm tra trước (báo `Song is already in this playlist`); UNIQUE là lớp bảo vệ thứ hai khi 2 request thêm cùng 1 bài đúng cùng lúc (xem mục 14).
2. UNIQUE tự tạo index bắt đầu bằng `playlist_id` → lấy bài của 1 playlist (`WHERE playlist_id = ?`) rất nhanh.
3. UNIQUE trên cặp 2 cột: bài 15 vẫn nằm được trong playlist 3 và playlist 4; chỉ cặp (3, 15) không được lặp.

**Bài bị ẩn / bị gỡ / bị xóa thì sao?**
Dòng trong `playlist_songs` vẫn giữ nguyên. Khi hiển thị chỉ lấy bài đang phát hành. → Bài bị ẩn tự biến mất khỏi playlist; phát hành lại thì tự hiện lại đúng vị trí cũ.

### 6.3. Sơ đồ quan hệ

| Quan hệ | Nối bằng cột | Nghĩa |
|---|---|---|
| `users` 1 – N `playlists` | `playlists.user_id` | 1 tài khoản có nhiều playlist |
| `playlists` 1 – N `playlist_songs` | `playlist_songs.playlist_id` | 1 playlist có nhiều dòng (mỗi dòng 1 bài) |
| `songs` 1 – N `playlist_songs` | `playlist_songs.song_id` | 1 bài nằm trong nhiều playlist |

Gộp lại: `playlists` và `songs` là quan hệ nhiều – nhiều, nối qua bảng trung gian `playlist_songs`. Cặp (`playlist_id`, `song_id`) là UNIQUE.

### 6.4. Câu SQL tạo bảng (tham khảo)

Máy local dùng `ddl-auto=update` nên Hibernate tự tạo. VPS dùng `ddl-auto=validate` (không tự tạo), nên ở môi trường mới phải tạo bằng tay **trước khi deploy** (xem mục 15). SQL tương đương (gần đúng):

```sql
CREATE TABLE playlists (
    id          BIGINT       NOT NULL AUTO_INCREMENT PRIMARY KEY,
    user_id     BIGINT       NOT NULL,
    name        VARCHAR(100) NOT NULL,
    description VARCHAR(300),
    is_public   BIT          NOT NULL,
    cover_url   VARCHAR(255),
    created_at  DATETIME(6)  NOT NULL,
    updated_at  DATETIME(6)  NOT NULL,
    FOREIGN KEY (user_id) REFERENCES users (id)
);

CREATE TABLE playlist_songs (
    id          BIGINT      NOT NULL AUTO_INCREMENT PRIMARY KEY,
    playlist_id BIGINT      NOT NULL,
    song_id     BIGINT      NOT NULL,
    added_at    DATETIME(6) NOT NULL,
    CONSTRAINT uk_playlist_songs_playlist_song UNIQUE (playlist_id, song_id),
    FOREIGN KEY (playlist_id) REFERENCES playlists (id),
    FOREIGN KEY (song_id) REFERENCES songs (id)
);
```

### 6.5. Ổ đĩa (ảnh bìa riêng)

Ảnh nằm trong thư mục `playlists` bên trong thư mục `app.upload-dir`, ví dụ `<app.upload-dir>/playlists/7c1e2b9a-3d4f-4a5b-8c6d-9e0f1a2b3c4d.jpg` (hoặc `.png`, `.webp`).

- Local: `app.upload-dir=uploads` (thư mục `uploads` trong project). VPS: `/home/myspotify/uploads`.
- Tên file là **UUID ngẫu nhiên** + đuôi, không dùng tên gốc.
- Database chỉ lưu đường dẫn: `/uploads/playlists/7c1e2b9a-....jpg`.
- Truy cập file: `http://157.66.100.87:8080/uploads/playlists/...` (không cần token).
- Ảnh bìa dự phòng là ảnh của bài hát, nằm ở `/uploads/songs/covers/...` (của module Song).

---

## 7. QUY TẮC NGHIỆP VỤ CHI TIẾT

### 7.1. Giới hạn số lượng

| Giới hạn | Giá trị | Đếm thế nào | Hằng số trong code |
|---|---|---|---|
| Số playlist mỗi tài khoản | 50 | Đếm cả riêng tư lẫn công khai | `PlaylistService.MAX_PLAYLISTS_PER_USER` |
| Số bài mỗi playlist | 200 | Khi thêm bài: đếm mọi dòng trong `playlist_songs`, kể cả bài đang bị ẩn (vẫn chiếm 1 chỗ) | `PlaylistService.MAX_SONGS_PER_PLAYLIST` + `@Size(max = 200)` trong `CreatePlaylistRequest` |
| Số bài khi tạo | 1 → 200 | Sau khi bỏ id trùng | `@NotEmpty`, `@Size(max = 200)` |
| Tên | 1 → 100 ký tự | Không được rỗng hoặc toàn dấu cách | `@NotBlank`, `@Size(max = 100)` |
| Mô tả | 0 → 300 ký tự | Không bắt buộc | `@Size(max = 300)` |
| Ảnh bìa | ≤ 2MB, JPG/PNG/WEBP, phải là ảnh thật | | `FileStorageService.saveImage` |

Lưu ý: tên playlist được phép trùng (Lan có thể có 2 playlist cùng tên "Chill").

### 7.2. Dọn dữ liệu đầu vào

| Dữ liệu | Server xử lý |
|---|---|
| `name` | Cắt dấu cách 2 đầu: `"  Chill  "` → `"Chill"` |
| `description` | Rỗng hoặc toàn dấu cách → lưu `NULL`. Có chữ → cắt dấu cách 2 đầu |
| `isPublic` (lúc tạo) | Không gửi → `false` (riêng tư) |
| `songIds` (lúc tạo) | Bỏ id trùng, bỏ ô trống, giữ nguyên thứ tự. `[15, 22, 15, 9]` → `[15, 22, 9]` |

### 7.3. "Bài đang phát hành"

Một bài được coi là đang phát hành khi đủ cả 4 điều kiện (hằng số `SongRepository.PUBLISHED_CONDITION`, dùng chung với trang nghe nhạc):

| # | Điều kiện | Nghĩa |
|---|---|---|
| 1 | `status = APPROVED` | Admin đã duyệt |
| 2 | `releaseAt <= giờ hiện tại` | Đã tới giờ phát hành |
| 3 | Nghệ sĩ chính có `accountStatus = ACTIVE` | Nghệ sĩ không bị khóa |
| 4 | Nghệ sĩ chính có `role = ARTIST` | Nghệ sĩ còn quyền Artist |

Quy tắc này áp dụng ở 3 chỗ trong module Playlist:

| Chỗ | Bài không đang phát hành thì... |
|---|---|
| Tạo playlist | Báo lỗi `Song does not exist: <id>` (kèm id để biết bài nào) |
| Thêm bài | Báo lỗi `Song does not exist` |
| Hiển thị và đếm | Bị ẩn khỏi danh sách `songs`, không tính vào `songCount`, không dùng làm ảnh bìa dự phòng. Dòng trong database vẫn giữ nguyên |

Bảng tình huống: Lan có playlist gồm A, B, C (theo thứ tự thêm).

| Chuyện gì xảy ra | Playlist hiển thị |
|---|---|
| Bình thường | A, B, C |
| Nghệ sĩ ẩn bài B | A, C |
| Nghệ sĩ hiện lại bài B | A, B, C (đúng vị trí cũ) |
| Admin khóa nghệ sĩ của A | B, C (ảnh dự phòng đổi sang ảnh của B) |
| Admin mở khóa | A, B, C |
| Nghệ sĩ xóa hẳn bài C | A, B (dòng của C vẫn còn trong database, vẫn chiếm 1 chỗ trong giới hạn 200) |

### 7.4. Thứ tự bài

- Thêm trước đứng trước (`addedAt` tăng dần).
- Lúc tạo playlist: đúng thứ tự `songIds` gửi lên.
- Thêm bài sau này: bài mới luôn nằm cuối.
- Bỏ 1 bài rồi thêm lại: bài đó về **cuối** (vì là dòng mới, `addedAt` mới).
- **Không có** API đổi thứ tự / kéo thả (xem mục 16).

### 7.5. Ảnh bìa

Server chọn `coverUrl` trả về theo thứ tự:

| Bước | Điều kiện | `coverUrl` | `hasCustomCover` |
|---|---|---|---|
| 1 | Playlist có ảnh riêng (cột `cover_url` khác `NULL`) | Ảnh riêng | `true` |
| 2 | Không có ảnh riêng, còn ít nhất 1 bài đang phát hành | Ảnh bìa của bài đang phát hành đầu tiên (bài đó không có ảnh thì là `null`) | `false` |
| 3 | Không có ảnh riêng, không còn bài đang phát hành nào | `null` | `false` |

- Server chỉ xét bài đầu tiên. Bài đầu không có ảnh bìa → `coverUrl = null`, server không tìm tiếp sang bài thứ 2.
- `coverUrl = null` → frontend hiện ảnh mặc định (VD icon nốt nhạc trên nền xám, giống Spotify).
- Đổi ảnh riêng: lưu ảnh mới → lưu database → lưu xong mới xóa ảnh cũ (lỗi giữa chừng thì playlist vẫn luôn có 1 ảnh hợp lệ).
- Gỡ ảnh riêng: lưu database (`cover_url = NULL`) → lưu xong mới xóa file.
- Xóa playlist: ảnh riêng bị xóa khỏi ổ đĩa.

### 7.6. Ai xem được playlist nào

| Người xem | Playlist riêng tư | Playlist công khai | Playlist của tài khoản bị khóa / vô hiệu hóa / đã xóa |
|---|---|---|---|
| Chủ playlist | Được | Được | (Chủ bị khóa thì không đăng nhập được) |
| Người khác — xem danh sách (`/users/{userId}`) | Không không có trong danh sách | Được | Không danh sách rỗng `[]` |
| Người khác — mở thẳng bằng id (`/{playlistId}`) | Không 400 `This playlist is private` | Được | Không 400 `Playlist does not exist` |

Ghi chú:

- Tài khoản bị khóa được mở khóa → mọi playlist công khai của họ tự hiện lại.
- `GET /api/playlists/users/{idCủaChínhMình}` cũng chỉ trả playlist công khai (đúng như người khác nhìn thấy). Muốn xem đủ → `GET /api/playlists/me`.

### 7.7. Ai sửa được playlist nào

**Chỉ chủ playlist.** Áp dụng cho mọi API sửa: sửa thông tin, đổi/gỡ ảnh, thêm/bỏ bài, xóa.

| Tình huống | Kết quả |
|---|---|
| Playlist không tồn tại (hoặc đã bị xóa) | 400 `Playlist does not exist` |
| Playlist của người khác (kể cả công khai) | 403 `You do not have permission to access this resource` |
| Playlist của mình | Cho phép |

Vì sao 403 chứ không phải 400? 403 Forbidden nghĩa là "server biết bạn là ai, nhưng bạn không được làm việc này" — đúng nghĩa nhất. Frontend bình thường không hiện nút sửa cho người khác (`isOwner = false`), nên lỗi này chỉ xảy ra khi ai đó tự gọi API.

### 7.8. Ai xóa được bài trong playlist

- Bỏ bài không kiểm tra bài còn phát hành hay không: bài đã bị ẩn vẫn bỏ được nếu biết `songId`.
- Bỏ bài chỉ xóa dòng trong playlist. Bài hát gốc, lượt nghe, các playlist khác chứa bài đó không bị ảnh hưởng.

### 7.9. Xóa playlist

- **Xóa hẳn** (không phải xóa mềm như bài hát hay tài khoản). Không khôi phục được.
- Thứ tự: xóa mọi dòng `playlist_songs` của playlist → xóa dòng `playlists` → xóa file ảnh bìa riêng.
- Backend không hỏi xác nhận → frontend phải hỏi "Bạn chắc chắn muốn xóa?" trước khi gọi.

---

## 8. CHI TIẾT TỪNG API

Mọi API ở phần này:

- Đường dẫn bắt đầu bằng `/api/playlists`.
- Bắt buộc header `Authorization: Bearer <token>`. Không có / sai / hết hạn → 401.
- Mọi role (USER, ARTIST, ADMIN) đều gọi được.
- Id người gọi luôn lấy từ token. Không API nào nhận `userId` của người gọi qua body.
- `playlistId`, `songId`, `userId` trong đường dẫn phải là số. Không phải số → 400 `Invalid parameter: playlistId` (hoặc `songId`, `userId`).
- Thành công trả 200 (kể cả khi tạo mới).

---

### 8.1. Tạo playlist

`POST /api/playlists`. Body: form-data (`multipart/form-data`). Thẻ API đầy đủ (gửi gì, nhận gì, mọi lỗi): E1.

**Các key trong form-data** (`CreatePlaylistRequest`):

| Key | Kiểu | Bắt buộc | Kiểm tra | Ghi chú |
|---|---|---|---|---|
| `name` | Text | Có | Không rỗng, không toàn dấu cách, ≤ 100 ký tự | Server cắt dấu cách 2 đầu |
| `description` | Text | Không | ≤ 300 ký tự | Rỗng → lưu `null` |
| `isPublic` | Text `true`/`false` | Không | Phải là `true` hoặc `false` | Không gửi → `false` (riêng tư) |
| `songIds` | Text (số) | Có | Ít nhất 1, tối đa 200, mỗi phần tử là số | Lặp lại key cho mỗi bài, hoặc 1 key dạng `15,22,9`. Thứ tự gửi = thứ tự trong playlist |
| `cover` | File | Không | JPG/PNG/WEBP, ≤ 2MB, ảnh thật | Không gửi → dùng ảnh bài đầu tiên |

**Các bước xử lý** (`PlaylistService.createPlaylist`, có `@Transactional`):

0. (Controller) Kiểm tra hình thức dữ liệu theo bảng trên. Sai thì 400, dừng.
1. Lấy tài khoản người gọi.
2. Đã có 50 playlist? → 400 `Maximum 50 playlists per account`.
3. Kiểm tra danh sách bài:
   - Bỏ id trùng, bỏ ô trống, giữ thứ tự.
   - Rỗng? → 400 `At least 1 song is required`.
   - Quá 200? → 400 `Maximum 200 songs per playlist`.
   - Hỏi MySQL 1 câu cho cả danh sách: bài nào đang phát hành?
   - Có id nào không đang phát hành? → 400 `Song does not exist: <id>`.
4. Có gửi ảnh bìa thì kiểm tra rồi lưu ảnh xuống ổ đĩa.
5. Lưu playlist (`isPublic` không gửi → `false`).
6. Lưu từng dòng `playlist_songs` theo đúng thứ tự.
7. Đọc lại danh sách bài → `PlaylistDetailResponse`.

Bước 1–3 chỉ đọc database, chưa lưu file nào: sai ở đây thì báo lỗi ngay, không tốn công lưu ảnh rồi phải xóa. Bước 5–7 nằm trong `try`: lỗi bất kỳ ở đây thì xóa ảnh bìa vừa lưu ở bước 4, rồi báo lỗi như bình thường.

Vì sao cần `try/catch` dọn ảnh? `@Transactional` chỉ hủy được thay đổi trong MySQL, không xóa được file đã ghi xuống ổ đĩa. Không dọn thì file ảnh nằm "mồ côi" trên VPS mãi mãi.

**Ví dụ request bằng JavaScript:**

```js
const form = new FormData();
form.append("name", "Chill buổi tối");
form.append("description", "Nghe trước khi ngủ");
form.append("isPublic", "false");
[15, 22, 9].forEach((id) => form.append("songIds", String(id)));
if (coverFile) form.append("cover", coverFile);

const { data } = await api.post("/api/playlists", form);
// KHÔNG tự set header Content-Type, để axios / trình duyệt tự thêm boundary
```

**Response 200** (`PlaylistDetailResponse`):

```json
{
  "id": 3,
  "name": "Chill buổi tối",
  "description": "Nghe trước khi ngủ",
  "coverUrl": "/uploads/songs/covers/9b1c4d7f-....jpg",
  "hasCustomCover": false,
  "isPublic": false,
  "ownerId": 21,
  "ownerName": "lan.nguyen",
  "isOwner": true,
  "songCount": 3,
  "createdAt": "2026-11-08T22:30:00.123456",
  "updatedAt": "2026-11-08T22:30:00.123456",
  "songs": [
    {
      "song": {
        "id": 15, "title": "Chiều Mưa",
        "audioUrl": "/uploads/songs/audio/3f2a9c1e-....mp3",
        "coverUrl": "/uploads/songs/covers/9b1c4d7f-....jpg",
        "canvasUrl": null, "durationSeconds": 215, "playCount": 1024,
        "releaseAt": "2026-10-12T16:30:00",
        "artistId": 5, "artistName": "Mây Chiều",
        "featuredArtists": [{ "id": 12, "artistName": "Sóng Nhỏ" }],
        "genreId": 24, "genreName": "Chill"
      },
      "addedAt": "2026-11-08T22:30:00.120001"
    },
    { "song": { "id": 22, "title": "Phố Đêm", "...": "..." }, "addedAt": "2026-11-08T22:30:00.121002" },
    { "song": { "id": 9,  "title": "Mưa Tháng Sáu", "...": "..." }, "addedAt": "2026-11-08T22:30:00.122003" }
  ]
}
```

**Lỗi có thể gặp:**

| Tình huống | Kết quả |
|---|---|
| Thiếu `name` / rỗng / toàn dấu cách | 400 `Name is required` |
| `name` > 100 ký tự | 400 `Name must not exceed 100 characters` |
| `description` > 300 ký tự | 400 `Description must not exceed 300 characters` |
| `isPublic` không phải `true`/`false` | 400 `Invalid value for isPublic` |
| Không gửi `songIds` | 400 `At least 1 song is required` |
| `songIds` có phần tử không phải số | 400 `Invalid value for songIds` |
| Gửi quá 200 `songIds` | 400 `Maximum 200 songs per playlist` |
| Đã có 50 playlist | 400 `Maximum 50 playlists per account` |
| 1 bài không tồn tại / chưa duyệt / chưa tới giờ / bị ẩn / bị gỡ / nghệ sĩ bị khóa | 400 `Song does not exist: 15` |
| Ảnh > 2MB | 400 `Image must not exceed 2MB` |
| Ảnh không phải JPG/PNG/WEBP | 400 `Only JPG, PNG or WEBP images are allowed` |
| File giả (đổi đuôi .jpg) / hỏng | 400 `Invalid or corrupted image file` |
| Gửi body JSON thay vì form-data | 415 (Content-Type không được hỗ trợ) |
| Chưa đăng nhập | 401 |

Sai nhiều chỗ cùng lúc ở bước kiểm tra hình thức → server chỉ trả 1 message (lỗi đầu tiên tìm thấy).

---

### 8.2. Playlist của tôi

`GET /api/playlists/me`. Thẻ API đầy đủ (gửi gì, nhận gì, mọi lỗi): E2.

- Không cần body, không có tham số.
- Trả về **mảng** (không phân trang, vì tối đa 50) mọi playlist của người đang đăng nhập, cả riêng tư lẫn công khai.
- Sắp xếp: mới tạo đứng trước (`createdAt` giảm dần, cùng thời điểm thì `id` giảm dần).
- Chưa có playlist nào → `[]`.
- Mỗi phần tử là `PlaylistSummaryResponse` (không kèm danh sách bài).

**Response 200:**

```json
[
  {
    "id": 4,
    "name": "Nhạc chạy bộ",
    "coverUrl": null,
    "isPublic": false,
    "ownerId": 21,
    "ownerName": "lan.nguyen",
    "songCount": 0,
    "createdAt": "2026-10-28T07:10:00",
    "updatedAt": "2026-11-01T18:00:00"
  },
  {
    "id": 3,
    "name": "Chill buổi tối",
    "coverUrl": "/uploads/playlists/7c1e2b9a-....jpg",
    "isPublic": true,
    "ownerId": 21,
    "ownerName": "lan.nguyen",
    "songCount": 12,
    "createdAt": "2026-10-27T22:30:00",
    "updatedAt": "2026-11-05T21:10:00"
  }
]
```

`songCount` chỉ đếm bài đang phát hành. `coverUrl` đã được tính sẵn (ảnh riêng → ảnh bài đầu → `null`).

---

### 8.3. Playlist công khai của 1 người

`GET /api/playlists/users/{userId}`, ví dụ `GET /api/playlists/users/21`. Thẻ API đầy đủ (gửi gì, nhận gì, mọi lỗi): E3.

- Dùng ở trang cá nhân của 1 người: hiện mục "Playlist công khai".
- Chỉ trả playlist công khai của tài khoản `userId`, và chỉ khi tài khoản đó đang hoạt động (ACTIVE).
- Sắp xếp giống 8.2.
- Các trường hợp trả `[]` (không báo lỗi): tài khoản không tồn tại, bị khóa, vô hiệu hóa, đã xóa, hoặc chưa có playlist công khai nào.
- `userId` không phải số → 400 `Invalid parameter: userId`.

`userId` lấy ở đâu? Từ `ownerId` của 1 playlist (bấm vào tên người tạo → mở trang của họ), hoặc từ `userId` khi đăng nhập / `id` trong `GET /api/users/me/profile` (trang của chính mình).

**Response 200:** giống 8.2 (mảng `PlaylistSummaryResponse`), nhưng toàn bộ `isPublic = true`.

---

### 8.4. Chi tiết 1 playlist

`GET /api/playlists/{playlistId}`, ví dụ `GET /api/playlists/3`. Thẻ API đầy đủ (gửi gì, nhận gì, mọi lỗi): E4.

**Các bước xử lý** (`PlaylistService.getPlaylistDetail`):

1. Tìm playlist kèm chủ playlist → không có → 400 `Playlist does not exist`
2. Người xem là chủ playlist? → Có → cho xem (bỏ qua bước 3)
3. Người xem là người khác:
   - Chủ playlist không còn `ACTIVE`? → 400 `Playlist does not exist`
   - Playlist riêng tư? → 400 `This playlist is private`
4. Lấy các bài đang phát hành theo thứ tự thêm → PlaylistDetailResponse

**Response 200:** `PlaylistDetailResponse` (ví dụ ở 8.1).

- Chủ playlist xem: `"isOwner": true`.
- Người khác xem playlist công khai: `"isOwner": false` → frontend ẩn mọi nút sửa.

**Lỗi có thể gặp:**

| Tình huống | Kết quả |
|---|---|
| Playlist không tồn tại / đã xóa | 400 `Playlist does not exist` |
| Playlist của tài khoản bị khóa (người khác xem) | 400 `Playlist does not exist` |
| Playlist riêng tư của người khác | 400 `This playlist is private` |
| `playlistId` không phải số | 400 `Invalid parameter: playlistId` |

---

### 8.5. Sửa tên, mô tả, công khai

`PUT /api/playlists/{playlistId}`. Body: JSON. Thẻ API đầy đủ (gửi gì, nhận gì, mọi lỗi): E5.

**Body** (`UpdatePlaylistRequest`):

```json
{
  "name": "Chill tối thứ 7",
  "description": "Nghe lúc đọc sách",
  "isPublic": true
}
```

| Trường | Bắt buộc | Kiểm tra | Ghi chú |
|---|---|---|---|
| `name` | Có | Không rỗng, không toàn dấu cách, ≤ 100 ký tự | |
| `description` | Không | ≤ 300 ký tự | Không gửi / `null` / `""` → xóa mô tả |
| `isPublic` | Có | `true` hoặc `false` | Bắt buộc gửi để tránh vô tình đổi công khai thành riêng tư |

> **Cẩn thận:** API này thay toàn bộ 3 thông tin cũ. Luôn gửi đủ cả 3 trường. Muốn giữ mô tả cũ → gửi lại đúng mô tả cũ. (Giống màn hình "Sửa thông tin" của Spotify: hiện sẵn dữ liệu cũ, người dùng sửa chỗ cần sửa, bấm Lưu gửi cả 3.)

**Các bước:** tìm playlist → kiểm tra chủ → gán 3 giá trị mới (tên được cắt dấu cách, mô tả rỗng → `null`) → lưu → trả chi tiết mới.
Gửi lên giống hệt dữ liệu cũ → không có gì thay đổi → `updatedAt` giữ nguyên.

**Lỗi có thể gặp:**

| Tình huống | Kết quả |
|---|---|
| Thiếu `name` / rỗng / toàn dấu cách | 400 `Name is required` |
| `name` > 100 ký tự | 400 `Name must not exceed 100 characters` |
| `description` > 300 ký tự | 400 `Description must not exceed 300 characters` |
| Thiếu `isPublic` | 400 `isPublic is required` |
| JSON sai cú pháp / `isPublic` không phải boolean | 400 `Invalid request data` |
| Playlist không tồn tại | 400 `Playlist does not exist` |
| Playlist của người khác | 403 |

Thứ tự kiểm tra: dữ liệu body (400) được kiểm tra trước quyền chủ playlist (403). Người khác gửi body sai sẽ nhận 400 chứ không phải 403.

---

### 8.6. Đổi ảnh bìa

`PUT /api/playlists/{playlistId}/cover`. Body: form-data (`multipart/form-data`). Thẻ API đầy đủ (gửi gì, nhận gì, mọi lỗi): E6.

| Key | Kiểu | Bắt buộc |
|---|---|---|
| `cover` | File | Có |

**Các bước:**

1. Tìm playlist, kiểm tra chủ (sai → 400 / 403).
2. Ghi nhớ đường dẫn ảnh cũ.
3. Kiểm tra rồi lưu ảnh mới xuống ổ đĩa.
4. `coverUrl` = ảnh mới, lưu database. Lỗi ở bước này (`catch`) thì xóa ảnh mới, giữ ảnh cũ.
5. Lưu thành công rồi mới xóa ảnh cũ khỏi ổ đĩa.
6. Trả chi tiết mới: `coverUrl` là ảnh mới, `hasCustomCover` là `true`.

**JavaScript:**

```js
const form = new FormData();
form.append("cover", file);
const { data } = await api.put(`/api/playlists/${playlistId}/cover`, form);
```

**Lỗi có thể gặp:**

| Tình huống | Kết quả |
|---|---|
| Thiếu hẳn key `cover` | 400 `File is required` |
| Có key `cover` nhưng không chọn file | 400 `Image file is required` |
| Ảnh > 2MB | 400 `Image must not exceed 2MB` |
| Không phải JPG/PNG/WEBP | 400 `Only JPG, PNG or WEBP images are allowed` |
| File giả / hỏng | 400 `Invalid or corrupted image file` |
| Playlist không tồn tại | 400 `Playlist does not exist` |
| Playlist của người khác | 403 |

---

### 8.7. Gỡ ảnh bìa

`DELETE /api/playlists/{playlistId}/cover`. Không có body. Thẻ API đầy đủ (gửi gì, nhận gì, mọi lỗi): E7.

- Xóa ảnh riêng → playlist quay về dùng ảnh bìa của bài đầu tiên (hoặc `null`).
- Thứ tự: lưu database (`cover_url = NULL`) trước, thành công mới xóa file.
- Response: chi tiết mới, `"hasCustomCover": false`.

| Tình huống | Kết quả |
|---|---|
| Playlist chưa có ảnh riêng | 400 `Playlist has no custom cover` |
| Playlist không tồn tại | 400 `Playlist does not exist` |
| Playlist của người khác | 403 |

Frontend chỉ hiện nút "Gỡ ảnh bìa" khi `hasCustomCover === true` thì sẽ không bao giờ gặp lỗi đầu tiên.

---

### 8.8. Thêm 1 bài vào playlist

`POST /api/playlists/{playlistId}/songs/{songId}`, ví dụ `POST /api/playlists/3/songs/15`. Không có body. Thẻ API đầy đủ (gửi gì, nhận gì, mọi lỗi): E8.

**Các bước** (`PlaylistService.addSong`, có `@Transactional`) — xem sơ đồ đầy đủ ở mục 5.4:

1. Tìm playlist, kiểm tra chủ → 400 `Playlist does not exist` / 403
2. Bài phải đang phát hành → 400 `Song does not exist`
3. Bài chưa có trong playlist → 400 `Song is already in this playlist`
4. Playlist chưa đủ 200 dòng → 400 `Maximum 200 songs per playlist`
5. Lưu dòng mới (`addedAt` = bây giờ → bài nằm cuối)
6. Cập nhật `updatedAt` của playlist
7. Trả chi tiết mới

**Lỗi có thể gặp:**

| Tình huống | Kết quả |
|---|---|
| Playlist không tồn tại | 400 `Playlist does not exist` |
| Playlist của người khác | 403 |
| Bài không tồn tại / chưa phát hành / bị ẩn / nghệ sĩ bị khóa | 400 `Song does not exist` |
| Bài đã có trong playlist | 400 `Song is already in this playlist` |
| Playlist đã có 200 dòng | 400 `Maximum 200 songs per playlist` |
| Bấm thêm 2 lần đúng cùng lúc (request thứ 2 bị database chặn) | 409 `Data already exists` |

---

### 8.9. Bỏ 1 bài khỏi playlist

`DELETE /api/playlists/{playlistId}/songs/{songId}`, ví dụ `DELETE /api/playlists/3/songs/15`. Không có body. Thẻ API đầy đủ (gửi gì, nhận gì, mọi lỗi): E9.

- Chỉ xóa bài khỏi playlist. Bài hát gốc vẫn còn nguyên.
- Bài đã bị ẩn vẫn bỏ được (không kiểm tra trạng thái bài).
- Bỏ hết bài vẫn được → playlist rỗng (`songs: []`, `songCount: 0`).
- Response: chi tiết mới (đã không còn bài vừa bỏ).

| Tình huống | Kết quả |
|---|---|
| Bài không nằm trong playlist | 400 `Song is not in this playlist` |
| Playlist không tồn tại | 400 `Playlist does not exist` |
| Playlist của người khác | 403 |

---

### 8.10. Xóa playlist

`DELETE /api/playlists/{playlistId}`. Không có body. Thẻ API đầy đủ (gửi gì, nhận gì, mọi lỗi): E10.

**Các bước** (`PlaylistService.deletePlaylist`, có `@Transactional`):

1. Tìm playlist, kiểm tra chủ
2. Xóa mọi dòng của playlist trong `playlist_songs` (phải xóa trước vì khóa ngoại)
3. Xóa playlist
4. Gửi ngay các câu DELETE xuống MySQL (flush) → nếu lỗi thì lỗi ở đây, ảnh chưa bị xóa oan
5. Xóa file ảnh bìa riêng (nếu có)

**Response 200:**

```json
{ "message": "Playlist deleted" }
```

| Tình huống | Kết quả |
|---|---|
| Playlist không tồn tại / đã xóa rồi | 400 `Playlist does not exist` |
| Playlist của người khác | 403 |

---

## 9. CẤU TRÚC JSON TRẢ VỀ

### 9.1. `PlaylistSummaryResponse` — 1 ô playlist trong danh sách

Dùng ở `GET /api/playlists/me` và `GET /api/playlists/users/{userId}`.

| Trường | Kiểu | Có thể null | Ý nghĩa |
|---|---|---|---|
| `id` | number | Không | Id playlist |
| `name` | string | Không | Tên playlist |
| `coverUrl` | string | Có | Ảnh bìa đã tính sẵn (ảnh riêng → ảnh bài đầu → `null`). Đường dẫn tương đối, ghép `BASE_URL` |
| `isPublic` | boolean | Không | `true` công khai, `false` riêng tư |
| `ownerId` | number | Không | Id chủ playlist |
| `ownerName` | string | Không | `username` của chủ playlist (không phải email, không phải họ tên) |
| `songCount` | number | Không | Số bài đang phát hành |
| `createdAt` | string | Không | Thời điểm tạo, giờ Việt Nam, dạng `2026-11-08T22:30:00` (có thể kèm phần lẻ giây) |
| `updatedAt` | string | Không | Lần thay đổi gần nhất |

**Không có** `description`, `hasCustomCover`, `isOwner`, `songs` (muốn có → gọi API chi tiết).
Vì sao tách 2 loại response? Danh sách 50 playlist mà kèm cả bài hát của từng playlist thì JSON rất nặng, trong khi màn hình danh sách không cần tới bài hát.

### 9.2. `PlaylistDetailResponse` — chi tiết 1 playlist

Dùng ở API chi tiết và mọi API tạo/sửa (8.1, 8.4 → 8.9).

| Trường | Kiểu | Có thể null | Ý nghĩa |
|---|---|---|---|
| `id` | number | Không | |
| `name` | string | Không | |
| `description` | string | Có | Mô tả, `null` nếu không có |
| `coverUrl` | string | Có | Giống 9.1 |
| `hasCustomCover` | boolean | Không | `true` = đang dùng ảnh riêng → hiện nút "Gỡ ảnh bìa" |
| `isPublic` | boolean | Không | |
| `ownerId` | number | Không | |
| `ownerName` | string | Không | |
| `isOwner` | boolean | Không | Người đang xem là chủ → hiện các nút sửa |
| `songCount` | number | Không | = số phần tử của `songs` |
| `createdAt` | string | Không | |
| `updatedAt` | string | Không | |
| `songs` | array | Không (có thể `[]`) | Các bài đang phát hành, đúng thứ tự (thêm trước đứng trước) |

### 9.3. `PlaylistSongResponse` — 1 phần tử của `songs`

| Trường | Kiểu | Ý nghĩa |
|---|---|---|
| `song` | `SongResponse` | Thông tin bài hát, giống hệt các API bài hát khác (`GET /api/songs`...) → dùng lại được component hiển thị bài |
| `addedAt` | string | Lúc bài được thêm vào playlist ("Ngày thêm") |

### 9.4. `SongResponse` (của module Song, nhắc lại cho tiện)

| Trường | Kiểu | Có thể null | Ghi chú |
|---|---|---|---|
| `id` | number | Không | |
| `title` | string | Không | |
| `audioUrl` | string | Không | Ghép `BASE_URL` để phát |
| `coverUrl` | string | Có | |
| `canvasUrl` | string | Có | Video nền ngắn của bài |
| `durationSeconds` | number | Không | VD `215` → hiển thị `3:35` |
| `playCount` | number | Không | Lượt nghe |
| `releaseAt` | string | Không | |
| `artistId` | number | Không | |
| `artistName` | string | Không | |
| `featuredArtists` | `{ id, artistName }[]` | Không (có thể `[]`) | Đã tự bỏ người feat bị khóa |
| `genreId` | number | Có | Bài cũ có thể `null` |
| `genreName` | string | Có | |

### 9.5. Về tên trường bắt đầu bằng `is` / `has`

Tên trường JSON là `isPublic`, `isOwner`, `hasCustomCover` (giữ nguyên chữ `is`/`has`). Không phải `public`, `owner`, `customCover`. Frontend phải viết **đúng chính xác** (phân biệt hoa thường).

---

## 10. XỬ LÝ LỖI

### 10.1. Định dạng chung

Mọi lỗi đều trả JSON:

```json
{ "message": "Playlist does not exist" }
```

Message viết tiếng Anh, cố định → frontend so sánh chuỗi để dịch sang tiếng Việt (bảng 10.3).

### 10.2. Mã HTTP

| Mã | Khi nào |
|---|---|
| 200 | Thành công (kể cả tạo mới) |
| 400 | Dữ liệu sai, vi phạm quy tắc nghiệp vụ, playlist không tồn tại / riêng tư |
| 401 | Chưa đăng nhập, token sai / hết hạn, bị đăng nhập ở nơi khác |
| 403 | Sửa / xóa playlist của người khác |
| 409 | 2 request thêm cùng 1 bài vào cùng 1 playlist đúng cùng lúc |
| 413 | File vượt giới hạn upload tổng của server (100MB) |
| 415 | Gửi JSON vào API cần form-data |
| 429 | Gửi quá 100 request / 60 giây |
| 500 | Lỗi không lường trước (bug) |

### 10.3. Bảng message và gợi ý dịch cho frontend

| Message | Mã | API | Gợi ý tiếng Việt |
|---|---|---|---|
| `Name is required` | 400 | Tạo, Sửa | Vui lòng nhập tên playlist |
| `Name must not exceed 100 characters` | 400 | Tạo, Sửa | Tên playlist tối đa 100 ký tự |
| `Description must not exceed 300 characters` | 400 | Tạo, Sửa | Mô tả tối đa 300 ký tự |
| `isPublic is required` | 400 | Sửa | Vui lòng chọn công khai hoặc riêng tư |
| `Invalid value for isPublic` | 400 | Tạo | Giá trị công khai không hợp lệ |
| `At least 1 song is required` | 400 | Tạo | Vui lòng chọn ít nhất 1 bài hát |
| `Invalid value for songIds` | 400 | Tạo | Danh sách bài hát không hợp lệ |
| `Maximum 200 songs per playlist` | 400 | Tạo, Thêm bài | Playlist chỉ chứa tối đa 200 bài |
| `Maximum 50 playlists per account` | 400 | Tạo | Bạn chỉ tạo được tối đa 50 playlist |
| `Song does not exist: <id>` | 400 | Tạo | Có bài hát không còn khả dụng, vui lòng chọn lại |
| `Song does not exist` | 400 | Thêm bài | Bài hát không còn khả dụng |
| `Song is already in this playlist` | 400 | Thêm bài | Bài hát đã có trong playlist |
| `Song is not in this playlist` | 400 | Bỏ bài | Bài hát không có trong playlist |
| `Playlist does not exist` | 400 | Mọi API theo id | Playlist không tồn tại |
| `This playlist is private` | 400 | Chi tiết | Playlist này đang ở chế độ riêng tư |
| `Playlist has no custom cover` | 400 | Gỡ ảnh | Playlist chưa có ảnh bìa riêng |
| `File is required` | 400 | Đổi ảnh | Vui lòng chọn ảnh |
| `Image file is required` | 400 | Đổi ảnh | Vui lòng chọn ảnh |
| `Image must not exceed 2MB` | 400 | Tạo, Đổi ảnh | Ảnh tối đa 2MB |
| `Only JPG, PNG or WEBP images are allowed` | 400 | Tạo, Đổi ảnh | Chỉ hỗ trợ ảnh JPG, PNG, WEBP |
| `Invalid or corrupted image file` | 400 | Tạo, Đổi ảnh | File ảnh không hợp lệ hoặc bị hỏng |
| `Invalid request data` | 400 | Sửa | Dữ liệu gửi lên không hợp lệ |
| `Invalid parameter: playlistId` (`songId`, `userId`) | 400 | Mọi API có id | Đường dẫn không hợp lệ |
| `User does not exist` | 400 | Tạo | (Gần như không xảy ra) Tài khoản không tồn tại |
| `You do not have permission to access this resource` | 403 | Mọi API sửa | Bạn không có quyền sửa playlist này |
| `Data already exists` | 409 | Thêm bài | Bài hát đã có trong playlist |
| `File is too large` | 413 | Tạo, Đổi ảnh | File quá lớn |
| `Unauthorized, please login` | 401 | Mọi API | Vui lòng đăng nhập lại |
| `Your session has ended. Your account may have been logged in on another device` | 401 | Mọi API | Phiên đăng nhập đã kết thúc (tài khoản đăng nhập ở nơi khác) |
| `Too many requests. Please try again in N seconds` | 429 | Mọi API | Thao tác quá nhanh, thử lại sau N giây |

Message `Song does not exist: <id>` có số ở cuối → so sánh bằng `startsWith("Song does not exist")`.

---

## PHẦN E — TỪ ĐIỂN API: 10 THẺ, MỖI API 1 THẺ

Phần này dành cho bạn làm frontend web, bạn làm mobile và tester.

Mỗi API có 1 "thẻ". Thẻ ghi đủ những gì cần biết để gọi API đó: gửi gì, nhận gì, lỗi nào có thể gặp và giao diện nên xử lý thế nào.

| Muốn biết thêm | Đọc ở |
|---|---|
| Vì sao luật nghiệp vụ lại như vậy | Phần B |
| Code xử lý viết ra sao | Phần C |
| Ghép API vào web | Phần W |
| Ghép API vào app điện thoại | Phần M |

Thứ tự các thẻ:

| Nhóm | Thẻ | Ai gọi được |
|---|---|---|
| Tạo và xem | E1 → E4 | Mọi tài khoản đã đăng nhập (E4: playlist riêng tư thì chỉ chủ xem được) |
| Sửa | E5 → E9 | Chỉ chủ playlist |
| Xóa | E10 | Chỉ chủ playlist |

### E0. Những điều chung cho cả 10 API

#### E0.1. Địa chỉ server và token

| Môi trường | Base URL |
|---|---|
| Máy chủ thật (VPS) | `http://157.66.100.87:8080` |
| Backend chạy trên máy của bạn | `http://localhost:8080` |
| App chạy trên máy ảo hoặc điện thoại thật | Xem M2 của `docs/user.md` |

**Cả 10 API đều cần đăng nhập.** Request nào cũng phải có header:

```http
Authorization: Bearer <token>
```

Token lấy từ API đăng nhập của module User (`POST /api/auth/login`, xem `docs/user.md` E3).

Mọi role (`USER`, `ARTIST`, `ADMIN`) đều có playlist và dùng được cả 10 API. Không có API nào dành riêng cho Admin: Admin cũng không sửa được playlist của người khác.

Id của người gọi luôn lấy từ token. Không API nào nhận "tôi là ai" từ frontend, nên không ai giả làm người khác được.

> **Cẩn thận:** Máy chủ hiện chạy `http`, chưa có `https`. Web chạy trên Vercel (`https`) sẽ bị trình duyệt chặn khi gọi API và khi tải ảnh bìa, file nhạc. Cách xử lý: `docs/user.md` W1.3 và `docs/song.md` W1.3. App mobile bản cài thật: M3 của `docs/user.md`.

#### E0.2. Ba kiểu gửi dữ liệu lên

| Kiểu | Dùng ở | Cách gửi |
|---|---|---|
| Không có body | E2, E3, E4, E7, E8, E9, E10 | Chỉ cần đường dẫn và token. Mã playlist, mã bài nằm ngay trên đường dẫn |
| JSON | E5 | Header `Content-Type: application/json`, body là JSON |
| form-data | E1, E6 | Dùng `FormData`, không tự đặt `Content-Type` (để thư viện tự điền) |

E1 dùng form-data (không phải JSON) vì có thể gửi kèm file ảnh bìa. Danh sách bài (`songIds`) gửi bằng cách lặp lại key: `songIds=15`, `songIds=22`, mỗi lần 1 id, đúng thứ tự muốn xếp.

Mã trên đường dẫn (`{playlistId}`, `{songId}`, `{userId}`) phải là số. Gõ chữ thì nhận 400 `Invalid parameter: <tên>`.

#### E0.3. Dữ liệu trả về

Khi thành công (mã 200, kể cả khi tạo mới), server trả 1 trong 3 kiểu:

| Kiểu | Gặp ở | Gồm |
|---|---|---|
| Chi tiết playlist (`PlaylistDetailResponse`) | E1, E4 → E9 | Thông tin playlist kèm danh sách bài. Các trường: bảng ở E1 |
| Mảng ô playlist (`PlaylistSummaryResponse[]`) | E2, E3 | Mỗi ô: thông tin ngắn, không kèm bài. Các trường: bảng ở E2 |
| Câu thông báo `{ "message": "..." }` | E10 | `Playlist deleted` |

Mọi API sửa (E5 → E9) đều trả về luôn chi tiết mới nhất. Frontend chỉ cần thay dữ liệu đang hiện bằng response, không phải gọi lại E4.

Khi thất bại (mọi mã khác 200), server luôn trả đúng 1 dạng:

```json
{ "message": "..." }
```

Về câu `message`:

- Message là tiếng Anh, cố định từng chữ. Frontend so sánh đúng chuỗi để chọn câu tiếng Việt hiển thị. Câu tiếng Việt gợi ý: bảng W5.3.
- Vài message có phần thay đổi: `Song does not exist: <id>` (E1), `Invalid parameter: <tên>`, `Invalid value for <tên trường>`, `Too many requests ...`. So khớp bằng biểu thức chính quy (W5.1).
- `Song does not exist` (E8) và `Song does not exist: 22` (E1) là 2 message khác nhau.
- Trường không có giá trị vẫn có mặt trong JSON với giá trị `null` (ví dụ `"description": null`, `"coverUrl": null`). Frontend phải xử lý `null`.
- Tên trường viết đúng `isPublic`, `isOwner`, `hasCustomCover` (giữ chữ `is`, `has` ở đầu). Không phải `public`, `owner`, `customCover`.

#### E0.4. Ý nghĩa các mã trạng thái (status code)

| Mã | Nghĩa trong module Playlist | Frontend làm gì |
|---|---|---|
| 200 | Thành công | Xử lý dữ liệu trả về |
| 400 | Dữ liệu sai mẫu, vi phạm luật (50 playlist, 200 bài...), playlist không tồn tại, playlist riêng tư của người khác | Hiện câu tiếng Việt tương ứng message |
| 401 | Chưa đăng nhập, hoặc token hết hiệu lực | Xóa token, về trang đăng nhập |
| 403 | Sửa, xóa playlist không phải của mình | Ẩn các nút sửa (dựa vào `isOwner`) |
| 409 | Bấm thêm 1 bài 2 lần đúng cùng lúc | Coi như bài đã có trong playlist |
| 413 | File quá lớn (hơn 100MB) | Báo chọn ảnh nhỏ hơn |
| 415 | Gửi JSON vào API cần form-data (E1, E6) | Lỗi code frontend |
| 429 | Gửi quá nhiều request | Đọc header `Retry-After` (số giây), khóa nút đúng chừng đó giây |
| 500 | Lỗi máy chủ | Báo "hệ thống gặp sự cố", báo backend |
| Không có mã nào | Lỗi mạng: mất mạng, sai địa chỉ, máy chủ tắt, bị chặn `http` | Báo "Không kết nối được máy chủ" |

Lưu ý: xem playlist riêng tư của người khác nhận 400 `This playlist is private`, không phải 403. 403 chỉ dành cho việc sửa, xóa playlist của người khác.

#### E0.5. Lỗi chung, API nào cũng có thể gặp

Các lỗi dưới đây không lặp lại trong từng thẻ. Mỗi thẻ chỉ liệt kê lỗi riêng của API đó.

| Mã | `message` | Gặp ở | Khi nào | Giao diện nên làm |
|---|---|---|---|---|
| 400 | `Invalid request data` | E5 (API duy nhất gửi JSON) | JSON sai cú pháp, thiếu body, `isPublic` không phải `true` / `false` | Lỗi code frontend: kiểm tra lại JSON gửi đi |
| 401 | `Unauthorized, please login` | Mọi API | Không gửi token, token sai hoặc hết hạn (24 giờ), hoặc tài khoản bị chủ dự án thu hồi quyền vào web | Xóa token, về trang đăng nhập |
| 401 | `Your session has ended. Your account may have been logged in on another device` | Mọi API | Phiên đã bị thay hoặc xóa: đăng nhập ở nơi khác, đã đăng xuất, bị Admin khóa, vừa đổi mật khẩu / email | Xóa token, báo cho người dùng, về trang đăng nhập |
| 429 | `Too many requests. Please try again in N seconds` | Mọi API | Quá 100 request / 60 giây trên 1 tài khoản, tính chung mọi module | Đọc header `Retry-After`, khóa nút đúng số giây |
| 500 | `Internal server error` | Mọi API | Lỗi phía máy chủ (bug, MySQL / Redis không chạy) | Báo "hệ thống gặp sự cố", báo backend kèm thời điểm và API bị lỗi |

#### E0.6. Ngày giờ

- `createdAt`, `updatedAt`, `addedAt` (và `releaseAt` của bài hát) là giờ Việt Nam, dạng `2026-11-08T22:30:00`: năm-tháng-ngày, chữ `T`, giờ:phút:giây.
- Không có `Z`, không có `+07:00`. Có thể có phần lẻ giây, ví dụ `2026-11-08T22:30:00.118204`.
- Hiển thị: dùng thẳng, không cộng trừ 7 tiếng. Hàm đổi sẵn: `formatDateTime` ở `docs/song.md` W4.
- Module Playlist không có API nào nhận ngày giờ gửi lên.

#### E0.7. Ảnh bìa và file nhạc (không phải API)

`coverUrl` của playlist, `audioUrl` và `coverUrl` của bài hát là đường dẫn tương đối:

| Đường dẫn | Là gì |
|---|---|
| `/uploads/playlists/<tên ngẫu nhiên>.jpg` (hoặc `.png`, `.webp`) | Ảnh bìa riêng của playlist |
| `/uploads/songs/covers/<tên ngẫu nhiên>.jpg` | Ảnh bìa của bài hát (playlist dùng làm ảnh dự phòng) |
| `/uploads/songs/audio/<tên ngẫu nhiên>.mp3` | File nhạc |

Mở bằng cách ghép base URL, không cần token, không tính vào giới hạn 100 request:

```js
const src = BASE_URL + playlist.coverUrl;   // http://157.66.100.87:8080/uploads/playlists/7c1e....jpg
```

`coverUrl` của playlist là `null` thì hiện **ảnh mặc định** (ví dụ nốt nhạc trên nền xám). Hàm `mediaUrl` (`docs/song.md` W4) đã trả `null` khi đường dẫn là `null`.

#### E0.8. Ai được làm gì với 1 playlist

| Việc | Chủ playlist | Người khác, playlist công khai | Người khác, playlist riêng tư |
|---|---|---|---|
| Thấy trong danh sách (E2 / E3) | Được (E2) | Được (E3) | Không (không có trong E3) |
| Mở chi tiết, nghe (E4) | Được | Được | Không: 400 `This playlist is private` |
| Sửa, đổi / gỡ ảnh, thêm / bỏ bài, xóa (E5 → E10) | Được | Không: 403 | Không: 403 |

Thêm 1 điều: chủ playlist bị khóa / vô hiệu hóa / xóa tài khoản thì người khác không thấy (E3 trả `[]`) và không mở được (E4 báo `Playlist does not exist`) mọi playlist của họ, kể cả công khai. Mở khóa lại thì tất cả tự hiện lại.

Frontend biết người đang xem có phải chủ không nhờ trường `isOwner` trong chi tiết playlist.

#### E0.9. Cách đọc 1 thẻ API

| Phần của thẻ | Cho biết |
|---|---|
| Tiêu đề và dòng ngay dưới | Số thẻ, tên chức năng, method và đường dẫn |
| Bảng thông tin | Ai gọi được, chỗ đọc thêm |
| Gửi lên | Mã trên đường dẫn, body JSON hoặc form-data, kèm luật từng trường |
| Thành công | Ví dụ JSON trả về, ý nghĩa từng trường |
| Lỗi riêng | Lỗi của riêng API này: mã, message, khi nào gặp, giao diện nên làm gì. Lỗi chung xem E0.5 |
| Server làm gì | Các bước xử lý bên trong và dữ liệu nào bị thay đổi |
| Thử nhanh | Lệnh `curl` để gọi thử |
| Lưu ý cho frontend | Những chỗ dễ làm sai |

Về lệnh `curl`:

- Chạy được trong Git Bash (Windows) và Terminal (macOS, Linux).
- Ai không quen dòng lệnh thì dùng Postman với đúng method, đường dẫn, header, body như trong thẻ (N6, mục 12).
- Chạy trước 1 dòng `TOKEN=<dán token vào đây>`. Muốn thử lỗi 403 thì cần token của 2 tài khoản khác nhau.
- Các ví dụ dùng playlist số 3 của Lan (tài khoản 21) và các bài 15, 22, 9. Đổi sang số có thật trong database của bạn.

---

### E1. Tạo playlist

`POST /api/playlists`

| Mục | Thông tin |
|---|---|
| Ai gọi được | Mọi tài khoản đã đăng nhập (`USER`, `ARTIST`, `ADMIN`) |
| Token | Cần: header `Authorization: Bearer <token>` |
| Giới hạn | 100 request / 60 giây / tài khoản (tính chung mọi module) |
| Đọc thêm | Nghiệp vụ: mục 7.1, 7.2, 7.3, 8.1. Code: `PlaylistController.createPlaylist` → `PlaylistService.createPlaylist` (C9, C14) |

#### Gửi lên

Body form-data (`multipart/form-data`), không phải JSON:

| Key | Loại | Bắt buộc | Luật |
|---|---|---|---|
| `name` | chữ | Có | 1–100 ký tự, không được rỗng hoặc toàn dấu cách. Server cắt dấu cách 2 đầu. Được trùng tên playlist khác |
| `description` | chữ | Không | Tối đa 300 ký tự. Rỗng hoặc toàn dấu cách thì lưu `null` |
| `isPublic` | chữ | Không | `true` hoặc `false`. Không gửi = `false` (riêng tư) |
| `songIds` | chữ (số) | Có | Mã bài hát (lấy từ API tìm kiếm của module Song). Nhiều bài thì lặp lại key này, mỗi lần 1 id, đúng thứ tự muốn xếp. 1 đến 200 bài, mọi bài phải đang phát hành |
| `cover` | file | Không | Ảnh bìa JPG, PNG hoặc WEBP, tối đa 2MB, phải là ảnh thật. Không gửi = dùng ảnh của bài đầu tiên |

#### Thành công

Mã 200, trả về:

```json
{
  "id": 3,
  "name": "Chill buổi tối",
  "description": "Nghe trước khi ngủ",
  "coverUrl": "/uploads/songs/covers/9b1c4d7f-2e3a-4b5c-8d6e-7f8091a2b3c4.jpg",
  "hasCustomCover": false,
  "isPublic": false,
  "ownerId": 21,
  "ownerName": "lan.nguyen",
  "isOwner": true,
  "songCount": 2,
  "createdAt": "2026-11-08T22:30:00.118204",
  "updatedAt": "2026-11-08T22:30:00.118204",
  "songs": [
    {
      "song": {
        "id": 15,
        "title": "Chiều Mưa",
        "audioUrl": "/uploads/songs/audio/3f2a9c1e-8b7d-4e21-9c3a-1f5b6d7e8a90.mp3",
        "coverUrl": "/uploads/songs/covers/9b1c4d7f-2e3a-4b5c-8d6e-7f8091a2b3c4.jpg",
        "canvasUrl": null,
        "durationSeconds": 215,
        "playCount": 1024,
        "releaseAt": "2026-10-12T16:30:00",
        "artistId": 5,
        "artistName": "Mây Chiều",
        "featuredArtists": [
          {
            "id": 12,
            "artistName": "Sóng Nhỏ"
          }
        ],
        "genreId": 24,
        "genreName": "Chill"
      },
      "addedAt": "2026-11-08T22:30:00.120001"
    },
    {
      "song": {
        "id": 22,
        "title": "Phố Đêm",
        "audioUrl": "/uploads/songs/audio/0c4e1a7b-5d2f-4a8e-b9c1-3e6f7a8b9c0d.mp3",
        "coverUrl": null,
        "canvasUrl": null,
        "durationSeconds": 198,
        "playCount": 310,
        "releaseAt": "2026-10-20T08:00:00",
        "artistId": 8,
        "artistName": "Gió Sớm",
        "featuredArtists": [],
        "genreId": 5,
        "genreName": "Ballad"
      },
      "addedAt": "2026-11-08T22:30:00.121002"
    }
  ]
}
```

Chi tiết playlist vừa tạo (`PlaylistDetailResponse`). Ví dụ trên tạo với 2 bài 15, 22, không gửi ảnh nên `coverUrl` là ảnh của bài 15. Ý nghĩa từng trường:

| Trường | Kiểu | Ý nghĩa |
|---|---|---|
| `id` | số | Mã playlist. Dùng để gọi các API khác (`{playlistId}`) |
| `name` | chuỗi | Tên playlist (server đã cắt dấu cách 2 đầu) |
| `description` | chuỗi hoặc `null` | Mô tả. `null` khi không có (gửi rỗng cũng thành `null`) |
| `coverUrl` | chuỗi hoặc `null` | Ảnh bìa đã tính sẵn: ảnh riêng → không có thì ảnh của bài đầu tiên → vẫn không có thì `null` (hiện ảnh mặc định). Hiện bằng `BASE_URL + coverUrl` (E0.7) |
| `hasCustomCover` | true / false | `true` khi đang dùng ảnh riêng do chủ tải lên. Chỉ hiện nút "Gỡ ảnh bìa" khi `true` |
| `isPublic` | true / false | `true` công khai, `false` riêng tư |
| `ownerId` | số | Mã tài khoản chủ playlist. Mở trang cá nhân của chủ bằng E3 |
| `ownerName` | chuỗi | `username` của chủ playlist (không phải email, không phải họ tên) |
| `isOwner` | true / false | Người đang xem có phải chủ không. `false` thì ẩn mọi nút sửa |
| `songCount` | số | Số bài trong `songs` (chỉ bài đang phát hành) |
| `createdAt` | chuỗi | Lúc tạo, giờ Việt Nam (E0.6). Không bao giờ đổi |
| `updatedAt` | chuỗi | Lần thay đổi gần nhất: sửa thông tin, đổi / gỡ ảnh, thêm / bỏ bài |
| `songs` | mảng | Các bài đang phát hành, đúng thứ tự (thêm trước đứng trước). Mỗi phần tử `{ song, addedAt }`. Có thể là `[]` |
| `songs[i].song` | object | 1 bài hát (`SongResponse`), giống hệt các API bài hát. Ý nghĩa từng trường: `docs/song.md` E1 |
| `songs[i].addedAt` | chuỗi | Lúc bài được thêm vào playlist (cột "Ngày thêm") |

#### Lỗi riêng

| Mã | `message` | Khi nào | Giao diện nên làm |
|---|---|---|---|
| 400 | `Name is required` | Thiếu `name`, hoặc chỉ toàn dấu cách | Báo đỏ ô tên playlist |
| 400 | `Name must not exceed 100 characters` | `name` dài hơn 100 ký tự (đếm cả dấu cách 2 đầu, vì kiểm tra trước khi cắt) | Hiện bộ đếm x/100 dưới ô tên |
| 400 | `Description must not exceed 300 characters` | `description` dài hơn 300 ký tự | Hiện bộ đếm x/300 dưới ô mô tả |
| 400 | `Invalid value for <tên trường>` | `Invalid value for isPublic`: `isPublic` không đọc được thành đúng / sai (ví dụ `abc`). `Invalid value for songIds`: có 1 `songIds` không phải số (ví dụ gửi cả mảng `[15,22]` vào 1 key) | Lỗi code frontend: `isPublic` phải là `true` / `false`, mỗi `songIds` phải là 1 số |
| 400 | `At least 1 song is required` | Không gửi `songIds`, hoặc mọi `songIds` đều là ô trống | Khóa nút Tạo khi chưa chọn bài nào |
| 400 | `Maximum 200 songs per playlist` | Gửi hơn 200 `songIds` | Không cho chọn thêm khi đã đủ 200 |
| 400 | `Maximum 50 playlists per account` | Tài khoản đã có 50 playlist (đếm cả riêng tư lẫn công khai) | Khóa nút Tạo playlist khi đã có 50 |
| 400 | `Song does not exist: <id>` | Có bài không tồn tại hoặc không đang phát hành (chưa duyệt, chưa tới giờ, bị ẩn, bị gỡ, đã xóa, nghệ sĩ bị khóa). Server báo id đầu tiên bị lỗi, theo thứ tự gửi, ví dụ `Song does not exist: 22` | Bỏ bài có id đó khỏi danh sách đã chọn, cho bấm Tạo lại |
| 400 | `Image must not exceed 2MB` | Ảnh lớn hơn 2MB | Kiểm tra dung lượng trước khi gửi |
| 400 | `Only JPG, PNG or WEBP images are allowed` | Loại file khai báo không phải `image/jpeg`, `image/png`, `image/webp` (ví dụ ảnh HEIC của iPhone, GIF) | Kiểm tra loại ảnh trước khi gửi |
| 400 | `Invalid or corrupted image file` | Khai báo là ảnh nhưng nội dung không phải ảnh thật (ví dụ đổi đuôi file PDF thành `.jpg`), hoặc ảnh hỏng | Báo chọn ảnh khác |
| 400 | `User does not exist` | Hiếm: tài khoản vừa bị xóa khỏi database đúng lúc gửi | Gần như không gặp. Đăng xuất, đăng nhập lại |
| 413 | `File is too large` | File lớn hơn 100MB, hoặc cả request lớn hơn 110MB (giới hạn chung của máy chủ). Ảnh lớn hơn 2MB nhưng dưới 100MB thì nhận lỗi `Image must not exceed 2MB` ở trên | Kiểm tra dung lượng trước khi gửi (ảnh tối đa 2MB) |
| 415 | `(message tiếng Anh do Spring tạo)` | Gửi JSON thay vì form-data | Lỗi code frontend: phải gửi `FormData` |
| 500 | `Internal server error` | Máy chủ không ghi được file ảnh xuống ổ đĩa (hiếm, ví dụ ổ đĩa đầy) | Báo backend kèm thời điểm và API bị lỗi |

Sai nhiều chỗ cùng lúc thì server chỉ báo 1 message (lỗi đầu tiên nó gặp).

Lỗi chung của mọi API (401, 429, 500): xem E0.5.

#### Server làm gì

1. Kiểm tra mẫu từng ô (tên, mô tả, có ít nhất 1 bài, tối đa 200 bài). Sai thì dừng, chỉ báo 1 lỗi.
2. Đếm số playlist của người gọi: đủ 50 thì dừng.
3. Làm sạch `songIds`: bỏ id trùng, bỏ ô trống, giữ thứ tự gửi (`[15, 22, 15, 9]` thành `[15, 22, 9]`). Rỗng thì báo `At least 1 song is required`.
4. Hỏi MySQL 1 câu cho cả danh sách: bài nào đang phát hành? Thiếu bài nào thì báo id của bài đó.
5. 3 bước trên chỉ đọc database, chưa lưu file nào. Có ảnh bìa thì giờ mới kiểm tra và lưu ảnh xuống ổ đĩa.
6. Lưu playlist (`isPublic` không gửi thì `false`), rồi lưu từng dòng `playlist_songs` theo đúng thứ tự.
7. Đọc lại danh sách bài đang phát hành, trả chi tiết playlist.
8. Lỗi ở bước 6–7: xóa ảnh bìa vừa lưu rồi báo lỗi (không để lại file "mồ côi").

Dữ liệu thay đổi:

- Ổ đĩa: thêm 1 ảnh trong `uploads/playlists/` (nếu có gửi ảnh).
- MySQL: thêm 1 dòng `playlists`, thêm 1 dòng `playlist_songs` cho mỗi bài.

#### Thử nhanh

Chạy trước 1 dòng `TOKEN=<token của bạn>`, rồi:

```bash
curl -X POST "http://157.66.100.87:8080/api/playlists" \
  -H "Authorization: Bearer $TOKEN" \
  -F "name=Chill buổi tối" \
  -F "description=Nghe trước khi ngủ" \
  -F "isPublic=false" \
  -F "songIds=15" \
  -F "songIds=22" \
  -F "cover=@bia.jpg;type=image/jpeg"
```

#### Lưu ý cho frontend

- Gửi bằng `FormData`, không tự đặt header `Content-Type` (W3, M3).
- Mảng bài hát gửi bằng cách gọi `form.append("songIds", id)` cho từng bài. Không gửi `JSON.stringify([...])`.
- Thứ tự `songIds` gửi lên chính là thứ tự bài trong playlist. Sau này không đổi được thứ tự (chưa có API kéo thả).
- Có gửi key `cover` nhưng file rỗng (0 byte) thì server bỏ qua, coi như không có ảnh, không báo lỗi.
- `isPublic` nhận cả `on`, `yes`, `1` (là `true`) và `off`, `no`, `0` (là `false`). Nên gửi đúng `true` / `false` cho dễ đọc.
- Gặp `Song does not exist: <id>`: lấy số ở cuối message, bỏ bài đó khỏi danh sách đã chọn rồi cho bấm Tạo lại (W6.2).
- Khóa nút Tạo trong lúc chờ: bấm 2 lần sẽ tạo 2 playlist giống nhau.
- Response đã là chi tiết đầy đủ: chuyển thẳng sang trang chi tiết, không cần gọi E4.

---

### E2. Playlist của tôi

`GET /api/playlists/me`

| Mục | Thông tin |
|---|---|
| Ai gọi được | Mọi tài khoản đã đăng nhập (`USER`, `ARTIST`, `ADMIN`) |
| Token | Cần: header `Authorization: Bearer <token>` |
| Giới hạn | 100 request / 60 giây / tài khoản (tính chung mọi module) |
| Đọc thêm | Nghiệp vụ: mục 7.6, 8.2. Code: `PlaylistController.getMyPlaylists` → `PlaylistService.getMyPlaylists` (C10, C14) |

#### Gửi lên

Không gửi gì thêm, chỉ cần token.

#### Thành công

Mã 200, trả về:

```json
[
  {
    "id": 4,
    "name": "Nhạc chạy bộ",
    "coverUrl": null,
    "isPublic": false,
    "ownerId": 21,
    "ownerName": "lan.nguyen",
    "songCount": 0,
    "createdAt": "2026-10-28T07:10:00",
    "updatedAt": "2026-11-01T18:00:00"
  },
  {
    "id": 3,
    "name": "Chill buổi tối",
    "coverUrl": "/uploads/playlists/7c1e2b9a-3d4f-4a5b-8c6d-9e0f1a2b3c4d.jpg",
    "isPublic": true,
    "ownerId": 21,
    "ownerName": "lan.nguyen",
    "songCount": 12,
    "createdAt": "2026-10-27T22:30:00",
    "updatedAt": "2026-11-05T21:10:00.502114"
  }
]
```

Mảng mọi playlist của người gọi, cả riêng tư lẫn công khai, mới tạo đứng trước. Không phân trang (tối đa 50). Chưa có playlist nào thì trả `[]`. Mỗi phần tử là 1 `PlaylistSummaryResponse`, không kèm danh sách bài:

| Trường | Kiểu | Ý nghĩa |
|---|---|---|
| `id` | số | Mã playlist. Bấm vào ô thì mở chi tiết bằng E4 |
| `name` | chuỗi | Tên playlist |
| `coverUrl` | chuỗi hoặc `null` | Ảnh bìa đã tính sẵn, giống E1. `null` thì hiện ảnh mặc định |
| `isPublic` | true / false | `false` thì hiện biểu tượng ổ khóa |
| `ownerId` | số | Mã chủ playlist |
| `ownerName` | chuỗi | `username` của chủ playlist |
| `songCount` | số | Số bài đang phát hành trong playlist |
| `createdAt` | chuỗi | Lúc tạo |
| `updatedAt` | chuỗi | Lần thay đổi gần nhất |

#### Lỗi riêng

API này không có lỗi riêng.

Lỗi chung của mọi API (401, 429, 500): xem E0.5.

#### Server làm gì

1. Lấy id người gọi từ token (không nhận id từ frontend).
2. Lấy mọi playlist của người đó kèm tên chủ trong 1 câu SQL, sắp xếp `createdAt` giảm dần (cùng lúc thì `id` giảm dần).
3. Với từng playlist: đếm số bài đang phát hành, tìm ảnh bìa (ảnh riêng, không có thì ảnh của bài đang phát hành đầu tiên).

Dữ liệu thay đổi: không có.

#### Thử nhanh

Chạy trước 1 dòng `TOKEN=<token của bạn>`, rồi:

```bash
curl -X GET "http://157.66.100.87:8080/api/playlists/me" \
  -H "Authorization: Bearer $TOKEN"
```

#### Lưu ý cho frontend

- Gọi 1 lần sau khi đăng nhập, cất vào chỗ dùng chung (W5.4): thanh bên "Playlist của tôi" và menu "Thêm vào playlist" cùng dùng danh sách này.
- Không có `description`, `hasCustomCover`, `isOwner`, `songs`. Cần thì gọi E4.
- `songCount` chỉ đếm bài đang phát hành. Playlist có bài bị ẩn vẫn có thể đang chiếm nhiều chỗ hơn số này (giới hạn 200 đếm cả bài bị ẩn, E8).
- Hiển thị đúng thứ tự server trả, không tự sắp xếp lại.

---

### E3. Playlist công khai của 1 người

`GET /api/playlists/users/{userId}`

| Mục | Thông tin |
|---|---|
| Ai gọi được | Mọi tài khoản đã đăng nhập (`USER`, `ARTIST`, `ADMIN`) |
| Token | Cần: header `Authorization: Bearer <token>` |
| Giới hạn | 100 request / 60 giây / tài khoản (tính chung mọi module) |
| Đọc thêm | Nghiệp vụ: mục 7.6, 8.3. Code: `PlaylistController.getPublicPlaylists` → `PlaylistService.getPublicPlaylists` (C10, C14) |

#### Gửi lên

Trên đường dẫn: `{userId}` là số (mã tài khoản). Ví dụ `/api/playlists/users/21`.

Không có body.

#### Thành công

Mã 200, trả về:

```json
[
  {
    "id": 3,
    "name": "Chill buổi tối",
    "coverUrl": "/uploads/playlists/7c1e2b9a-3d4f-4a5b-8c6d-9e0f1a2b3c4d.jpg",
    "isPublic": true,
    "ownerId": 21,
    "ownerName": "lan.nguyen",
    "songCount": 12,
    "createdAt": "2026-10-27T22:30:00",
    "updatedAt": "2026-11-05T21:10:00.502114"
  }
]
```

Mảng playlist công khai của tài khoản `userId`, mới tạo đứng trước. Mỗi phần tử giống E2, nhưng `isPublic` luôn là `true`.

#### Lỗi riêng

| Mã | `message` | Khi nào | Giao diện nên làm |
|---|---|---|---|
| 400 | `Invalid parameter: userId` | `userId` trên đường dẫn không phải số | Lỗi code frontend: dùng `ownerId` hoặc `user.id` |

Lỗi chung của mọi API (401, 429, 500): xem E0.5.

#### Server làm gì

1. Lấy playlist của tài khoản `userId` mà `isPublic = true` và tài khoản đó đang hoạt động (`ACTIVE`).
2. Sắp xếp, đếm bài, tìm ảnh bìa giống E2.

Dữ liệu thay đổi: không có.

#### Thử nhanh

Chạy trước 1 dòng `TOKEN=<token của bạn>`, rồi:

```bash
curl -X GET "http://157.66.100.87:8080/api/playlists/users/21" \
  -H "Authorization: Bearer $TOKEN"
```

#### Lưu ý cho frontend

- Trả `[]` (không báo lỗi) khi: tài khoản không tồn tại, bị khóa, tự vô hiệu hóa, đã xóa, hoặc chưa có playlist công khai nào. Giao diện chỉ cần hiện "Chưa có playlist công khai".
- `userId` lấy từ `ownerId` của 1 playlist (bấm vào tên người tạo), hoặc `user.id` của chính mình (hồ sơ ở `docs/user.md` E7).
- Gọi với id của chính mình cũng chỉ ra playlist công khai, đúng như người khác nhìn thấy. Muốn đủ cả riêng tư: E2.
- Backend chưa có API xem hồ sơ công khai (tên, ảnh) của 1 người dùng thường. Tên hiển thị trên trang cá nhân: lấy `ownerName` từ playlist vừa bấm, truyền qua trang (W6.7).

---

### E4. Chi tiết 1 playlist

`GET /api/playlists/{playlistId}`

| Mục | Thông tin |
|---|---|
| Ai gọi được | Chủ playlist; hoặc bất kỳ ai đã đăng nhập nếu playlist công khai và chủ còn hoạt động |
| Token | Cần: header `Authorization: Bearer <token>` |
| Giới hạn | 100 request / 60 giây / tài khoản (tính chung mọi module) |
| Đọc thêm | Nghiệp vụ: mục 7.3, 7.5, 7.6, 8.4. Code: `PlaylistController.getPlaylist` → `PlaylistService.getPlaylistDetail` (C10, C14) |

#### Gửi lên

Trên đường dẫn: `{playlistId}` là số (mã playlist). Ví dụ `/api/playlists/3`.

Không có body.

#### Thành công

Mã 200, trả về:

```json
{
  "id": 3,
  "name": "Chill buổi tối",
  "description": "Nghe trước khi ngủ",
  "coverUrl": "/uploads/songs/covers/9b1c4d7f-2e3a-4b5c-8d6e-7f8091a2b3c4.jpg",
  "hasCustomCover": false,
  "isPublic": true,
  "ownerId": 21,
  "ownerName": "lan.nguyen",
  "isOwner": false,
  "songCount": 2,
  "createdAt": "2026-11-08T22:30:00.118204",
  "updatedAt": "2026-11-08T22:30:00.118204",
  "songs": [
    {
      "song": {
        "id": 15,
        "title": "Chiều Mưa",
        "audioUrl": "/uploads/songs/audio/3f2a9c1e-8b7d-4e21-9c3a-1f5b6d7e8a90.mp3",
        "coverUrl": "/uploads/songs/covers/9b1c4d7f-2e3a-4b5c-8d6e-7f8091a2b3c4.jpg",
        "canvasUrl": null,
        "durationSeconds": 215,
        "playCount": 1024,
        "releaseAt": "2026-10-12T16:30:00",
        "artistId": 5,
        "artistName": "Mây Chiều",
        "featuredArtists": [
          {
            "id": 12,
            "artistName": "Sóng Nhỏ"
          }
        ],
        "genreId": 24,
        "genreName": "Chill"
      },
      "addedAt": "2026-11-08T22:30:00.120001"
    },
    {
      "song": {
        "id": 22,
        "title": "Phố Đêm",
        "audioUrl": "/uploads/songs/audio/0c4e1a7b-5d2f-4a8e-b9c1-3e6f7a8b9c0d.mp3",
        "coverUrl": null,
        "canvasUrl": null,
        "durationSeconds": 198,
        "playCount": 310,
        "releaseAt": "2026-10-20T08:00:00",
        "artistId": 8,
        "artistName": "Gió Sớm",
        "featuredArtists": [],
        "genreId": 5,
        "genreName": "Ballad"
      },
      "addedAt": "2026-11-08T22:30:00.121002"
    }
  ]
}
```

Chi tiết playlist (`PlaylistDetailResponse`), ý nghĩa từng trường xem E1. Ví dụ trên là người khác mở playlist công khai của Lan: `isOwner` là `false`.

#### Lỗi riêng

| Mã | `message` | Khi nào | Giao diện nên làm |
|---|---|---|---|
| 400 | `Playlist does not exist` | Không có playlist với id đó, hoặc đã bị xóa. Người khác xem: thêm trường hợp chủ playlist đang bị khóa / vô hiệu hóa / đã xóa tài khoản | Hiện trang "Không tìm thấy playlist", gọi lại danh sách playlist của tôi |
| 400 | `This playlist is private` | Playlist riêng tư của người khác | Hiện trang thông báo riêng tư, có nút quay lại |
| 400 | `Invalid parameter: playlistId` | `playlistId` trên đường dẫn không phải số | Lỗi code frontend: kiểm tra id lấy từ đường dẫn trang |

Lỗi chung của mọi API (401, 429, 500): xem E0.5.

#### Server làm gì

1. Tìm playlist kèm chủ playlist (1 câu SQL).
2. Người xem là chủ: cho xem luôn, kể cả riêng tư.
3. Người xem là người khác: chủ phải đang hoạt động (không thì báo `Playlist does not exist`), playlist phải công khai (không thì báo `This playlist is private`).
4. Lấy các bài đang phát hành theo thứ tự thêm. Bài bị ẩn, bị gỡ, nghệ sĩ bị khóa: tự bị lọc ra, không báo gì.

Dữ liệu thay đổi: không có.

#### Thử nhanh

Chạy trước 1 dòng `TOKEN=<token của bạn>`, rồi:

```bash
curl -X GET "http://157.66.100.87:8080/api/playlists/3" \
  -H "Authorization: Bearer $TOKEN"
```

#### Lưu ý cho frontend

- Dùng `isOwner` để quyết định hiện hay ẩn các nút sửa, đổi ảnh, bỏ bài, xóa.
- 2 lỗi trên nên hiện thành **trang thông báo** (không phải thông báo nhỏ rồi để trang trắng), có nút quay về.
- Playlist đang công khai mà chủ đổi sang riêng tư: người khác đang mở trang sẽ nhận `This playlist is private` ở lần tải lại sau.
- `songs` có thể ít hơn số bài người dùng đã thêm (bài bị ẩn). Khi bài được hiện lại, nó tự quay về đúng vị trí cũ.

---

### E5. Sửa tên, mô tả, công khai / riêng tư

`PUT /api/playlists/{playlistId}`

| Mục | Thông tin |
|---|---|
| Ai gọi được | Chỉ chủ playlist (người khác nhận 403, kể cả `ADMIN`) |
| Token | Cần: header `Authorization: Bearer <token>` |
| Giới hạn | 100 request / 60 giây / tài khoản (tính chung mọi module) |
| Đọc thêm | Nghiệp vụ: mục 7.2, 7.7, 8.5. Code: `PlaylistController.updatePlaylist` → `PlaylistService.updatePlaylist` (C11, C14) |

#### Gửi lên

Trên đường dẫn: `{playlistId}` là số (mã playlist). Ví dụ `/api/playlists/3`.

Body JSON:

```json
{
  "name": "Chill tối thứ 7",
  "description": "Nghe lúc đọc sách",
  "isPublic": true
}
```

| Trường | Kiểu | Bắt buộc | Luật | Báo lỗi khi sai |
|---|---|---|---|---|
| `name` | chuỗi | Có | 1–100 ký tự, không rỗng, không toàn dấu cách | `Name is required`, `Name must not exceed 100 characters` |
| `description` | chuỗi hoặc `null` | Không | Tối đa 300 ký tự. Không gửi, `null` hoặc `""` đều xóa mô tả | `Description must not exceed 300 characters` |
| `isPublic` | true / false | Có | `true` công khai, `false` riêng tư | `isPublic is required` |

#### Thành công

Mã 200, trả về:

```json
{
  "id": 3,
  "name": "Chill tối thứ 7",
  "description": "Nghe lúc đọc sách",
  "coverUrl": "/uploads/songs/covers/9b1c4d7f-2e3a-4b5c-8d6e-7f8091a2b3c4.jpg",
  "hasCustomCover": false,
  "isPublic": true,
  "ownerId": 21,
  "ownerName": "lan.nguyen",
  "isOwner": true,
  "songCount": 2,
  "createdAt": "2026-11-08T22:30:00.118204",
  "updatedAt": "2026-11-09T07:45:12.004518",
  "songs": [
    {
      "song": {
        "id": 15,
        "title": "Chiều Mưa",
        "audioUrl": "/uploads/songs/audio/3f2a9c1e-8b7d-4e21-9c3a-1f5b6d7e8a90.mp3",
        "coverUrl": "/uploads/songs/covers/9b1c4d7f-2e3a-4b5c-8d6e-7f8091a2b3c4.jpg",
        "canvasUrl": null,
        "durationSeconds": 215,
        "playCount": 1024,
        "releaseAt": "2026-10-12T16:30:00",
        "artistId": 5,
        "artistName": "Mây Chiều",
        "featuredArtists": [
          {
            "id": 12,
            "artistName": "Sóng Nhỏ"
          }
        ],
        "genreId": 24,
        "genreName": "Chill"
      },
      "addedAt": "2026-11-08T22:30:00.120001"
    },
    {
      "song": {
        "id": 22,
        "title": "Phố Đêm",
        "audioUrl": "/uploads/songs/audio/0c4e1a7b-5d2f-4a8e-b9c1-3e6f7a8b9c0d.mp3",
        "coverUrl": null,
        "canvasUrl": null,
        "durationSeconds": 198,
        "playCount": 310,
        "releaseAt": "2026-10-20T08:00:00",
        "artistId": 8,
        "artistName": "Gió Sớm",
        "featuredArtists": [],
        "genreId": 5,
        "genreName": "Ballad"
      },
      "addedAt": "2026-11-08T22:30:00.121002"
    }
  ]
}
```

Chi tiết playlist sau khi sửa (giống E4, `isOwner` luôn `true`).

#### Lỗi riêng

| Mã | `message` | Khi nào | Giao diện nên làm |
|---|---|---|---|
| 400 | `Invalid request data` | JSON sai cú pháp, hoặc `isPublic` không phải `true` / `false` (ví dụ `"abc"`) | Lỗi code frontend: kiểm tra JSON gửi lên, `isPublic` phải là `true` / `false` không có dấu nháy |
| 400 | `Playlist does not exist` | Không có playlist với id đó, hoặc playlist vừa bị xóa (ví dụ ở tab khác) | Hiện trang "Không tìm thấy playlist", gọi lại danh sách playlist của tôi |
| 403 | `You do not have permission to access this resource` | Playlist có thật nhưng không phải của bạn, kể cả khi playlist đó công khai | Ẩn mọi nút sửa (dựa vào `isOwner`), tải lại chi tiết playlist |
| 400 | `Invalid parameter: playlistId` | `playlistId` trên đường dẫn không phải số | Lỗi code frontend: kiểm tra id lấy từ đường dẫn trang |

Nhập sai mẫu thì nhận mã 400 kèm message ở cột "Báo lỗi khi sai" của bảng Gửi lên.

Sai nhiều chỗ cùng lúc thì server chỉ báo 1 message (lỗi đầu tiên nó gặp).

Lỗi chung của mọi API (400 `Invalid request data`, 401, 429, 500): xem E0.5.

#### Server làm gì

1. Kiểm tra mẫu body (bảng trên). Sai thì dừng trước khi xét quyền: người khác gửi body sai vẫn nhận 400 chứ không phải 403.
2. Tìm playlist, kiểm tra người gọi là chủ.
3. Gán cả 3 giá trị mới: tên (cắt dấu cách 2 đầu), mô tả (rỗng thành `null`), `isPublic`.
4. Lưu. Nếu 3 giá trị giống hệt cũ thì database không bị ghi gì, `updatedAt` giữ nguyên.

Dữ liệu thay đổi:

- MySQL: cập nhật `name`, `description`, `is_public`, `updated_at` của 1 dòng `playlists`.

#### Thử nhanh

Chạy trước 1 dòng `TOKEN=<token của bạn>`, rồi:

```bash
curl -X PUT "http://157.66.100.87:8080/api/playlists/3" \
  -H "Authorization: Bearer $TOKEN" \
  -H "Content-Type: application/json" \
  -d '{"name": "Chill tối thứ 7", "description": "Nghe lúc đọc sách", "isPublic": true}'
```

#### Lưu ý cho frontend

- API này thay cả 3 thông tin. Luôn gửi đủ 3 trường; muốn giữ mô tả cũ thì gửi lại đúng mô tả cũ. Quên `description` là mô tả bị xóa.
- Nút bật / tắt công khai nhanh cũng gọi API này: gửi lại `name`, `description` hiện tại và `isPublic` đảo ngược (W6.4).
- `isPublic` phải là `true` / `false` của JSON, không có dấu nháy.
- Response đã là chi tiết mới: thay dữ liệu đang hiện, cập nhật luôn ô playlist trong danh sách "Playlist của tôi" (tên, `isPublic`).

---

### E6. Đổi ảnh bìa

`PUT /api/playlists/{playlistId}/cover`

| Mục | Thông tin |
|---|---|
| Ai gọi được | Chỉ chủ playlist (người khác nhận 403, kể cả `ADMIN`) |
| Token | Cần: header `Authorization: Bearer <token>` |
| Giới hạn | 100 request / 60 giây / tài khoản (tính chung mọi module) |
| Đọc thêm | Nghiệp vụ: mục 7.5, 8.6. Code: `PlaylistController.updateCover` → `PlaylistService.updateCover` → `FileStorageService.saveImage` (C11, C14) |

#### Gửi lên

Trên đường dẫn: `{playlistId}` là số (mã playlist). Ví dụ `/api/playlists/3/cover`.

Body form-data (`multipart/form-data`), không phải JSON:

| Key | Loại | Bắt buộc | Luật |
|---|---|---|---|
| `cover` | file | Có | JPG, PNG hoặc WEBP, tối đa 2MB, phải là ảnh thật. Loại file khai báo phải đúng `image/jpeg`, `image/png` hoặc `image/webp` |

#### Thành công

Mã 200, trả về:

```json
{
  "id": 3,
  "name": "Chill buổi tối",
  "description": "Nghe trước khi ngủ",
  "coverUrl": "/uploads/playlists/7c1e2b9a-3d4f-4a5b-8c6d-9e0f1a2b3c4d.jpg",
  "hasCustomCover": true,
  "isPublic": false,
  "ownerId": 21,
  "ownerName": "lan.nguyen",
  "isOwner": true,
  "songCount": 2,
  "createdAt": "2026-11-08T22:30:00.118204",
  "updatedAt": "2026-11-09T08:02:40.771093",
  "songs": [
    {
      "song": {
        "id": 15,
        "title": "Chiều Mưa",
        "audioUrl": "/uploads/songs/audio/3f2a9c1e-8b7d-4e21-9c3a-1f5b6d7e8a90.mp3",
        "coverUrl": "/uploads/songs/covers/9b1c4d7f-2e3a-4b5c-8d6e-7f8091a2b3c4.jpg",
        "canvasUrl": null,
        "durationSeconds": 215,
        "playCount": 1024,
        "releaseAt": "2026-10-12T16:30:00",
        "artistId": 5,
        "artistName": "Mây Chiều",
        "featuredArtists": [
          {
            "id": 12,
            "artistName": "Sóng Nhỏ"
          }
        ],
        "genreId": 24,
        "genreName": "Chill"
      },
      "addedAt": "2026-11-08T22:30:00.120001"
    },
    {
      "song": {
        "id": 22,
        "title": "Phố Đêm",
        "audioUrl": "/uploads/songs/audio/0c4e1a7b-5d2f-4a8e-b9c1-3e6f7a8b9c0d.mp3",
        "coverUrl": null,
        "canvasUrl": null,
        "durationSeconds": 198,
        "playCount": 310,
        "releaseAt": "2026-10-20T08:00:00",
        "artistId": 8,
        "artistName": "Gió Sớm",
        "featuredArtists": [],
        "genreId": 5,
        "genreName": "Ballad"
      },
      "addedAt": "2026-11-08T22:30:00.121002"
    }
  ]
}
```

Chi tiết playlist sau khi đổi: `coverUrl` là ảnh mới, `hasCustomCover` là `true`.

#### Lỗi riêng

| Mã | `message` | Khi nào | Giao diện nên làm |
|---|---|---|---|
| 400 | `File is required` | Không có key `cover` (hoặc gõ sai tên key, ví dụ `image`, `file`) | Lỗi code frontend: key phải đúng là `cover` |
| 400 | `Image file is required` | Có key `cover` nhưng file rỗng (0 byte) | Báo chọn ảnh khác |
| 400 | `Image must not exceed 2MB` | Ảnh lớn hơn 2MB | Kiểm tra dung lượng trước khi gửi |
| 400 | `Only JPG, PNG or WEBP images are allowed` | Loại file khai báo không phải `image/jpeg`, `image/png`, `image/webp` (ví dụ ảnh HEIC của iPhone, GIF) | Kiểm tra loại ảnh trước khi gửi |
| 400 | `Invalid or corrupted image file` | Khai báo là ảnh nhưng nội dung không phải ảnh thật (ví dụ đổi đuôi file PDF thành `.jpg`), hoặc ảnh hỏng | Báo chọn ảnh khác |
| 400 | `Playlist does not exist` | Không có playlist với id đó, hoặc playlist vừa bị xóa (ví dụ ở tab khác) | Hiện trang "Không tìm thấy playlist", gọi lại danh sách playlist của tôi |
| 403 | `You do not have permission to access this resource` | Playlist có thật nhưng không phải của bạn, kể cả khi playlist đó công khai | Ẩn mọi nút sửa (dựa vào `isOwner`), tải lại chi tiết playlist |
| 400 | `Invalid parameter: playlistId` | `playlistId` trên đường dẫn không phải số | Lỗi code frontend: kiểm tra id lấy từ đường dẫn trang |
| 413 | `File is too large` | File lớn hơn 100MB, hoặc cả request lớn hơn 110MB (giới hạn chung của máy chủ). Ảnh lớn hơn 2MB nhưng dưới 100MB thì nhận lỗi `Image must not exceed 2MB` ở trên | Kiểm tra dung lượng trước khi gửi (ảnh tối đa 2MB) |
| 415 | `(message tiếng Anh do Spring tạo)` | Gửi JSON thay vì form-data | Lỗi code frontend: phải gửi `FormData` |
| 500 | `Internal server error` | Máy chủ không ghi được file ảnh xuống ổ đĩa (hiếm, ví dụ ổ đĩa đầy) | Báo backend kèm thời điểm và API bị lỗi |

Lỗi chung của mọi API (401, 429, 500): xem E0.5.

#### Server làm gì

1. Thiếu key `cover`: Spring báo `File is required` ngay, chưa vào tới hàm xử lý.
2. Tìm playlist, kiểm tra người gọi là chủ.
3. Ghi nhớ đường dẫn ảnh cũ. Kiểm tra ảnh mới (rỗng, dung lượng, loại, ảnh thật) rồi lưu ảnh mới xuống ổ đĩa với tên ngẫu nhiên.
4. Lưu đường dẫn ảnh mới vào database. Lỗi ở bước này: xóa ảnh mới, giữ nguyên ảnh cũ.
5. Lưu xong mới xóa file ảnh cũ (nếu có). Nhờ vậy lúc nào playlist cũng có 1 ảnh hợp lệ.

Dữ liệu thay đổi:

- Ổ đĩa: thêm 1 ảnh mới trong `uploads/playlists/`, xóa ảnh riêng cũ (nếu có).
- MySQL: cập nhật `cover_url`, `updated_at` của 1 dòng `playlists`.

#### Thử nhanh

Chạy trước 1 dòng `TOKEN=<token của bạn>`, rồi:

```bash
curl -X PUT "http://157.66.100.87:8080/api/playlists/3/cover" \
  -H "Authorization: Bearer $TOKEN" \
  -F "cover=@bia.jpg;type=image/jpeg"
```

#### Lưu ý cho frontend

- Kiểm tra trước khi gửi: loại ảnh và dung lượng 2MB (W6.4). Đỡ phải tải lên rồi mới biết sai.
- Ảnh mới có tên file khác hẳn ảnh cũ, nên trình duyệt không bị hiện lại ảnh cũ (không lo cache).
- Ảnh HEIC của iPhone bị từ chối: trên mobile phải đổi sang JPG trước khi gửi (M4).

---

### E7. Gỡ ảnh bìa riêng

`DELETE /api/playlists/{playlistId}/cover`

| Mục | Thông tin |
|---|---|
| Ai gọi được | Chỉ chủ playlist (người khác nhận 403, kể cả `ADMIN`) |
| Token | Cần: header `Authorization: Bearer <token>` |
| Giới hạn | 100 request / 60 giây / tài khoản (tính chung mọi module) |
| Đọc thêm | Nghiệp vụ: mục 7.5, 8.7. Code: `PlaylistController.removeCover` → `PlaylistService.removeCover` (C11, C14) |

#### Gửi lên

Trên đường dẫn: `{playlistId}` là số (mã playlist). Ví dụ `/api/playlists/3/cover`.

Không có body.

#### Thành công

Mã 200, trả về:

```json
{
  "id": 3,
  "name": "Chill buổi tối",
  "description": "Nghe trước khi ngủ",
  "coverUrl": "/uploads/songs/covers/9b1c4d7f-2e3a-4b5c-8d6e-7f8091a2b3c4.jpg",
  "hasCustomCover": false,
  "isPublic": false,
  "ownerId": 21,
  "ownerName": "lan.nguyen",
  "isOwner": true,
  "songCount": 2,
  "createdAt": "2026-11-08T22:30:00.118204",
  "updatedAt": "2026-11-09T08:10:05.331870",
  "songs": [
    {
      "song": {
        "id": 15,
        "title": "Chiều Mưa",
        "audioUrl": "/uploads/songs/audio/3f2a9c1e-8b7d-4e21-9c3a-1f5b6d7e8a90.mp3",
        "coverUrl": "/uploads/songs/covers/9b1c4d7f-2e3a-4b5c-8d6e-7f8091a2b3c4.jpg",
        "canvasUrl": null,
        "durationSeconds": 215,
        "playCount": 1024,
        "releaseAt": "2026-10-12T16:30:00",
        "artistId": 5,
        "artistName": "Mây Chiều",
        "featuredArtists": [
          {
            "id": 12,
            "artistName": "Sóng Nhỏ"
          }
        ],
        "genreId": 24,
        "genreName": "Chill"
      },
      "addedAt": "2026-11-08T22:30:00.120001"
    },
    {
      "song": {
        "id": 22,
        "title": "Phố Đêm",
        "audioUrl": "/uploads/songs/audio/0c4e1a7b-5d2f-4a8e-b9c1-3e6f7a8b9c0d.mp3",
        "coverUrl": null,
        "canvasUrl": null,
        "durationSeconds": 198,
        "playCount": 310,
        "releaseAt": "2026-10-20T08:00:00",
        "artistId": 8,
        "artistName": "Gió Sớm",
        "featuredArtists": [],
        "genreId": 5,
        "genreName": "Ballad"
      },
      "addedAt": "2026-11-08T22:30:00.121002"
    }
  ]
}
```

Chi tiết playlist sau khi gỡ: `hasCustomCover` là `false`, `coverUrl` quay về ảnh của bài đầu tiên (hoặc `null`).

#### Lỗi riêng

| Mã | `message` | Khi nào | Giao diện nên làm |
|---|---|---|---|
| 400 | `Playlist has no custom cover` | Playlist đang không có ảnh riêng | Chỉ hiện nút Gỡ ảnh bìa khi `hasCustomCover` là `true` |
| 400 | `Playlist does not exist` | Không có playlist với id đó, hoặc playlist vừa bị xóa (ví dụ ở tab khác) | Hiện trang "Không tìm thấy playlist", gọi lại danh sách playlist của tôi |
| 403 | `You do not have permission to access this resource` | Playlist có thật nhưng không phải của bạn, kể cả khi playlist đó công khai | Ẩn mọi nút sửa (dựa vào `isOwner`), tải lại chi tiết playlist |
| 400 | `Invalid parameter: playlistId` | `playlistId` trên đường dẫn không phải số | Lỗi code frontend: kiểm tra id lấy từ đường dẫn trang |

Lỗi chung của mọi API (401, 429, 500): xem E0.5.

#### Server làm gì

1. Tìm playlist, kiểm tra người gọi là chủ.
2. Không có ảnh riêng thì báo lỗi.
3. Đặt `cover_url = NULL`, lưu database. Lưu xong mới xóa file ảnh khỏi ổ đĩa.

Dữ liệu thay đổi:

- MySQL: `cover_url` thành `NULL`, cập nhật `updated_at`.
- Ổ đĩa: xóa file ảnh riêng.

#### Thử nhanh

Chạy trước 1 dòng `TOKEN=<token của bạn>`, rồi:

```bash
curl -X DELETE "http://157.66.100.87:8080/api/playlists/3/cover" \
  -H "Authorization: Bearer $TOKEN"
```

#### Lưu ý cho frontend

- Chỉ hiện nút "Gỡ ảnh bìa" khi `hasCustomCover === true`, sẽ không bao giờ gặp lỗi đầu tiên.
- Gỡ xong mà `coverUrl` là `null` (bài đầu tiên không có ảnh, hoặc playlist rỗng): hiện ảnh mặc định.

---

### E8. Thêm 1 bài vào playlist

`POST /api/playlists/{playlistId}/songs/{songId}`

| Mục | Thông tin |
|---|---|
| Ai gọi được | Chỉ chủ playlist (người khác nhận 403, kể cả `ADMIN`) |
| Token | Cần: header `Authorization: Bearer <token>` |
| Giới hạn | 100 request / 60 giây / tài khoản (tính chung mọi module) |
| Đọc thêm | Nghiệp vụ: mục 7.1, 7.3, 7.4, 8.8, 14. Code: `PlaylistController.addSong` → `PlaylistService.addSong` (C12, C14) |

#### Gửi lên

Trên đường dẫn: `{playlistId}`, `{songId}` là số (mã playlist, mã bài hát). Ví dụ `/api/playlists/3/songs/9`.

Không có body.

#### Thành công

Mã 200, trả về:

```json
{
  "id": 3,
  "name": "Chill buổi tối",
  "description": "Nghe trước khi ngủ",
  "coverUrl": "/uploads/songs/covers/9b1c4d7f-2e3a-4b5c-8d6e-7f8091a2b3c4.jpg",
  "hasCustomCover": false,
  "isPublic": false,
  "ownerId": 21,
  "ownerName": "lan.nguyen",
  "isOwner": true,
  "songCount": 3,
  "createdAt": "2026-11-08T22:30:00.118204",
  "updatedAt": "2026-11-09T09:15:22.640031",
  "songs": [
    {
      "song": {
        "id": 15,
        "title": "Chiều Mưa",
        "audioUrl": "/uploads/songs/audio/3f2a9c1e-8b7d-4e21-9c3a-1f5b6d7e8a90.mp3",
        "coverUrl": "/uploads/songs/covers/9b1c4d7f-2e3a-4b5c-8d6e-7f8091a2b3c4.jpg",
        "canvasUrl": null,
        "durationSeconds": 215,
        "playCount": 1024,
        "releaseAt": "2026-10-12T16:30:00",
        "artistId": 5,
        "artistName": "Mây Chiều",
        "featuredArtists": [
          {
            "id": 12,
            "artistName": "Sóng Nhỏ"
          }
        ],
        "genreId": 24,
        "genreName": "Chill"
      },
      "addedAt": "2026-11-08T22:30:00.120001"
    },
    {
      "song": {
        "id": 22,
        "title": "Phố Đêm",
        "audioUrl": "/uploads/songs/audio/0c4e1a7b-5d2f-4a8e-b9c1-3e6f7a8b9c0d.mp3",
        "coverUrl": null,
        "canvasUrl": null,
        "durationSeconds": 198,
        "playCount": 310,
        "releaseAt": "2026-10-20T08:00:00",
        "artistId": 8,
        "artistName": "Gió Sớm",
        "featuredArtists": [],
        "genreId": 5,
        "genreName": "Ballad"
      },
      "addedAt": "2026-11-08T22:30:00.121002"
    },
    {
      "song": {
        "id": 9,
        "title": "Mưa Tháng Sáu",
        "audioUrl": "/uploads/songs/audio/6d8e9f0a-1b2c-4d3e-8f4a-5b6c7d8e9f01.mp3",
        "coverUrl": "/uploads/songs/covers/2a3b4c5d-6e7f-4a8b-9c0d-1e2f3a4b5c6d.jpg",
        "canvasUrl": null,
        "durationSeconds": 241,
        "playCount": 87,
        "releaseAt": "2026-09-30T19:00:00",
        "artistId": 5,
        "artistName": "Mây Chiều",
        "featuredArtists": [],
        "genreId": 5,
        "genreName": "Ballad"
      },
      "addedAt": "2026-11-09T09:15:22.612447"
    }
  ]
}
```

Chi tiết playlist sau khi thêm. Bài mới (9) nằm cuối danh sách.

#### Lỗi riêng

| Mã | `message` | Khi nào | Giao diện nên làm |
|---|---|---|---|
| 400 | `Playlist does not exist` | Không có playlist với id đó, hoặc playlist vừa bị xóa (ví dụ ở tab khác) | Hiện trang "Không tìm thấy playlist", gọi lại danh sách playlist của tôi |
| 403 | `You do not have permission to access this resource` | Playlist có thật nhưng không phải của bạn, kể cả khi playlist đó công khai | Ẩn mọi nút sửa (dựa vào `isOwner`), tải lại chi tiết playlist |
| 400 | `Song does not exist` | Bài không tồn tại hoặc không đang phát hành (chưa duyệt, chưa tới giờ, bị ẩn, bị gỡ, nghệ sĩ bị khóa) | Báo bài không còn phát hành, đóng menu |
| 400 | `Song is already in this playlist` | Bài đã có trong playlist | Báo nhẹ (không phải lỗi nặng), đóng menu |
| 400 | `Maximum 200 songs per playlist` | Playlist đã có 200 dòng. Đếm cả bài đang bị ẩn, nên có thể gặp dù `songCount` nhỏ hơn 200 | Báo "Playlist đã đủ 200 bài", đóng menu |
| 409 | `Data already exists` | 2 request thêm cùng 1 bài vào cùng 1 playlist đến đúng cùng lúc (bấm 2 lần rất nhanh): request đến sau bị database chặn | Ở nút Thêm vào playlist: coi như bài đã có trong playlist |
| 400 | `Invalid parameter: playlistId` | `playlistId` trên đường dẫn không phải số | Lỗi code frontend: kiểm tra id lấy từ đường dẫn trang |
| 400 | `Invalid parameter: songId` | `songId` trên đường dẫn không phải số | Lỗi code frontend: dùng `song.id` |

Lỗi chung của mọi API (401, 429, 500): xem E0.5.

#### Server làm gì

1. Tìm playlist, kiểm tra người gọi là chủ.
2. Bài phải đang phát hành.
3. Bài chưa có trong playlist.
4. Playlist chưa đủ 200 dòng (đếm mọi dòng, kể cả bài bị ẩn).
5. Lưu 1 dòng mới, `addedAt` = bây giờ, nên bài nằm cuối. Cập nhật `updatedAt` của playlist.
6. Đọc lại danh sách bài, trả chi tiết. Bước 1–6 nằm trong 1 transaction: lỗi ở đâu thì không có gì được lưu.

Dữ liệu thay đổi:

- MySQL: thêm 1 dòng `playlist_songs`, cập nhật `updated_at` của 1 dòng `playlists`.

#### Thử nhanh

Chạy trước 1 dòng `TOKEN=<token của bạn>`, rồi:

```bash
curl -X POST "http://157.66.100.87:8080/api/playlists/3/songs/9" \
  -H "Authorization: Bearer $TOKEN"
```

#### Lưu ý cho frontend

- Dùng cho menu "Thêm vào playlist" trên mỗi bài hát (W6.6). Danh sách playlist để chọn lấy từ E2.
- Gặp `Song is already in this playlist` hoặc 409: báo nhẹ "Bài hát đã có trong playlist", không coi là lỗi nặng.
- Thành công thì cập nhật `songCount` của playlist đó trong danh sách E2 đang cất, bằng `songCount` của response.
- Khóa mục vừa bấm trong lúc chờ, tránh bấm 2 lần.
- Không có API thêm nhiều bài 1 lúc: muốn thêm 5 bài thì gọi 5 lần, **lần lượt** (đợi lần trước xong mới gọi lần sau, để bài vào đúng thứ tự).

---

### E9. Bỏ 1 bài khỏi playlist

`DELETE /api/playlists/{playlistId}/songs/{songId}`

| Mục | Thông tin |
|---|---|
| Ai gọi được | Chỉ chủ playlist (người khác nhận 403, kể cả `ADMIN`) |
| Token | Cần: header `Authorization: Bearer <token>` |
| Giới hạn | 100 request / 60 giây / tài khoản (tính chung mọi module) |
| Đọc thêm | Nghiệp vụ: mục 7.8, 8.9. Code: `PlaylistController.removeSong` → `PlaylistService.removeSong` (C12, C14) |

#### Gửi lên

Trên đường dẫn: `{playlistId}`, `{songId}` là số (mã playlist, mã bài hát). Ví dụ `/api/playlists/3/songs/22`.

Không có body.

#### Thành công

Mã 200, trả về:

```json
{
  "id": 3,
  "name": "Chill buổi tối",
  "description": "Nghe trước khi ngủ",
  "coverUrl": "/uploads/songs/covers/9b1c4d7f-2e3a-4b5c-8d6e-7f8091a2b3c4.jpg",
  "hasCustomCover": false,
  "isPublic": false,
  "ownerId": 21,
  "ownerName": "lan.nguyen",
  "isOwner": true,
  "songCount": 1,
  "createdAt": "2026-11-08T22:30:00.118204",
  "updatedAt": "2026-11-09T10:00:41.208557",
  "songs": [
    {
      "song": {
        "id": 15,
        "title": "Chiều Mưa",
        "audioUrl": "/uploads/songs/audio/3f2a9c1e-8b7d-4e21-9c3a-1f5b6d7e8a90.mp3",
        "coverUrl": "/uploads/songs/covers/9b1c4d7f-2e3a-4b5c-8d6e-7f8091a2b3c4.jpg",
        "canvasUrl": null,
        "durationSeconds": 215,
        "playCount": 1024,
        "releaseAt": "2026-10-12T16:30:00",
        "artistId": 5,
        "artistName": "Mây Chiều",
        "featuredArtists": [
          {
            "id": 12,
            "artistName": "Sóng Nhỏ"
          }
        ],
        "genreId": 24,
        "genreName": "Chill"
      },
      "addedAt": "2026-11-08T22:30:00.120001"
    }
  ]
}
```

Chi tiết playlist sau khi bỏ bài 22. Bỏ hết bài vẫn được: `songs` là `[]`, `songCount` là `0`.

#### Lỗi riêng

| Mã | `message` | Khi nào | Giao diện nên làm |
|---|---|---|---|
| 400 | `Song is not in this playlist` | Bài không nằm trong playlist (có thể vừa bị bỏ ở tab khác) | Tải lại chi tiết playlist |
| 400 | `Playlist does not exist` | Không có playlist với id đó, hoặc playlist vừa bị xóa (ví dụ ở tab khác) | Hiện trang "Không tìm thấy playlist", gọi lại danh sách playlist của tôi |
| 403 | `You do not have permission to access this resource` | Playlist có thật nhưng không phải của bạn, kể cả khi playlist đó công khai | Ẩn mọi nút sửa (dựa vào `isOwner`), tải lại chi tiết playlist |
| 400 | `Invalid parameter: playlistId` | `playlistId` trên đường dẫn không phải số | Lỗi code frontend: kiểm tra id lấy từ đường dẫn trang |
| 400 | `Invalid parameter: songId` | `songId` trên đường dẫn không phải số | Lỗi code frontend: dùng `song.id` |

Lỗi chung của mọi API (401, 429, 500): xem E0.5.

#### Server làm gì

1. Tìm playlist, kiểm tra người gọi là chủ.
2. Tìm dòng (playlist, bài) trong `playlist_songs`. Không xét bài còn phát hành hay không: bài đang bị ẩn vẫn bỏ được nếu biết id.
3. Xóa dòng đó, cập nhật `updatedAt` của playlist, trả chi tiết mới.

Dữ liệu thay đổi:

- MySQL: xóa 1 dòng `playlist_songs`, cập nhật `updated_at` của 1 dòng `playlists`.
- Bài hát gốc không bị ảnh hưởng.

#### Thử nhanh

Chạy trước 1 dòng `TOKEN=<token của bạn>`, rồi:

```bash
curl -X DELETE "http://157.66.100.87:8080/api/playlists/3/songs/22" \
  -H "Authorization: Bearer $TOKEN"
```

#### Lưu ý cho frontend

- Chỉ hiện nút "Xóa khỏi playlist" khi `isOwner === true`.
- Không cần hỏi xác nhận (thêm lại được), nhưng nên có thông báo "Đã xóa khỏi playlist".
- Bỏ rồi thêm lại thì bài về cuối danh sách (dòng mới, `addedAt` mới).

---

### E10. Xóa playlist

`DELETE /api/playlists/{playlistId}`

| Mục | Thông tin |
|---|---|
| Ai gọi được | Chỉ chủ playlist (người khác nhận 403, kể cả `ADMIN`) |
| Token | Cần: header `Authorization: Bearer <token>` |
| Giới hạn | 100 request / 60 giây / tài khoản (tính chung mọi module) |
| Đọc thêm | Nghiệp vụ: mục 7.9, 8.10. Code: `PlaylistController.deletePlaylist` → `PlaylistService.deletePlaylist` (C13, C14) |

#### Gửi lên

Trên đường dẫn: `{playlistId}` là số (mã playlist). Ví dụ `/api/playlists/3`.

Không có body.

#### Thành công

Mã 200, trả về:

```json
{
  "message": "Playlist deleted"
}
```

#### Lỗi riêng

| Mã | `message` | Khi nào | Giao diện nên làm |
|---|---|---|---|
| 400 | `Playlist does not exist` | Không có playlist với id đó, hoặc đã xóa rồi (bấm xóa 2 lần) | Hiện trang "Không tìm thấy playlist", gọi lại danh sách playlist của tôi |
| 403 | `You do not have permission to access this resource` | Playlist có thật nhưng không phải của bạn, kể cả khi playlist đó công khai | Ẩn mọi nút sửa (dựa vào `isOwner`), tải lại chi tiết playlist |
| 400 | `Invalid parameter: playlistId` | `playlistId` trên đường dẫn không phải số | Lỗi code frontend: kiểm tra id lấy từ đường dẫn trang |

Lỗi chung của mọi API (401, 429, 500): xem E0.5.

#### Server làm gì

1. Tìm playlist, kiểm tra người gọi là chủ.
2. Xóa mọi dòng của playlist trong `playlist_songs` (phải xóa trước vì khóa ngoại), rồi xóa dòng `playlists`.
3. Gửi ngay các câu xóa xuống MySQL (`flush`): lỗi thì lỗi ở đây, ảnh bìa chưa bị xóa oan.
4. Xóa file ảnh bìa riêng (nếu có).

Dữ liệu thay đổi:

- MySQL: xóa các dòng `playlist_songs` của playlist, xóa 1 dòng `playlists`.
- Ổ đĩa: xóa ảnh bìa riêng (nếu có).
- Bài hát gốc không bị ảnh hưởng.

#### Thử nhanh

Chạy trước 1 dòng `TOKEN=<token của bạn>`, rồi:

```bash
curl -X DELETE "http://157.66.100.87:8080/api/playlists/3" \
  -H "Authorization: Bearer $TOKEN"
```

#### Lưu ý cho frontend

- **Xóa hẳn**, không khôi phục được. Backend không hỏi lại: frontend bắt buộc hỏi xác nhận trước khi gọi.
- Thành công: bỏ playlist khỏi danh sách E2 đang cất, rời khỏi trang chi tiết.
- Playlist đang phát trong trình phát: các bài vẫn phát tiếp bình thường (file nhạc không bị xóa).

---

### E11. Bảng tra nhanh 10 API

| # | Method | Đường dẫn | Ai gọi | Gửi lên | Thành công trả về |
|---|---|---|---|---|---|
| E1 | POST | `/api/playlists` | Đã đăng nhập | form-data `name`, `description`, `isPublic`, `songIds`, `cover` | Chi tiết playlist (kèm bài) |
| E2 | GET | `/api/playlists/me` | Đã đăng nhập | — | Mảng playlist (không kèm bài) |
| E3 | GET | `/api/playlists/users/{userId}` | Đã đăng nhập | — | Mảng playlist (không kèm bài) |
| E4 | GET | `/api/playlists/{playlistId}` | Chủ, hoặc ai cũng được nếu công khai | — | Chi tiết playlist (kèm bài) |
| E5 | PUT | `/api/playlists/{playlistId}` | Chủ playlist | JSON `name`, `description`, `isPublic` | Chi tiết playlist (kèm bài) |
| E6 | PUT | `/api/playlists/{playlistId}/cover` | Chủ playlist | form-data `cover` | Chi tiết playlist (kèm bài) |
| E7 | DELETE | `/api/playlists/{playlistId}/cover` | Chủ playlist | — | Chi tiết playlist (kèm bài) |
| E8 | POST | `/api/playlists/{playlistId}/songs/{songId}` | Chủ playlist | — | Chi tiết playlist (kèm bài) |
| E9 | DELETE | `/api/playlists/{playlistId}/songs/{songId}` | Chủ playlist | — | Chi tiết playlist (kèm bài) |
| E10 | DELETE | `/api/playlists/{playlistId}` | Chủ playlist | — | `message` |

Ảnh bìa (`/uploads/...`) không phải API: mở thẳng bằng `BASE_URL + coverUrl`, không cần token (E0.7).

---

## PHẦN W — HƯỚNG DẪN CHO BẠN LÀM FRONTEND WEB (REACT)

Phần này viết cho bạn làm web bằng React. Phần này nối tiếp Phần W của `docs/user.md` và `docs/song.md`: file gọi API chung (`client.js`), lưu đăng nhập (`AuthContext`), xử lý lỗi (`errors.js`), hàm tiện ích (`media.js`), trình phát nhạc (`PlayerContext`) đã có ở đó. Ở đây chỉ nói những gì riêng của module Playlist.

Chi tiết từng API (gửi gì, nhận gì, lỗi gì): Phần E.

### W1. Bức tranh chung

#### W1.1. Các màn hình của module Playlist

| Màn hình | Ai thấy | API dùng | Hướng dẫn |
|---|---|---|---|
| Thanh bên "Playlist của tôi" (hoặc trang Thư viện) | Mọi người | E2 | W6.1 |
| Hộp tạo playlist: đặt tên, chọn bài, chọn ảnh | Mọi người | E1, tìm bài của module Song (`docs/song.md` E2) | W6.2 |
| Trang chi tiết playlist `/playlists/:playlistId` | Chủ, hoặc ai cũng được nếu công khai | E4 | W6.3 |
| Sửa thông tin, đổi / gỡ ảnh bìa, xóa playlist | Chủ | E5, E6, E7, E10 | W6.4 |
| Bỏ bài khỏi playlist | Chủ | E9 | W6.5 |
| Menu "Thêm vào playlist" trên mỗi bài hát | Mọi người | E2, E8 | W6.6 |
| Trang cá nhân `/users/:userId`: mục "Playlist công khai" | Mọi người | E3 | W6.7 |
| Phát cả playlist theo thứ tự | Mọi người | File nhạc, `docs/song.md` E4 | W6.8 |

#### W1.2. Cấu trúc thư mục gợi ý

Thêm vào cấu trúc đã có ở `docs/user.md` W2.3 và `docs/song.md` W1.2:

| Thư mục | File | Dùng để | Xem |
|---|---|---|---|
| `api/` | `playlistApi.js` | 10 hàm gọi 10 API của module Playlist | W3 |
| | `viPlaylist.js` | Bảng dịch message của module Playlist | W5.1 |
| `playlist/` | `MyPlaylistsContext.jsx` | Danh sách "Playlist của tôi" dùng chung cả web | W5.4 |
| | `PlaylistSidebar.jsx` | Thanh bên | W6.1 |
| | `CreatePlaylistModal.jsx` | Hộp tạo playlist | W6.2 |
| | `EditPlaylistModal.jsx` | Hộp sửa thông tin | W6.4 |
| | `AddToPlaylistMenu.jsx` | Menu "Thêm vào playlist" | W6.6 |
| `pages/` | `PlaylistPage.jsx`, `UserPage.jsx` | Trang chi tiết playlist, trang cá nhân | W6.3, W6.7 |
| `player/` | `PlayerContext.jsx` (viết lại) | Thêm hàng chờ để phát cả playlist | W6.8 |
| `utils/` | `playlist.js` | Ảnh bìa mặc định, tổng thời lượng, kiểm tra ảnh trước khi gửi | W4 |
| `public/` | `default-playlist.png` | Ảnh mặc định khi `coverUrl` là `null` (tự chọn 1 ảnh vuông) | W4 |

#### W1.3. Ba điều phải nhớ khi làm module Playlist

| Điều | Vì sao |
|---|---|
| Mọi API sửa (E5 → E9) trả luôn chi tiết mới nhất | Thay dữ liệu đang hiện bằng response, không gọi lại E4 |
| Dùng `isOwner` để hiện / ẩn nút sửa | Người khác bấm sửa sẽ nhận 403 |
| Danh sách "Playlist của tôi" dùng ở nhiều chỗ (thanh bên, menu thêm bài) | Cất 1 chỗ (W5.4), sửa ở đâu cũng cập nhật chỗ đó |

---

### W2. Chuẩn bị

Dùng lại nguyên các file ở 2 tài liệu kia:

| File | Ở đâu |
|---|---|
| `src/api/client.js` (axios dùng chung, tự gắn token, bắt 401) | `docs/user.md` W3.1, sửa thêm ở `docs/song.md` W3.1 |
| `src/auth/AuthContext.jsx` | `docs/user.md` W4.2 |
| `src/auth/RequireAuth.jsx` | `docs/user.md` W4.3 |
| `src/api/errors.js`, `src/api/viSong.js` | `docs/user.md` W5.1, `docs/song.md` W5.1 (sẽ mở rộng tiếp ở W5.1 dưới đây) |
| `src/api/songApi.js` (dùng hàm `search` để chọn bài) | `docs/song.md` W3.2 |
| `src/utils/media.js` (`mediaUrl`, `formatDuration`, `formatDateTime`) | `docs/song.md` W4 |
| `src/player/PlayerContext.jsx` | `docs/song.md` W6.3 (sẽ viết lại ở W6.8 dưới đây) |

Khai báo thêm 2 trang (cùng chỗ khai báo `<Routes>` ở `docs/user.md` W4.3):

```jsx
<Route path="/playlists/:playlistId" element={<RequireAuth><PlaylistPage /></RequireAuth>} />
<Route path="/users/:userId" element={<RequireAuth><UserPage /></RequireAuth>} />
```

Bọc ứng dụng thêm 1 lớp `MyPlaylistsProvider` (W5.4) trong `main.jsx`. Phải nằm trong `AuthProvider`, vì nó cần biết ai đang đăng nhập:

```jsx
<BrowserRouter>
  <AuthProvider>
    <MyPlaylistsProvider>
      <PlayerProvider>
        <App />
      </PlayerProvider>
    </MyPlaylistsProvider>
  </AuthProvider>
</BrowserRouter>
```

---

### W3. File gọi API: `src/api/playlistApi.js`

```js
import client from "./client";

// Mọi hàm trả thẳng dữ liệu (res.data), lỗi thì ném ra để màn hình tự bắt
const data = (res) => res.data;

// Tạo FormData cho E1. songIds lặp lại key, mỗi lần 1 id, đúng thứ tự
function createForm({ name, description, isPublic, songIds, cover }) {
  const form = new FormData();
  form.append("name", name);
  if (description) form.append("description", description);
  form.append("isPublic", isPublic ? "true" : "false");
  songIds.forEach((id) => form.append("songIds", String(id)));
  if (cover) form.append("cover", cover); // File lấy từ <input type="file">
  return form;
}

export const playlistApi = {
  create: (input) => client.post("/api/playlists", createForm(input)).then(data),                   // E1
  mine: () => client.get("/api/playlists/me").then(data),                                           // E2
  publicOf: (userId) => client.get(`/api/playlists/users/${userId}`).then(data),                    // E3
  detail: (playlistId) => client.get(`/api/playlists/${playlistId}`).then(data),                    // E4
  update: (playlistId, { name, description, isPublic }) =>                                          // E5
    client.put(`/api/playlists/${playlistId}`, { name, description: description || null, isPublic }).then(data),
  updateCover: (playlistId, file) => {                                                              // E6
    const form = new FormData();
    form.append("cover", file);
    return client.put(`/api/playlists/${playlistId}/cover`, form).then(data);
  },
  removeCover: (playlistId) => client.delete(`/api/playlists/${playlistId}/cover`).then(data),      // E7
  addSong: (playlistId, songId) => client.post(`/api/playlists/${playlistId}/songs/${songId}`).then(data),      // E8
  removeSong: (playlistId, songId) => client.delete(`/api/playlists/${playlistId}/songs/${songId}`).then(data), // E9
  remove: (playlistId) => client.delete(`/api/playlists/${playlistId}`).then(data),                 // E10
};
```

| Chỗ | Giải thích |
|---|---|
| `createForm` | E1 nhận form-data. `songIds` phải `append` từng id, không gửi cả mảng 1 lần |
| `isPublic ? "true" : "false"` | Form-data chỉ chứa chữ, nên gửi chữ `"true"` / `"false"` |
| `description: description \|\| null` ở `update` | Ô mô tả để trống thì gửi `null` (server xóa mô tả). Muốn giữ mô tả thì phải truyền mô tả hiện tại vào |
| Không tự đặt `Content-Type` | Gửi `FormData` thì axios tự điền `multipart/form-data` kèm `boundary`. Tự đặt là server không đọc được |
| Không có `timeout: 0` | Ảnh bìa tối đa 2MB, gửi nhanh, giới hạn 20 giây của `client.js` là đủ |

---

### W4. Hàm tiện ích: `src/utils/playlist.js`

```js
import { mediaUrl } from "./media";

// Ảnh mặc định: đặt 1 file ảnh vuông tên default-playlist.png vào thư mục public/
const DEFAULT_COVER = "/default-playlist.png";

// Giới hạn của backend, để kiểm tra trước khi gửi
export const LIMITS = {
  maxPlaylists: 50,
  maxSongs: 200,
  nameMax: 100,
  descriptionMax: 300,
  coverMaxBytes: 2 * 1024 * 1024,
  coverTypes: ["image/jpeg", "image/png", "image/webp"],
};

// coverUrl của playlist (có thể null) → địa chỉ ảnh để gắn vào <img>
export function playlistCover(coverUrl) {
  return mediaUrl(coverUrl) ?? DEFAULT_COVER;
}

// Tổng thời lượng: 3725 giây → "1 giờ 2 phút"
export function totalDuration(items) {
  const total = items.reduce((sum, item) => sum + item.song.durationSeconds, 0);
  const h = Math.floor(total / 3600);
  const m = Math.floor((total % 3600) / 60);
  return h > 0 ? `${h} giờ ${m} phút` : `${m} phút`;
}

// "2026-11-08T22:30:00.120001" → "08/11/2026" (cột "Ngày thêm")
export function formatDate(value) {
  if (!value) return "";
  const [y, m, d] = value.split("T")[0].split("-");
  return `${d}/${m}/${y}`;
}

// Kiểm tra ảnh bìa trước khi gửi (E1, E6). Trả câu lỗi, hoặc null nếu ảnh hợp lệ
export function checkCover(file) {
  if (!LIMITS.coverTypes.includes(file.type)) return "Chỉ nhận ảnh JPG, PNG hoặc WEBP";
  if (file.size > LIMITS.coverMaxBytes) return "Ảnh tối đa 2MB";
  return null;
}

// "Song does not exist: 22" → 22. Message khác → null
export function songIdFromMessage(message) {
  const match = /^Song does not exist: (\d+)$/.exec(message ?? "");
  return match ? Number(match[1]) : null;
}

// Xáo trộn (nút "Phát ngẫu nhiên"). Trả mảng mới, không sửa mảng cũ
export function shuffle(list) {
  const copy = [...list];
  for (let i = copy.length - 1; i > 0; i--) {
    const k = Math.floor(Math.random() * (i + 1));
    [copy[i], copy[k]] = [copy[k], copy[i]];
  }
  return copy;
}
```

| Hàm | Vì sao cần |
|---|---|
| `playlistCover` | `coverUrl` có thể `null` (playlist không có ảnh riêng, bài đầu tiên cũng không có ảnh). Không xử lý là hiện ảnh vỡ |
| `formatDate` | Cắt chuỗi thay vì dùng `new Date(...)`, để không bị trình duyệt tự đổi múi giờ (E0.6) |
| `checkCover` | Server xét loại file khai báo (`file.type`) và dung lượng. Kiểm tra trước đỡ phải tải lên rồi mới biết sai |
| `songIdFromMessage` | Tạo playlist gặp bài không còn phát hành, server báo kèm id (E1). Lấy id để bỏ bài đó khỏi danh sách đã chọn |

---

### W5. Xử lý lỗi và dữ liệu dùng chung

#### W5.1. Thêm bảng dịch của module Playlist vào `src/api/errors.js`

Tạo file `src/api/viPlaylist.js`. Chỉ gồm các message chưa có trong bảng của module User và Song (lỗi ảnh, lỗi đăng nhập... đã có sẵn):

```js
// Bảng dịch message riêng của module Playlist (W5.3): message gốc của server → câu hiển thị
// Message dùng chung (lỗi ảnh, đăng nhập, quyền...) đã có trong VI_USER, VI_SONG
export const VI_PLAYLIST = {
  // ----- Kiểm tra dữ liệu gửi lên (ô nhập sai mẫu) -----
  "Name is required": "Vui lòng nhập tên playlist",
  "Name must not exceed 100 characters": "Tên playlist tối đa 100 ký tự",
  "Description must not exceed 300 characters": "Mô tả tối đa 300 ký tự",
  "isPublic is required": "Vui lòng chọn công khai hoặc riêng tư",
  "At least 1 song is required": "Vui lòng chọn ít nhất 1 bài hát",
  "Maximum 200 songs per playlist": "Playlist chỉ chứa tối đa 200 bài",
  // ----- Playlist và bài trong playlist -----
  "Maximum 50 playlists per account": "Bạn chỉ tạo được tối đa 50 playlist",
  "Song is already in this playlist": "Bài hát đã có trong playlist này",
  "Song is not in this playlist": "Bài hát không còn trong playlist",
  "Playlist does not exist": "Playlist không tồn tại hoặc đã bị xóa",
  "This playlist is private": "Playlist này đang ở chế độ riêng tư",
  "Playlist has no custom cover": "Playlist chưa có ảnh bìa riêng",
};

// Message có phần thay đổi (id bài hát): [biểu thức chính quy, câu tiếng Việt]
// $1 trong câu tiếng Việt được thay bằng số lấy ra từ message
export const VI_PLAYLIST_PATTERNS = [
  [/^Song does not exist: (\d+)$/, "Có bài hát (id $1) không còn phát hành, vui lòng bỏ bài đó rồi tạo lại"],
];
```

Sửa `src/api/errors.js` (bản đã sửa ở `docs/song.md` W5.1), 3 chỗ:

| # | Chỗ | Sửa thành |
|---|---|---|
| 1 | Đầu file | Thêm dòng `import { VI_PLAYLIST, VI_PLAYLIST_PATTERNS } from "./viPlaylist";` |
| 2 | `export const VI = { ...VI_USER, ...VI_SONG };` | `export const VI = { ...VI_USER, ...VI_SONG, ...VI_PLAYLIST };` |
| 3 | Dòng `for (const [regex, text] of VI_PATTERNS) {` trong `translateMessage` | `for (const [regex, text] of [...VI_PATTERNS, ...VI_PLAYLIST_PATTERNS]) {` |

Hàm `translateMessage` sau khi sửa:

```js
export function translateMessage(message) {
  if (!message) return null;
  if (VI[message]) return VI[message];
  for (const [regex, text] of [...VI_PATTERNS, ...VI_PLAYLIST_PATTERNS]) {
    const match = message.match(regex);
    if (match) return text.replace(/\$(\d)/g, (_, i) => match[Number(i)]);
  }
  return null;
}
```

`getErrorMessage` không phải sửa gì. Ví dụ: server trả `Song does not exist: 22`, hàm trả `Có bài hát (id 22) không còn phát hành, vui lòng bỏ bài đó rồi tạo lại`.

#### W5.2. Lỗi cần xử lý riêng ở module Playlist

Ngoài 4 lỗi chung ở `docs/user.md` W5.2 (401, 403, 429, lỗi mạng):

| Lỗi | Gặp ở | Làm gì |
|---|---|---|
| `Playlist does not exist` | Trang chi tiết, mọi nút sửa | Hiện trang "Không tìm thấy playlist" có nút về trang chủ. Gọi lại E2 (`reload` ở W5.4) vì có thể playlist đã bị xóa ở tab khác |
| `This playlist is private` | Trang chi tiết | Hiện trang "Playlist này đang ở chế độ riêng tư" |
| 403 | Mọi nút sửa | Không xảy ra nếu ẩn nút theo `isOwner`. Gặp thì tải lại chi tiết |
| `Song is already in this playlist`, 409 `Data already exists` | Menu "Thêm vào playlist" | Báo nhẹ "Bài hát đã có trong playlist" (W6.6). Không phải lỗi nặng |
| `Song does not exist: <id>` | Tạo playlist | Bỏ bài có id đó khỏi danh sách đã chọn, cho bấm Tạo lại (W6.2) |

#### W5.3. Bảng dịch toàn bộ message của module Playlist

Đây là mọi message module Playlist có thể trả về: 30 message, đúng từng chữ trong code. Cột "Có sẵn ở" cho biết câu tiếng Việt nằm ở bảng nào (`VI_USER`, `VI_SONG` có từ trước, `VI_PLAYLIST` mới thêm ở W5.1). Message có chữ `N`, `<id>`, `<tên>` là phần thay đổi, được so khớp bằng biểu thức chính quy.

**1. Kiểm tra dữ liệu gửi lên (ô nhập sai mẫu)**

| `message` server trả về | Mã | Hiện cho người dùng | Có sẵn ở | Nên làm |
|---|---|---|---|---|
| `Name is required` | 400 | Vui lòng nhập tên playlist | `VI_PLAYLIST` | Báo đỏ ô tên playlist |
| `Name must not exceed 100 characters` | 400 | Tên playlist tối đa 100 ký tự | `VI_PLAYLIST` | Hiện bộ đếm x/100 dưới ô tên |
| `Description must not exceed 300 characters` | 400 | Mô tả tối đa 300 ký tự | `VI_PLAYLIST` | Hiện bộ đếm x/300 dưới ô mô tả |
| `isPublic is required` | 400 | Vui lòng chọn công khai hoặc riêng tư | `VI_PLAYLIST` | Lỗi code frontend: luôn gửi `isPublic` là `true` hoặc `false` |
| `At least 1 song is required` | 400 | Vui lòng chọn ít nhất 1 bài hát | `VI_PLAYLIST` | Khóa nút Tạo khi chưa chọn bài nào |
| `Maximum 200 songs per playlist` | 400 | Playlist chỉ chứa tối đa 200 bài | `VI_PLAYLIST` | Không cho chọn thêm khi đã đủ 200 |
| `Invalid value for <tên trường>` | 400 | Dữ liệu gửi lên không hợp lệ | `VI_PATTERNS` (Song) | Lỗi code frontend: `isPublic` phải là `true` / `false`, mỗi `songIds` phải là 1 số |
| `Invalid parameter: <tên>` | 400 | Đường dẫn hoặc tham số không hợp lệ | `VI_PATTERNS` (Song) | Lỗi code frontend: `playlistId`, `songId`, `userId` trên đường dẫn phải là số |
| `Invalid request data` | 400 | Dữ liệu gửi lên không hợp lệ | `VI_SONG` | Lỗi code frontend: kiểm tra JSON gửi lên, `isPublic` phải là `true` / `false` không có dấu nháy |

**2. Playlist và bài trong playlist**

| `message` server trả về | Mã | Hiện cho người dùng | Có sẵn ở | Nên làm |
|---|---|---|---|---|
| `Maximum 50 playlists per account` | 400 | Bạn chỉ tạo được tối đa 50 playlist | `VI_PLAYLIST` | Khóa nút Tạo playlist khi đã có 50 |
| `Song does not exist: <id>` | 400 | Có bài hát (id X) không còn phát hành, vui lòng bỏ bài đó rồi tạo lại | `VI_PLAYLIST_PATTERNS` | Bỏ bài có id đó khỏi danh sách đã chọn, cho bấm Tạo lại |
| `Song does not exist` | 400 | Bài hát không tồn tại hoặc không còn phát hành | `VI_SONG` | Báo bài không còn phát hành, đóng menu |
| `Song is already in this playlist` | 400 | Bài hát đã có trong playlist này | `VI_PLAYLIST` | Báo nhẹ (không phải lỗi nặng), đóng menu |
| `Song is not in this playlist` | 400 | Bài hát không còn trong playlist | `VI_PLAYLIST` | Tải lại chi tiết playlist |
| `Playlist does not exist` | 400 | Playlist không tồn tại hoặc đã bị xóa | `VI_PLAYLIST` | Hiện trang "Không tìm thấy playlist", gọi lại danh sách playlist của tôi |
| `This playlist is private` | 400 | Playlist này đang ở chế độ riêng tư | `VI_PLAYLIST` | Hiện trang thông báo riêng tư, có nút quay lại |
| `Playlist has no custom cover` | 400 | Playlist chưa có ảnh bìa riêng | `VI_PLAYLIST` | Chỉ hiện nút Gỡ ảnh bìa khi `hasCustomCover` là `true` |
| `User does not exist` | 400 | Không tìm thấy tài khoản | `VI_SONG` | Gần như không gặp. Đăng xuất, đăng nhập lại |

**3. Ảnh bìa**

| `message` server trả về | Mã | Hiện cho người dùng | Có sẵn ở | Nên làm |
|---|---|---|---|---|
| `File is required` | 400 | Vui lòng chọn file | `VI_SONG` | Lỗi code frontend: key phải đúng là `cover` |
| `Image file is required` | 400 | File ảnh rỗng, vui lòng chọn ảnh khác | `VI_SONG` | Báo chọn ảnh khác |
| `Image must not exceed 2MB` | 400 | Ảnh tối đa 2MB | `VI_SONG` | Kiểm tra dung lượng trước khi gửi |
| `Only JPG, PNG or WEBP images are allowed` | 400 | Chỉ nhận ảnh JPG, PNG hoặc WEBP | `VI_SONG` | Kiểm tra loại ảnh trước khi gửi |
| `Invalid or corrupted image file` | 400 | File không phải ảnh hợp lệ hoặc đã bị hỏng | `VI_SONG` | Báo chọn ảnh khác |
| `File is too large` | 413 | File quá lớn | `VI_SONG` | Kiểm tra dung lượng trước khi gửi (ảnh tối đa 2MB) |

**4. Đăng nhập, quyền, hệ thống**

| `message` server trả về | Mã | Hiện cho người dùng | Có sẵn ở | Nên làm |
|---|---|---|---|---|
| `Unauthorized, please login` | 401 | Vui lòng đăng nhập lại | `VI_SONG` | Xóa token, chuyển về trang đăng nhập |
| `Your session has ended. Your account may have been logged in on another device` | 401 | Phiên đăng nhập đã kết thúc (có thể tài khoản vừa đăng nhập ở nơi khác). Vui lòng đăng nhập lại | `VI_SONG` | Xóa token, báo cho người dùng, chuyển về trang đăng nhập |
| `You do not have permission to access this resource` | 403 | Bạn không có quyền thực hiện thao tác này | `VI_SONG` | Ẩn mọi nút sửa (dựa vào `isOwner`), tải lại chi tiết playlist |
| `Data already exists` | 409 | Dữ liệu vừa bị trùng, vui lòng thử lại | `VI_SONG` | Ở nút Thêm vào playlist: coi như bài đã có trong playlist |
| `Too many requests. Please try again in N seconds` | 429 | Bạn thao tác quá nhanh, vui lòng thử lại sau N giây | Xử lý riêng mã 429 | Đọc header Retry-After, khóa nút đúng số giây |
| `Internal server error` | 500 | Hệ thống đang gặp sự cố, vui lòng thử lại sau | `VI_SONG` | Báo backend kèm thời điểm và API bị lỗi |

#### W5.4. `src/playlist/MyPlaylistsContext.jsx`: danh sách "Playlist của tôi" dùng chung

Thanh bên, menu "Thêm vào playlist", hộp tạo playlist đều cần danh sách playlist của người đang đăng nhập. Gọi E2 1 lần rồi cất ở đây, các màn hình khác lấy ra dùng.

```jsx
import { createContext, useContext, useEffect, useState } from "react";
import { playlistApi } from "../api/playlistApi";
import { useAuth } from "../auth/AuthContext";

const MyPlaylistsContext = createContext(null);

// Chi tiết playlist (E1, E4 → E9) → 1 ô trong danh sách (giống phần tử của E2)
function toSummary(d) {
  return {
    id: d.id, name: d.name, coverUrl: d.coverUrl, isPublic: d.isPublic,
    ownerId: d.ownerId, ownerName: d.ownerName, songCount: d.songCount,
    createdAt: d.createdAt, updatedAt: d.updatedAt,
  };
}

export function MyPlaylistsProvider({ children }) {
  const { user } = useAuth();
  const [playlists, setPlaylists] = useState([]);
  const [loading, setLoading] = useState(false);

  async function reload() {
    setLoading(true);
    try {
      setPlaylists(await playlistApi.mine()); // E2: mới tạo đứng trước
    } finally {
      setLoading(false);
    }
  }

  // Đăng nhập (hoặc đổi tài khoản) thì tải, đăng xuất thì xóa
  useEffect(() => {
    if (user) reload().catch(() => {});
    else setPlaylists([]);
  }, [user?.id]);

  // Gọi sau mỗi lần tạo / sửa thành công, truyền vào response (chi tiết playlist)
  function saveDetail(detail) {
    if (!detail.isOwner) return; // playlist của người khác không thuộc danh sách này
    const summary = toSummary(detail);
    setPlaylists((list) =>
      list.some((p) => p.id === summary.id)
        ? list.map((p) => (p.id === summary.id ? summary : p))
        : [summary, ...list], // playlist mới: lên đầu, đúng thứ tự E2
    );
  }

  // Gọi sau khi xóa playlist (E10)
  function removeLocal(playlistId) {
    setPlaylists((list) => list.filter((p) => p.id !== playlistId));
  }

  return (
    <MyPlaylistsContext.Provider value={{ playlists, loading, reload, saveDetail, removeLocal }}>
      {children}
    </MyPlaylistsContext.Provider>
  );
}

export function useMyPlaylists() {
  return useContext(MyPlaylistsContext);
}
```

| Chỗ | Giải thích |
|---|---|
| `toSummary` | Chi tiết playlist có đủ mọi trường của 1 ô danh sách. Đổi sang ô danh sách để khỏi gọi lại E2 sau mỗi lần sửa |
| `saveDetail` | Có rồi thì thay, chưa có thì thêm lên đầu. `coverUrl`, `songCount` của chi tiết và của E2 tính giống hệt nhau, nên thay thẳng được |
| `[user?.id]` | Chỉ tải lại khi đổi tài khoản, không tải lại mỗi lần hồ sơ thay đổi (ví dụ đổi ảnh đại diện) |
| `if (!detail.isOwner) return` | Xem playlist công khai của người khác không được làm danh sách của mình đổi |

---

### W6. Từng màn hình

Mọi đoạn code dưới đây dùng `getErrorMessage`, `getRawMessage` (ở `src/api/errors.js`) để hiện lỗi, và `useMyPlaylists` (W5.4) để cập nhật danh sách.

#### W6.1. Thanh bên "Playlist của tôi": `src/playlist/PlaylistSidebar.jsx`

```jsx
import { useState } from "react";
import { Link } from "react-router-dom";
import { useMyPlaylists } from "./MyPlaylistsContext";
import CreatePlaylistModal from "./CreatePlaylistModal";
import { LIMITS, playlistCover } from "../utils/playlist";

export default function PlaylistSidebar() {
  const { playlists, loading } = useMyPlaylists();
  const [creating, setCreating] = useState(false);
  const full = playlists.length >= LIMITS.maxPlaylists;

  return (
    <aside className="playlist-sidebar">
      <button onClick={() => setCreating(true)} disabled={full}>+ Tạo playlist</button>
      {full && <p className="hint">Tối đa {LIMITS.maxPlaylists} playlist</p>}

      {loading && playlists.length === 0 && <p>Đang tải...</p>}
      {!loading && playlists.length === 0 && <p>Bạn chưa có playlist nào</p>}

      {/* Hiện đúng thứ tự server trả (mới tạo trước), không tự sắp xếp */}
      {playlists.map((p) => (
        <Link key={p.id} to={`/playlists/${p.id}`} className="playlist-item">
          <img src={playlistCover(p.coverUrl)} alt="" width={48} height={48} />
          <div>
            <div>{p.name} {!p.isPublic && <span title="Riêng tư">🔒</span>}</div>
            <small>{p.songCount} bài hát</small>
          </div>
        </Link>
      ))}

      {creating && <CreatePlaylistModal onClose={() => setCreating(false)} />}
    </aside>
  );
}
```

- Danh sách đã có sẵn trong `useMyPlaylists()`, không tự gọi E2 ở đây.
- Biểu tượng ổ khóa chỉ hiện khi `isPublic === false`.
- `songCount` chỉ đếm bài đang phát hành (E2).

#### W6.2. Tạo playlist: `src/playlist/CreatePlaylistModal.jsx`

Hộp tạo playlist gồm: tên, mô tả, công tắc công khai, ảnh bìa (không bắt buộc), ô tìm và chọn bài (bắt buộc ít nhất 1 bài).

```jsx
import { useEffect, useState } from "react";
import { useNavigate } from "react-router-dom";
import { playlistApi } from "../api/playlistApi";
import { songApi } from "../api/songApi";
import { getErrorMessage, getRawMessage } from "../api/errors";
import { useMyPlaylists } from "./MyPlaylistsContext";
import { mediaUrl } from "../utils/media";
import { checkCover, LIMITS, songIdFromMessage } from "../utils/playlist";

// initialSong: bài được chọn sẵn khi mở từ menu "Thêm vào playlist → Tạo playlist mới" (W6.6)
export default function CreatePlaylistModal({ initialSong = null, onClose }) {
  const navigate = useNavigate();
  const { saveDetail } = useMyPlaylists();

  const [name, setName] = useState("");
  const [description, setDescription] = useState("");
  const [isPublic, setIsPublic] = useState(false);          // mặc định riêng tư
  const [cover, setCover] = useState(null);                 // File hoặc null
  const [preview, setPreview] = useState(null);             // địa chỉ tạm để xem trước ảnh
  const [selected, setSelected] = useState(initialSong ? [initialSong] : []); // đúng thứ tự bấm chọn
  const [keyword, setKeyword] = useState("");
  const [results, setResults] = useState([]);
  const [error, setError] = useState("");
  const [saving, setSaving] = useState(false);

  // Tìm bài: chờ ngừng gõ 300ms rồi mới gọi (docs/song.md E2, W6.2)
  useEffect(() => {
    const timer = setTimeout(async () => {
      if (keyword.trim() === "") return setResults([]);
      try {
        const page = await songApi.search(keyword.trim(), 0, 20);
        setResults(page.content);
      } catch (e) {
        setError(getErrorMessage(e));
      }
    }, 300);
    return () => clearTimeout(timer);
  }, [keyword]);

  // Dọn địa chỉ xem trước khi đổi ảnh hoặc đóng hộp
  useEffect(() => () => preview && URL.revokeObjectURL(preview), [preview]);

  function pickCover(e) {
    const file = e.target.files[0];
    e.target.value = ""; // cho phép chọn lại đúng file vừa chọn
    if (!file) return;
    const problem = checkCover(file);
    if (problem) return setError(problem);
    setError("");
    setCover(file);
    setPreview(URL.createObjectURL(file));
  }

  function addSong(song) {
    if (selected.some((s) => s.id === song.id)) return;        // không chọn trùng
    if (selected.length >= LIMITS.maxSongs) return setError("Playlist chỉ chứa tối đa 200 bài");
    setSelected([...selected, song]);
  }

  function removeSelected(songId) {
    setSelected(selected.filter((s) => s.id !== songId));
  }

  async function submit(e) {
    e.preventDefault();
    // Kiểm tra trước, giống luật của server (E1)
    if (name.trim() === "") return setError("Vui lòng nhập tên playlist");
    if (name.length > LIMITS.nameMax) return setError("Tên playlist tối đa 100 ký tự");
    if (description.length > LIMITS.descriptionMax) return setError("Mô tả tối đa 300 ký tự");
    if (selected.length === 0) return setError("Vui lòng chọn ít nhất 1 bài hát");

    setSaving(true);
    setError("");
    try {
      const detail = await playlistApi.create({
        name, description, isPublic, cover,
        songIds: selected.map((s) => s.id),
      });
      saveDetail(detail);                       // lên đầu thanh bên
      onClose();
      navigate(`/playlists/${detail.id}`, { state: { detail } }); // trang chi tiết dùng luôn, khỏi gọi E4
    } catch (err) {
      const badId = songIdFromMessage(getRawMessage(err));
      if (badId !== null) {
        setSelected((list) => list.filter((s) => s.id !== badId)); // bỏ bài không còn phát hành
      }
      setError(getErrorMessage(err));
    } finally {
      setSaving(false);
    }
  }

  return (
    <div className="modal">
      <form onSubmit={submit}>
        <h2>Tạo playlist</h2>

        <label>Tên *
          <input value={name} onChange={(e) => setName(e.target.value)} maxLength={LIMITS.nameMax} />
          <small>{name.length}/{LIMITS.nameMax}</small>
        </label>

        <label>Mô tả
          <textarea value={description} onChange={(e) => setDescription(e.target.value)} maxLength={LIMITS.descriptionMax} />
          <small>{description.length}/{LIMITS.descriptionMax}</small>
        </label>

        <label>
          <input type="checkbox" checked={isPublic} onChange={(e) => setIsPublic(e.target.checked)} />
          Công khai (người khác xem được)
        </label>

        <label>Ảnh bìa (không bắt buộc)
          <input type="file" accept="image/jpeg,image/png,image/webp" onChange={pickCover} />
        </label>
        {preview && <img src={preview} alt="" width={120} height={120} />}

        <h3>Chọn bài hát *</h3>
        <input placeholder="Tìm tên bài hoặc nghệ sĩ" value={keyword} onChange={(e) => setKeyword(e.target.value)} />
        <ul>
          {results.map((song) => {
            const picked = selected.some((s) => s.id === song.id);
            return (
              <li key={song.id}>
                <img src={mediaUrl(song.coverUrl) ?? "/default-song.png"} alt="" width={32} height={32} />
                {song.title} – {song.artistName}
                <button type="button" onClick={() => addSong(song)} disabled={picked}>{picked ? "✓" : "+"}</button>
              </li>
            );
          })}
        </ul>

        <h3>Đã chọn ({selected.length}/{LIMITS.maxSongs})</h3>
        <ol>
          {selected.map((song) => (
            <li key={song.id}>
              {song.title} – {song.artistName}
              <button type="button" onClick={() => removeSelected(song.id)}>×</button>
            </li>
          ))}
        </ol>

        {error && <p className="error">{error}</p>}
        <button type="button" onClick={onClose}>Hủy</button>
        <button type="submit" disabled={saving || selected.length === 0}>{saving ? "Đang tạo..." : "Tạo"}</button>
      </form>
    </div>
  );
}
```

| Chỗ | Giải thích |
|---|---|
| `selected` giữ đúng thứ tự bấm chọn | Thứ tự `songIds` gửi lên là thứ tự bài trong playlist, sau này không đổi được |
| `maxLength` trên ô nhập | Trình duyệt không cho gõ quá giới hạn. Vẫn kiểm tra lại trong `submit` |
| `disabled={saving ...}` | Bấm Tạo 2 lần sẽ tạo 2 playlist giống nhau |
| `songIdFromMessage` | Gặp `Song does not exist: 22`: tự bỏ bài 22 khỏi danh sách, hiện câu báo, người dùng chỉ cần bấm Tạo lại |
| `navigate(..., { state: { detail } })` | Response của E1 đã là chi tiết đầy đủ, truyền sang trang chi tiết để hiện ngay (W6.3) |
| `URL.createObjectURL(file)` | Xem trước ảnh ngay trên máy, chưa gửi lên server |

#### W6.3. Trang chi tiết playlist: `src/pages/PlaylistPage.jsx`

```jsx
import { useEffect, useState } from "react";
import { Link, useLocation, useNavigate, useParams } from "react-router-dom";
import { playlistApi } from "../api/playlistApi";
import { getErrorMessage, getRawMessage } from "../api/errors";
import { useMyPlaylists } from "../playlist/MyPlaylistsContext";
import { usePlayer } from "../player/PlayerContext";
import EditPlaylistModal from "../playlist/EditPlaylistModal";
import { formatDuration, mediaUrl } from "../utils/media";
import { formatDate, playlistCover, shuffle, totalDuration } from "../utils/playlist";

export default function PlaylistPage() {
  const { playlistId } = useParams();
  const location = useLocation();
  const navigate = useNavigate();
  const { saveDetail, removeLocal, reload } = useMyPlaylists();
  const { playQueue } = usePlayer();

  // Vừa tạo xong (W6.2) thì có sẵn dữ liệu, khỏi chờ
  const [playlist, setPlaylist] = useState(location.state?.detail ?? null);
  const [pageError, setPageError] = useState(null);   // "private" | "missing" | câu lỗi khác
  const [error, setError] = useState("");
  const [editing, setEditing] = useState(false);

  useEffect(() => {
    setPageError(null);
    playlistApi.detail(playlistId)                     // E4
      .then(setPlaylist)
      .catch((e) => {
        const raw = getRawMessage(e);
        if (raw === "This playlist is private") setPageError("private");
        else if (raw === "Playlist does not exist") { setPageError("missing"); reload().catch(() => {}); }
        else setPageError(getErrorMessage(e));
      });
  }, [playlistId]);

  // Mọi API sửa trả chi tiết mới: thay trang, cập nhật thanh bên
  function applyDetail(detail) {
    setPlaylist(detail);
    saveDetail(detail);
  }

  async function removeSong(songId) {                  // E9 (W6.5)
    try {
      applyDetail(await playlistApi.removeSong(playlist.id, songId));
    } catch (e) {
      setError(getErrorMessage(e));
    }
  }

  async function deletePlaylist() {                    // E10 (W6.4)
    if (!window.confirm(`Xóa playlist "${playlist.name}"? Không thể hoàn tác.`)) return;
    try {
      await playlistApi.remove(playlist.id);
      removeLocal(playlist.id);
      navigate("/", { replace: true });
    } catch (e) {
      setError(getErrorMessage(e));
    }
  }

  if (pageError === "private") return <p>Playlist này đang ở chế độ riêng tư. <Link to="/">Về trang chủ</Link></p>;
  if (pageError === "missing") return <p>Không tìm thấy playlist. <Link to="/">Về trang chủ</Link></p>;
  if (pageError) return <p className="error">{pageError}</p>;
  if (!playlist) return <p>Đang tải...</p>;

  const songs = playlist.songs.map((item) => item.song); // hàng chờ phát, đúng thứ tự

  return (
    <div>
      <header className="playlist-header">
        <img src={playlistCover(playlist.coverUrl)} alt="" width={200} height={200} />
        <div>
          <small>{playlist.isPublic ? "Playlist công khai" : "Playlist riêng tư 🔒"}</small>
          <h1>{playlist.name}</h1>
          {playlist.description && <p>{playlist.description}</p>}
          <p>
            <Link to={`/users/${playlist.ownerId}`} state={{ ownerName: playlist.ownerName }}>{playlist.ownerName}</Link>
            {" • "}{playlist.songCount} bài hát{" • "}{totalDuration(playlist.songs)}
          </p>
          <button onClick={() => playQueue(songs, 0)} disabled={songs.length === 0}>▶ Phát</button>
          <button onClick={() => playQueue(shuffle(songs), 0)} disabled={songs.length === 0}>Phát ngẫu nhiên</button>
          {playlist.isOwner && <button onClick={() => setEditing(true)}>Sửa</button>}
          {playlist.isOwner && <button onClick={deletePlaylist}>Xóa playlist</button>}
        </div>
      </header>

      {error && <p className="error">{error}</p>}

      {playlist.songs.length === 0 ? (
        <p>Playlist này chưa có bài hát nào.</p>
      ) : (
        <table>
          <thead>
            <tr><th>#</th><th>Tiêu đề</th><th>Nghệ sĩ</th><th>Ngày thêm</th><th>Thời lượng</th>{playlist.isOwner && <th />}</tr>
          </thead>
          <tbody>
            {playlist.songs.map((item, index) => (
              <tr key={item.song.id} onDoubleClick={() => playQueue(songs, index)}>
                <td>{index + 1}</td>
                <td>
                  <img src={mediaUrl(item.song.coverUrl) ?? "/default-song.png"} alt="" width={40} height={40} />
                  {item.song.title}
                </td>
                <td>
                  {item.song.artistName}
                  {item.song.featuredArtists.length > 0 && ` (feat. ${item.song.featuredArtists.map((a) => a.artistName).join(", ")})`}
                </td>
                <td>{formatDate(item.addedAt)}</td>
                <td>{formatDuration(item.song.durationSeconds)}</td>
                {playlist.isOwner && (
                  <td><button onClick={() => removeSong(item.song.id)}>Xóa khỏi playlist</button></td>
                )}
              </tr>
            ))}
          </tbody>
        </table>
      )}

      {editing && (
        <EditPlaylistModal playlist={playlist} onSaved={applyDetail} onClose={() => setEditing(false)} />
      )}
    </div>
  );
}
```

| Chỗ | Giải thích |
|---|---|
| `location.state?.detail` | Vừa tạo xong thì hiện ngay dữ liệu từ E1, rồi vẫn gọi E4 1 lần cho chắc |
| `pageError` | 2 lỗi `This playlist is private`, `Playlist does not exist` hiện thành trang thông báo, không để trang trắng |
| `applyDetail` | Mọi API sửa trả chi tiết mới: thay cả trang, đồng thời cập nhật thanh bên (W5.4) |
| `playlist.isOwner &&` | Nút Sửa, Xóa, "Xóa khỏi playlist" chỉ hiện với chủ |
| `playQueue(songs, index)` | Phát từ bài được bấm, các bài sau nối tiếp (W6.8) |
| `key={item.song.id}` | 1 bài chỉ nằm 1 lần trong 1 playlist, nên `song.id` không trùng |
| Không tự sắp xếp `songs` | Server đã trả đúng thứ tự thêm |

#### W6.4. Sửa thông tin, đổi / gỡ ảnh bìa: `src/playlist/EditPlaylistModal.jsx`

```jsx
import { useState } from "react";
import { playlistApi } from "../api/playlistApi";
import { getErrorMessage } from "../api/errors";
import { checkCover, LIMITS, playlistCover } from "../utils/playlist";

export default function EditPlaylistModal({ playlist, onSaved, onClose }) {
  // Điền sẵn dữ liệu cũ. description null → ô trống
  const [name, setName] = useState(playlist.name);
  const [description, setDescription] = useState(playlist.description ?? "");
  const [isPublic, setIsPublic] = useState(playlist.isPublic);
  const [error, setError] = useState("");
  const [busy, setBusy] = useState(false);

  async function run(action) {
    setBusy(true);
    setError("");
    try {
      onSaved(await action());     // response là chi tiết mới
      return true;
    } catch (e) {
      setError(getErrorMessage(e));
      return false;
    } finally {
      setBusy(false);
    }
  }

  async function saveInfo(e) {
    e.preventDefault();
    if (name.trim() === "") return setError("Vui lòng nhập tên playlist");
    // E5 thay cả 3 thông tin: luôn gửi đủ name, description, isPublic
    if (await run(() => playlistApi.update(playlist.id, { name, description, isPublic }))) onClose();
  }

  function changeCover(e) {
    const file = e.target.files[0];
    e.target.value = "";
    if (!file) return;
    const problem = checkCover(file);
    if (problem) return setError(problem);
    run(() => playlistApi.updateCover(playlist.id, file));           // E6
  }

  return (
    <div className="modal">
      <form onSubmit={saveInfo}>
        <h2>Sửa thông tin playlist</h2>

        <img src={playlistCover(playlist.coverUrl)} alt="" width={160} height={160} />
        <label>Đổi ảnh bìa
          <input type="file" accept="image/jpeg,image/png,image/webp" onChange={changeCover} disabled={busy} />
        </label>
        {playlist.hasCustomCover && (
          <button type="button" disabled={busy} onClick={() => run(() => playlistApi.removeCover(playlist.id))}>
            Gỡ ảnh bìa
          </button>
        )}

        <label>Tên *
          <input value={name} onChange={(e) => setName(e.target.value)} maxLength={LIMITS.nameMax} />
        </label>
        <label>Mô tả
          <textarea value={description} onChange={(e) => setDescription(e.target.value)} maxLength={LIMITS.descriptionMax} />
        </label>
        <label>
          <input type="checkbox" checked={isPublic} onChange={(e) => setIsPublic(e.target.checked)} />
          Công khai
        </label>

        {error && <p className="error">{error}</p>}
        <button type="button" onClick={onClose}>Đóng</button>
        <button type="submit" disabled={busy}>Lưu</button>
      </form>
    </div>
  );
}
```

- Ảnh bìa đổi xong là lưu luôn (không chờ bấm Lưu). Hộp vẫn mở, ảnh trong hộp đổi theo vì `playlist` truyền vào đã được trang cha thay bằng chi tiết mới.
- Nút "Gỡ ảnh bìa" chỉ hiện khi `hasCustomCover === true` (E7).
- Bật / tắt công khai nhanh ngoài trang (không mở hộp) cũng phải gửi đủ 3 trường:

```js
const detail = await playlistApi.update(playlist.id, {
  name: playlist.name,
  description: playlist.description,   // giữ mô tả cũ
  isPublic: !playlist.isPublic,
});
```

Xóa playlist: đã có ở hàm `deletePlaylist` của W6.3. Bắt buộc hỏi xác nhận, vì xóa hẳn và không khôi phục được (E10).

#### W6.5. Bỏ bài khỏi playlist

Đã có ở hàm `removeSong` của W6.3. Thêm vài điều:

- Không cần hỏi xác nhận (thêm lại được), nhưng nên hiện thông báo ngắn "Đã xóa khỏi playlist".
- Bỏ rồi thêm lại thì bài về cuối danh sách.
- Bài đang phát trong trình phát không bị dừng.
- Gặp `Song is not in this playlist`: bài đã bị bỏ ở tab khác, tải lại trang (gọi lại E4).

#### W6.6. "Thêm vào playlist" trên mỗi bài hát: `src/playlist/AddToPlaylistMenu.jsx`

Đặt menu này ở mọi chỗ có bài hát: danh sách bài, kết quả tìm kiếm, trang nghệ sĩ, chi tiết bài, màn "Đang phát" (`docs/song.md` W6.1 → W6.5).

```jsx
import { useState } from "react";
import { playlistApi } from "../api/playlistApi";
import { getErrorMessage, getRawMessage } from "../api/errors";
import { useMyPlaylists } from "./MyPlaylistsContext";
import CreatePlaylistModal from "./CreatePlaylistModal";

// song: 1 bài hát (SongResponse). onDone(text): hiện thông báo ngắn
export default function AddToPlaylistMenu({ song, onDone, onClose }) {
  const { playlists, saveDetail } = useMyPlaylists();
  const [busyId, setBusyId] = useState(null);
  const [creating, setCreating] = useState(false);
  const [filter, setFilter] = useState("");

  async function add(playlist) {
    setBusyId(playlist.id);                  // khóa mục vừa bấm, tránh bấm 2 lần
    try {
      saveDetail(await playlistApi.addSong(playlist.id, song.id)); // E8: cập nhật songCount ở thanh bên
      onDone(`Đã thêm vào ${playlist.name}`);
      onClose();
    } catch (e) {
      const raw = getRawMessage(e);
      if (raw === "Song is already in this playlist" || raw === "Data already exists") {
        onDone(`Bài hát đã có trong ${playlist.name}`);
        onClose();
      } else {
        onDone(getErrorMessage(e));
      }
    } finally {
      setBusyId(null);
    }
  }

  if (creating) {
    return <CreatePlaylistModal initialSong={song} onClose={() => { setCreating(false); onClose(); }} />;
  }

  const shown = playlists.filter((p) => p.name.toLowerCase().includes(filter.trim().toLowerCase()));

  return (
    <div className="menu">
      <button onClick={() => setCreating(true)}>+ Tạo playlist mới</button>
      {playlists.length > 8 && (
        <input placeholder="Tìm playlist" value={filter} onChange={(e) => setFilter(e.target.value)} />
      )}
      {shown.map((p) => (
        <button key={p.id} onClick={() => add(p)} disabled={busyId !== null}>
          {p.name} {busyId === p.id && "..."}
        </button>
      ))}
      {playlists.length === 0 && <p>Bạn chưa có playlist nào</p>}
    </div>
  );
}
```

| Chỗ | Giải thích |
|---|---|
| `playlists` lấy từ `useMyPlaylists()` | Không gọi E2 mỗi lần mở menu |
| `saveDetail(...)` | Response của E8 là chi tiết mới, có `songCount` mới cho thanh bên |
| `Song is already in this playlist`, `Data already exists` | Đều nghĩa là bài đã nằm trong playlist: báo nhẹ, không phải lỗi |
| "+ Tạo playlist mới" | Mở hộp tạo với bài này chọn sẵn (W6.2) |
| Chỉ có playlist của mình | E8 chỉ cho chủ thêm bài, nên menu chỉ liệt kê E2 |

Các lỗi khác (dịch bằng `getErrorMessage`): `Song does not exist` (bài vừa bị ẩn), `Maximum 200 songs per playlist` (playlist đã đầy, kể cả khi `songCount` còn nhỏ hơn 200 vì có bài bị ẩn vẫn chiếm chỗ).

#### W6.7. Trang cá nhân: `src/pages/UserPage.jsx`

```jsx
import { useEffect, useState } from "react";
import { Link, useLocation, useParams } from "react-router-dom";
import { playlistApi } from "../api/playlistApi";
import { getErrorMessage } from "../api/errors";
import { useAuth } from "../auth/AuthContext";
import { playlistCover } from "../utils/playlist";

export default function UserPage() {
  const { userId } = useParams();
  const location = useLocation();
  const { user } = useAuth();
  const [playlists, setPlaylists] = useState(null);
  const [error, setError] = useState("");

  useEffect(() => {
    playlistApi.publicOf(userId).then(setPlaylists).catch((e) => setError(getErrorMessage(e))); // E3
  }, [userId]);

  const isMe = user && String(user.id) === userId;
  // Chưa có API hồ sơ công khai: lấy tên từ trang trước truyền sang, hoặc từ playlist đầu tiên
  const title = isMe ? user.username : location.state?.ownerName ?? playlists?.[0]?.ownerName ?? "Người dùng";

  if (error) return <p className="error">{error}</p>;
  if (!playlists) return <p>Đang tải...</p>;

  return (
    <div>
      <h1>{title}</h1>
      <h2>Playlist công khai</h2>
      {isMe && <small>Chỉ hiện playlist công khai. Playlist riêng tư của bạn nằm ở thanh bên.</small>}
      {playlists.length === 0 && <p>Chưa có playlist công khai nào.</p>}
      <div className="grid">
        {playlists.map((p) => (
          <Link key={p.id} to={`/playlists/${p.id}`}>
            <img src={playlistCover(p.coverUrl)} alt="" width={160} height={160} />
            <div>{p.name}</div>
            <small>{p.songCount} bài hát</small>
          </Link>
        ))}
      </div>
    </div>
  );
}
```

- E3 trả `[]` cho mọi trường hợp "không có gì để xem" (tài khoản không tồn tại, bị khóa, chưa có playlist công khai). Không cần phân biệt.
- `user.id`, `user.username` là hồ sơ của chính mình (`docs/user.md` E7).
- Backend chưa có API xem tên, ảnh đại diện của người khác. Tên lấy theo thứ tự: tên truyền từ trang trước (`state` của `Link` ở W6.3) → `ownerName` của playlist đầu tiên → chữ "Người dùng".

#### W6.8. Phát cả playlist: viết lại `src/player/PlayerContext.jsx`

Trình phát ở `docs/song.md` W6.3 chỉ phát từng bài lẻ, hết bài thì xin gợi ý. Để phát cả playlist cần thêm hàng chờ: 1 danh sách bài và vị trí bài đang phát. Thay toàn bộ file bằng bản dưới (các phần cũ giữ nguyên cách làm):

```jsx
import { createContext, useContext, useEffect, useRef, useState } from "react";
import { songApi } from "../api/songApi";
import { mediaUrl } from "../utils/media";

const PlayerContext = createContext(null);

export function PlayerProvider({ children }) {
  const audioRef = useRef(null);
  if (audioRef.current === null) audioRef.current = new Audio(); // 1 trình phát cho cả web

  const [song, setSong] = useState(null);        // bài đang phát (SongResponse)
  const [playing, setPlaying] = useState(false);
  const [time, setTime] = useState(0);           // vị trí đang phát, tính bằng giây
  const [queue, setQueue] = useState([]);        // hàng chờ (mảng SongResponse). Rỗng = đang phát bài lẻ
  const [index, setIndex] = useState(-1);        // vị trí bài đang phát trong hàng chờ
  const recentIds = useRef([]);                  // các bài vừa phát, để gợi ý không lặp lại

  // Bắt đầu phát 1 bài (dùng chung cho mọi cách phát)
  async function startSong(nextSong) {
    const audio = audioRef.current;
    audio.src = mediaUrl(nextSong.audioUrl);
    setSong(nextSong);
    try {
      await audio.play();
    } catch {
      return; // trình duyệt chặn tự phát: người dùng bấm nút phát là được
    }
    recentIds.current = [nextSong.id, ...recentIds.current.filter((id) => id !== nextSong.id)].slice(0, 30);
    songApi.play(nextSong.id).catch(() => {}); // ghi lượt nghe: lỗi cũng không được làm dừng nhạc
  }

  // Phát 1 bài lẻ (trang chủ, tìm kiếm...): bỏ hàng chờ cũ
  function playSong(nextSong) {
    setQueue([]);
    setIndex(-1);
    return startSong(nextSong);
  }

  // Phát cả danh sách (playlist) bắt đầu từ bài thứ startIndex
  function playQueue(songs, startIndex = 0) {
    if (songs.length === 0) return;
    setQueue(songs);
    setIndex(startIndex);
    return startSong(songs[startIndex]);
  }

  // Bài tiếp theo trong hàng chờ. Hết hàng chờ thì trả false
  function next() {
    if (index < 0 || index + 1 >= queue.length) return false;
    setIndex(index + 1);
    startSong(queue[index + 1]);
    return true;
  }

  // Bài trước. Đang ở bài đầu (hoặc phát bài lẻ) thì quay về đầu bài
  function previous() {
    if (index > 0) {
      setIndex(index - 1);
      startSong(queue[index - 1]);
    } else {
      audioRef.current.currentTime = 0;
    }
  }

  function togglePlay() {
    const audio = audioRef.current;
    if (audio.paused) audio.play(); else audio.pause();
  }

  function seek(seconds) {
    audioRef.current.currentTime = seconds;  // tua: không ghi lượt nghe
  }

  useEffect(() => {
    const audio = audioRef.current;
    const onTime = () => setTime(audio.currentTime);
    const onPlay = () => setPlaying(true);
    const onPause = () => setPlaying(false);
    const onEnded = async () => {
      if (next()) return;                    // còn bài trong hàng chờ: phát tiếp
      // Hết hàng chờ, hoặc đang phát bài lẻ: xin 1 bài gợi ý, không lấy lại các bài vừa phát
      setQueue([]);
      setIndex(-1);
      try {
        const suggested = await songApi.nextSongs(song.id, 1, recentIds.current);
        if (suggested.length > 0) startSong(suggested[0]);
      } catch {
        setPlaying(false);
      }
    };
    audio.addEventListener("timeupdate", onTime);
    audio.addEventListener("play", onPlay);
    audio.addEventListener("pause", onPause);
    audio.addEventListener("ended", onEnded);
    return () => {
      audio.removeEventListener("timeupdate", onTime);
      audio.removeEventListener("play", onPlay);
      audio.removeEventListener("pause", onPause);
      audio.removeEventListener("ended", onEnded);
    };
  }, [song, queue, index]);

  return (
    <PlayerContext.Provider value={{ song, playing, time, queue, index, playSong, playQueue, next, previous, togglePlay, seek }}>
      {children}
    </PlayerContext.Provider>
  );
}

export function usePlayer() {
  return useContext(PlayerContext);
}
```

| Chỗ | Giải thích |
|---|---|
| `startSong` | Chính là hàm `playSong` cũ, đổi tên vì giờ có 2 cách phát dùng chung nó |
| `playSong` | Vẫn giữ tên cũ, các trang của module Song không phải sửa. Phát bài lẻ thì xóa hàng chờ |
| `playQueue(songs, startIndex)` | Trang playlist gọi: `songs = playlist.songs.map((item) => item.song)` |
| `onEnded` | Còn bài trong hàng chờ thì phát bài sau. Hết thì chuyển sang chế độ gợi ý như cũ (giống Spotify tự phát tiếp) |
| `[song, queue, index]` | Hàm `onEnded` phải được gắn lại mỗi khi bài, hàng chờ, vị trí đổi, để luôn đọc đúng giá trị mới nhất |
| `songApi.play(...)` | Mỗi bài trong playlist bắt đầu phát đều ghi 1 lượt nghe (`docs/song.md` E4), giống phát ở chỗ khác |

- Nút ⏮ ⏭ trên thanh phát: gọi `previous()`, `next()`. Nút ⏭ khi hết hàng chờ thì không làm gì (`next()` trả `false`).
- Hàng chờ là bản chụp lúc bấm Phát. Sửa playlist (thêm, bỏ bài) trong lúc đang nghe không làm hàng chờ đổi theo. Muốn hàng chờ mới thì bấm Phát lại.

---

### W7. Lỗi hay gặp khi làm web

| Triệu chứng | Nguyên nhân | Cách sửa |
|---|---|---|
| Tạo playlist báo 415, hoặc server không đọc được form | Gửi JSON, hoặc tự đặt `Content-Type` cho `FormData` | Dùng `createForm` (W3), không đặt `Content-Type` |
| Tạo playlist báo `Invalid value for songIds` | Gửi cả mảng 1 lần: `form.append("songIds", JSON.stringify([15, 22]))` hoặc `form.append("songIds", [15, 22])` | `append` từng id (W3) |
| Tạo playlist báo `At least 1 song is required` dù đã chọn bài | Gõ sai key: `songIDs`, `song_ids`, `songs` | Key đúng là `songIds` |
| Playlist luôn là riêng tư dù đã bật công khai | Gõ sai key: `public`, `is_public` | Key đúng là `isPublic` |
| Đổi ảnh bìa báo `File is required` | Key form-data không phải `cover` | `form.append("cover", file)` |
| Sửa tên xong thì mất mô tả | Chỉ gửi `{ name }`, hoặc không gửi `description` | E5 thay cả 3 thông tin: luôn gửi đủ (W6.4) |
| Sửa báo `isPublic is required` | Không gửi `isPublic` | Luôn gửi `isPublic` |
| Sửa báo `Invalid request data` | `isPublic` là chữ lạ (ví dụ `"có"`), hoặc JSON hỏng | Gửi `true` / `false` của JSON, không có dấu nháy |
| `playlist.public`, `playlist.owner` là `undefined` | Sai tên trường | Đúng tên: `isPublic`, `isOwner`, `hasCustomCover` |
| Ảnh bìa vỡ | `coverUrl` là `null`, hoặc quên ghép `BASE_URL` | `playlistCover(...)` (W4) |
| Người khác bấm Sửa thì nhận 403 | Hiện nút sửa cho mọi người | Ẩn theo `isOwner` |
| Bấm Tạo 2 lần ra 2 playlist giống nhau | Không khóa nút lúc đang gửi | `disabled={saving}` (W6.2) |
| Thanh bên không đổi sau khi sửa, thêm bài | Không cập nhật danh sách dùng chung | `saveDetail(response)` (W5.4) |
| Sửa xong lại gọi thêm E4 | Thừa 1 request | Dùng luôn response của API sửa |
| Bài trong playlist bị đảo thứ tự | Tự sắp xếp lại `songs` | Hiện đúng thứ tự server trả |
| "Ngày thêm" lệch 1 ngày gần nửa đêm | Dùng `new Date(addedAt)` rồi đổi múi giờ | `formatDate` cắt chuỗi (W4) |
| Hết 1 bài thì nhạc phát bài gợi ý chứ không phát bài sau của playlist | Trình phát cũ chưa có hàng chờ | Thay `PlayerContext.jsx` bằng bản W6.8 |
| Lượt nghe không tăng khi phát từ playlist | Tự gán `audio.src` ở trang playlist, không đi qua trình phát chung | Luôn gọi `playQueue` |

---

### W8. Checklist trước khi bàn giao web

- [ ] Thanh bên hiện đúng playlist của tôi, mới tạo trước, có ổ khóa cho playlist riêng tư; tạo / sửa / xóa / thêm bài xong thì thanh bên đổi ngay.
- [ ] Tạo playlist: bắt buộc tên và ít nhất 1 bài; bộ đếm 100 / 300 ký tự; tối đa 200 bài; thứ tự bài đúng thứ tự đã chọn.
- [ ] Tạo playlist có ảnh: kiểm tra loại và 2MB trước khi gửi; có ảnh xem trước.
- [ ] Gặp `Song does not exist: <id>`: bài đó tự bị bỏ khỏi danh sách đã chọn.
- [ ] Nút Tạo bị khóa trong lúc gửi; đủ 50 playlist thì khóa nút "Tạo playlist".
- [ ] Trang chi tiết hiện đủ: ảnh (có ảnh mặc định), tên, mô tả, người tạo (bấm được), số bài, tổng thời lượng, danh sách bài có ngày thêm.
- [ ] Người khác mở playlist công khai: xem và nghe được, không thấy nút sửa.
- [ ] Playlist riêng tư của người khác, playlist không tồn tại: hiện trang thông báo, không trắng trang.
- [ ] Sửa thông tin luôn gửi đủ 3 trường; chỉ đổi tên thì mô tả cũ vẫn còn.
- [ ] Đổi ảnh bìa, gỡ ảnh bìa (nút gỡ chỉ hiện khi `hasCustomCover`).
- [ ] "Thêm vào playlist" có ở mọi chỗ có bài hát; thêm trùng hiện thông báo nhẹ; có "+ Tạo playlist mới" chọn sẵn bài.
- [ ] Xóa playlist có hỏi xác nhận; xóa xong rời trang và biến mất khỏi thanh bên.
- [ ] Phát playlist đúng thứ tự, phát từ bài bấm vào, hết playlist thì chuyển sang gợi ý; mỗi bài ghi 1 lượt nghe.
- [ ] Trang cá nhân hiện playlist công khai; không có thì hiện "Chưa có playlist công khai nào".
- [ ] Mọi message lỗi hiện bằng tiếng Việt (bảng W5.3), không hiện chữ `null` hay `undefined`.
- [ ] Chạy thật trên Vercel: ảnh bìa hiện được, tải ảnh bìa lên được.

---

## PHẦN M — HƯỚNG DẪN CHO BẠN LÀM MOBILE APP (REACT NATIVE)

Phần này viết cho bạn làm app điện thoại bằng React Native, theo kiểu **Expo**. Phần này nối tiếp Phần M của `docs/user.md` và `docs/song.md`: địa chỉ server, cho phép gọi `http`, lưu token, `client.js` (cùng 2 hàm `withQuery`, `uploadForm`), `AuthContext`, xử lý lỗi, trình phát nhạc đã có ở đó.

Luồng màn hình và cách xử lý từng lỗi giống hệt web: đọc W6 và bảng dịch W5.3. Phần M chỉ nói những chỗ mobile khác web.

### M1. Mobile khác web ở đâu (với module Playlist)?

| Việc | Web (Phần W) | Mobile |
|---|---|---|
| Gọi API | axios (`client.js` của web) | `request`, `uploadForm` (M3) |
| Chọn ảnh bìa | `<input type="file">`, gửi đối tượng `File` | `expo-image-picker`, đổi sang JPG bằng `expo-image-manipulator`, gửi `{ uri, name, type }` (M4) |
| Ảnh HEIC của iPhone | Hiếm gặp | Hay gặp: phải đổi sang JPG trước khi gửi (M4) |
| Tạo playlist | Hộp nổi (modal) | 1 màn hình riêng (M5) |
| Danh sách bài trong playlist | Bảng `<table>` | `FlatList`, phần đầu trang nằm trong `ListHeaderComponent` (M6) |
| Hỏi xác nhận khi xóa | `window.confirm` | `Alert.alert` (M6) |
| Menu "Thêm vào playlist" | Menu thả xuống | `Modal` trượt từ dưới lên (M7) |
| Hàng chờ phát | `PlayerContext.jsx` dùng thẻ `Audio` (W6.8) | `PlayerContext.js` dùng `expo-audio` (M8) |
| Danh sách "Playlist của tôi" dùng chung | `MyPlaylistsContext.jsx` (W5.4) | Chép nguyên file đó sang, chỉ sửa đường dẫn `import` |

---

### M2. Chuẩn bị

| Dùng lại | Ở đâu |
|---|---|
| `src/api/client.js` có `request`, `withQuery`, `uploadForm` | `docs/user.md` M5.1, `docs/song.md` M2.3 |
| `src/api/songApi.js` (hàm `search` để chọn bài) | `docs/song.md` M3 |
| `src/api/errors.js`, `messages.js` | `docs/user.md` M6, mở rộng ở `docs/song.md` M3 |
| `src/utils/media.js` | `docs/song.md` W4 (dùng được nguyên trên mobile) |
| `expo-image-picker`, `expo-image-manipulator` | Đã cài ở `docs/user.md` M8 |
| `src/player/PlayerContext.js` | `docs/song.md` M4 (sẽ viết lại ở M8 dưới đây) |

Thêm vào app:

1. **Bảng dịch.** Chép file `src/api/viPlaylist.js` của web (W5.1) sang. Trong `src/api/errors.js` của app: gộp `VI_PLAYLIST` vào object `VI`, và thử thêm `VI_PLAYLIST_PATTERNS` cùng chỗ thử `VI_PATTERNS` (giống 3 chỗ sửa ở W5.1).
2. **Hàm tiện ích.** Chép `src/utils/playlist.js` của web (W4) sang, sửa 2 chỗ:
    - `DEFAULT_COVER`: đổi thành `require("../../assets/default-playlist.png")` (ảnh nằm trong thư mục `assets` của app).
    - `checkCover`: không dùng trên mobile, vì ảnh luôn được đổi sang JPG nhỏ trước khi gửi (M4).
3. **Danh sách dùng chung.** Chép `src/playlist/MyPlaylistsContext.jsx` (W5.4) sang, đổi đuôi thành `.js`. Bọc trong `App.js`:

```jsx
<AuthProvider>
  <MyPlaylistsProvider>
    <PlayerProvider>
      <NavigationContainer>
        <RootNavigator />
      </NavigationContainer>
    </PlayerProvider>
  </MyPlaylistsProvider>
</AuthProvider>
```

4. **Màn hình.** Khai báo thêm trong phần "đã đăng nhập" của `RootNavigator` (`docs/user.md` M7):

```jsx
<Stack.Screen name="MyPlaylists" component={MyPlaylistsScreen} options={{ title: "Thư viện" }} />
<Stack.Screen name="CreatePlaylist" component={CreatePlaylistScreen} options={{ title: "Tạo playlist" }} />
<Stack.Screen name="Playlist" component={PlaylistScreen} options={{ title: "Playlist" }} />
<Stack.Screen name="EditPlaylist" component={EditPlaylistScreen} options={{ title: "Sửa playlist" }} />
<Stack.Screen name="UserPlaylists" component={UserPlaylistsScreen} options={{ title: "Playlist công khai" }} />
```

---

### M3. File gọi API: `src/api/playlistApi.js`

Tên hàm giống hệt web (W3), để 2 bạn dễ trao đổi. Khác: dùng `request`, `uploadForm`, và ảnh bìa là `{ uri, name, type }` thay cho `File`.

```js
import { request, uploadForm } from "./client";

// Tạo FormData cho E1. songIds lặp lại key, mỗi lần 1 id, đúng thứ tự
function createForm({ name, description, isPublic, songIds, cover }) {
  const form = new FormData();
  form.append("name", name);
  if (description) form.append("description", description);
  form.append("isPublic", isPublic ? "true" : "false");
  songIds.forEach((id) => form.append("songIds", String(id)));
  if (cover) form.append("cover", cover); // cover = { uri, name, type } (M4)
  return form;
}

export const playlistApi = {
  create: (input) => uploadForm("POST", "/api/playlists", createForm(input)),                       // E1
  mine: () => request("GET", "/api/playlists/me"),                                                 // E2
  publicOf: (userId) => request("GET", `/api/playlists/users/${userId}`),                          // E3
  detail: (playlistId) => request("GET", `/api/playlists/${playlistId}`),                          // E4
  update: (playlistId, { name, description, isPublic }) =>                                         // E5
    request("PUT", `/api/playlists/${playlistId}`, { body: { name, description: description || null, isPublic } }),
  updateCover: (playlistId, cover) => {                                                            // E6
    const form = new FormData();
    form.append("cover", cover);
    return uploadForm("PUT", `/api/playlists/${playlistId}/cover`, form);
  },
  removeCover: (playlistId) => request("DELETE", `/api/playlists/${playlistId}/cover`),            // E7
  addSong: (playlistId, songId) => request("POST", `/api/playlists/${playlistId}/songs/${songId}`),          // E8
  removeSong: (playlistId, songId) => request("DELETE", `/api/playlists/${playlistId}/songs/${songId}`),     // E9
  remove: (playlistId) => request("DELETE", `/api/playlists/${playlistId}`),                       // E10
};
```

| Chỗ | Giải thích |
|---|---|
| `uploadForm` cho E1, E6 | Gửi `FormData` có báo lỗi giống `request` (`docs/song.md` M2.3). Ảnh nhỏ nên không cần thanh tiến trình, nhưng `uploadForm` không có giới hạn 20 giây, an toàn khi mạng yếu |
| `request(..., { body })` cho E5 | `request` tự đổi `body` thành JSON và đặt `Content-Type: application/json` (`docs/user.md` M5.1) |
| Không tự đặt `Content-Type` cho `FormData` | Thư viện tự điền kèm `boundary` |

---

### M4. Chọn ảnh bìa: `src/playlist/pickCover.js`

Cùng 2 cái bẫy như ảnh đại diện (`docs/user.md` M8): iPhone chụp ảnh HEIC (backend không nhận), ảnh điện thoại thường nặng hơn 2MB. Cách chắc ăn: cắt vuông, thu nhỏ, đổi sang JPG ngay trên điện thoại.

```js
import * as ImagePicker from "expo-image-picker";
import { ImageManipulator, SaveFormat } from "expo-image-manipulator";

// Mở thư viện ảnh → trả { uri, name, type } sẵn sàng gửi lên, hoặc null nếu người dùng bấm hủy
export async function pickCover() {
  const picked = await ImagePicker.launchImageLibraryAsync({
    mediaTypes: ["images"],
    allowsEditing: true,
    aspect: [1, 1],      // ảnh bìa playlist hình vuông
    quality: 1,
  });
  if (picked.canceled) return null;

  // Thu nhỏ còn rộng 640 điểm ảnh, lưu JPG chất lượng 80%: thường chỉ vài trăm KB
  const context = ImageManipulator.manipulate(picked.assets[0].uri);
  context.resize({ width: 640 });
  const rendered = await context.renderAsync();
  const jpg = await rendered.saveAsync({ format: SaveFormat.JPEG, compress: 0.8 });

  return { uri: jpg.uri, name: "cover.jpg", type: "image/jpeg" };
}
```

| Chỗ | Giải thích |
|---|---|
| `aspect: [1, 1]` | Ảnh bìa hiển thị hình vuông, cắt ngay lúc chọn cho đẹp |
| `width: 640` | Đủ nét cho ảnh bìa lớn ở trang chi tiết, vẫn nhỏ hơn 2MB rất nhiều |
| `type: "image/jpeg"` | Phải đúng chữ này (không phải `"image/jpg"`). Server xét loại file khai báo (E6) |
| `name: "cover.jpg"` | Server không dùng tên này (tự đặt tên ngẫu nhiên), nhưng React Native cần có tên để gửi file |

Expo SDK cũ (trước SDK 52) viết khác 2 chỗ: xem ghi chú cuối `docs/user.md` M8.

---

### M5. Màn tạo playlist: `src/screens/CreatePlaylistScreen.js`

Logic giống hệt W6.2 (kiểm tra, gửi, xử lý `Song does not exist: <id>`). Dưới đây chỉ là phần khác: ô nhập, công tắc, ảnh, danh sách kết quả tìm bài.

```jsx
import { useEffect, useState } from "react";
import { Button, FlatList, Image, Pressable, Switch, Text, TextInput, View } from "react-native";
import { playlistApi } from "../api/playlistApi";
import { songApi } from "../api/songApi";
import { getErrorMessage, getRawMessage } from "../api/errors";
import { useMyPlaylists } from "../playlist/MyPlaylistsContext";
import { pickCover } from "../playlist/pickCover";
import { mediaUrl } from "../utils/media";
import { LIMITS, songIdFromMessage } from "../utils/playlist";

export default function CreatePlaylistScreen({ navigation, route }) {
  const initialSong = route.params?.initialSong ?? null;   // mở từ "Thêm vào playlist" (M7)
  const { saveDetail } = useMyPlaylists();

  const [name, setName] = useState("");
  const [description, setDescription] = useState("");
  const [isPublic, setIsPublic] = useState(false);
  const [cover, setCover] = useState(null);                 // { uri, name, type } hoặc null
  const [selected, setSelected] = useState(initialSong ? [initialSong] : []);
  const [keyword, setKeyword] = useState("");
  const [results, setResults] = useState([]);
  const [error, setError] = useState("");
  const [saving, setSaving] = useState(false);

  useEffect(() => {
    const timer = setTimeout(async () => {
      if (keyword.trim() === "") return setResults([]);
      try {
        setResults((await songApi.search(keyword.trim(), 0, 20)).content);
      } catch (e) {
        setError(getErrorMessage(e));
      }
    }, 300);
    return () => clearTimeout(timer);
  }, [keyword]);

  function toggleSong(song) {
    if (selected.some((s) => s.id === song.id)) {
      setSelected(selected.filter((s) => s.id !== song.id));
    } else if (selected.length < LIMITS.maxSongs) {
      setSelected([...selected, song]);
    }
  }

  async function submit() {
    if (name.trim() === "") return setError("Vui lòng nhập tên playlist");
    if (selected.length === 0) return setError("Vui lòng chọn ít nhất 1 bài hát");
    setSaving(true);
    setError("");
    try {
      const detail = await playlistApi.create({ name, description, isPublic, cover, songIds: selected.map((s) => s.id) });
      saveDetail(detail);
      navigation.replace("Playlist", { playlistId: detail.id, detail }); // replace: bấm Quay lại không về màn tạo
    } catch (e) {
      const badId = songIdFromMessage(getRawMessage(e));
      if (badId !== null) setSelected((list) => list.filter((s) => s.id !== badId));
      setError(getErrorMessage(e));
    } finally {
      setSaving(false);
    }
  }

  const header = (
    <View>
      <TextInput placeholder="Tên playlist *" value={name} onChangeText={setName} maxLength={LIMITS.nameMax} />
      <Text>{name.length}/{LIMITS.nameMax}</Text>
      <TextInput placeholder="Mô tả" value={description} onChangeText={setDescription}
                 maxLength={LIMITS.descriptionMax} multiline />
      <View style={{ flexDirection: "row", alignItems: "center" }}>
        <Text>Công khai</Text>
        <Switch value={isPublic} onValueChange={setIsPublic} />
      </View>
      <Pressable onPress={async () => setCover((await pickCover()) ?? cover)}>
        {cover ? <Image source={{ uri: cover.uri }} style={{ width: 120, height: 120 }} /> : <Text>+ Chọn ảnh bìa</Text>}
      </Pressable>
      <Text>Đã chọn {selected.length}/{LIMITS.maxSongs} bài: {selected.map((s) => s.title).join(", ")}</Text>
      <TextInput placeholder="Tìm bài hát để thêm" value={keyword} onChangeText={setKeyword} />
      {error !== "" && <Text style={{ color: "red" }}>{error}</Text>}
    </View>
  );

  return (
    <FlatList
      data={results}
      keyExtractor={(s) => String(s.id)}
      ListHeaderComponent={header}
      keyboardShouldPersistTaps="handled"
      renderItem={({ item }) => {
        const picked = selected.some((s) => s.id === item.id);
        return (
          <Pressable onPress={() => toggleSong(item)} style={{ flexDirection: "row", alignItems: "center" }}>
            <Image source={mediaUrl(item.coverUrl) ? { uri: mediaUrl(item.coverUrl) } : require("../../assets/default-song.png")}
                   style={{ width: 40, height: 40 }} />
            <Text>{item.title} – {item.artistName} {picked ? "✓" : "+"}</Text>
          </Pressable>
        );
      }}
      ListFooterComponent={<Button title={saving ? "Đang tạo..." : "Tạo"} onPress={submit} disabled={saving || selected.length === 0} />}
    />
  );
}
```

| Chỗ | Giải thích |
|---|---|
| `ListHeaderComponent={header}` | Cả màn hình là 1 `FlatList`. Không đặt `FlatList` bên trong `ScrollView` (React Native báo lỗi, cuộn giật) |
| `keyboardShouldPersistTaps="handled"` | Đang mở bàn phím vẫn bấm chọn bài được ngay, không phải bấm 2 lần |
| `navigation.replace(...)` | Tạo xong thì thay màn tạo bằng màn chi tiết. Truyền luôn `detail` (response của E1) để hiện ngay |
| `pickCover()` trả `null` khi hủy | Giữ ảnh đã chọn trước đó |

---

### M6. Màn chi tiết playlist: `src/screens/PlaylistScreen.js`

Logic giống W6.3. Phần khác: `FlatList` có phần đầu trang, kéo xuống để tải lại, tải lại khi quay về từ màn sửa, hỏi xác nhận bằng `Alert`.

```jsx
import { useCallback, useState } from "react";
import { Alert, Button, FlatList, Image, Pressable, RefreshControl, Text, View } from "react-native";
import { useFocusEffect } from "@react-navigation/native";
import { playlistApi } from "../api/playlistApi";
import { getErrorMessage, getRawMessage } from "../api/errors";
import { useMyPlaylists } from "../playlist/MyPlaylistsContext";
import { usePlayer } from "../player/PlayerContext";
import { formatDuration } from "../utils/media";
import { playlistCover, shuffle, totalDuration } from "../utils/playlist";

export default function PlaylistScreen({ navigation, route }) {
  const { playlistId } = route.params;
  const { saveDetail, removeLocal, reload } = useMyPlaylists();
  const { playQueue } = usePlayer();
  const [playlist, setPlaylist] = useState(route.params.detail ?? null);
  const [pageError, setPageError] = useState(null);
  const [refreshing, setRefreshing] = useState(false);

  async function load() {
    setRefreshing(true);
    try {
      setPlaylist(await playlistApi.detail(playlistId));            // E4
      setPageError(null);
    } catch (e) {
      const raw = getRawMessage(e);
      if (raw === "Playlist does not exist") reload().catch(() => {});
      setPageError(raw === "This playlist is private" ? "Playlist này đang ở chế độ riêng tư."
        : raw === "Playlist does not exist" ? "Không tìm thấy playlist." : getErrorMessage(e));
    } finally {
      setRefreshing(false);
    }
  }

  // Mỗi lần màn hình hiện ra (kể cả khi quay về từ màn sửa) thì tải lại
  useFocusEffect(useCallback(() => { load(); }, [playlistId]));

  function apply(detail) {
    setPlaylist(detail);
    saveDetail(detail);
  }

  function confirmRemoveSong(song) {                                  // E9
    Alert.alert("Xóa khỏi playlist", `Bỏ "${song.title}" khỏi playlist?`, [
      { text: "Hủy", style: "cancel" },
      { text: "Bỏ", style: "destructive", onPress: () =>
          playlistApi.removeSong(playlist.id, song.id).then(apply).catch((e) => Alert.alert("Lỗi", getErrorMessage(e))) },
    ]);
  }

  function confirmDelete() {                                          // E10
    Alert.alert("Xóa playlist", `Xóa "${playlist.name}"? Không thể hoàn tác.`, [
      { text: "Hủy", style: "cancel" },
      { text: "Xóa", style: "destructive", onPress: async () => {
          try {
            await playlistApi.remove(playlist.id);
            removeLocal(playlist.id);
            navigation.goBack();
          } catch (e) {
            Alert.alert("Lỗi", getErrorMessage(e));
          }
        } },
    ]);
  }

  if (pageError) return <View><Text>{pageError}</Text><Button title="Quay lại" onPress={() => navigation.goBack()} /></View>;
  if (!playlist) return <Text>Đang tải...</Text>;

  const songs = playlist.songs.map((item) => item.song);

  const header = (
    <View>
      <Image source={typeof playlistCover(playlist.coverUrl) === "string"
        ? { uri: playlistCover(playlist.coverUrl) } : playlistCover(playlist.coverUrl)}
        style={{ width: 200, height: 200 }} />
      <Text>{playlist.isPublic ? "Playlist công khai" : "Playlist riêng tư 🔒"}</Text>
      <Text style={{ fontSize: 24 }}>{playlist.name}</Text>
      {playlist.description && <Text>{playlist.description}</Text>}
      <Pressable onPress={() => navigation.navigate("UserPlaylists", { userId: playlist.ownerId, ownerName: playlist.ownerName })}>
        <Text>{playlist.ownerName} • {playlist.songCount} bài hát • {totalDuration(playlist.songs)}</Text>
      </Pressable>
      <Button title="▶ Phát" onPress={() => playQueue(songs, 0)} disabled={songs.length === 0} />
      <Button title="Phát ngẫu nhiên" onPress={() => playQueue(shuffle(songs), 0)} disabled={songs.length === 0} />
      {playlist.isOwner && <Button title="Sửa" onPress={() => navigation.navigate("EditPlaylist", { playlist })} />}
      {playlist.isOwner && <Button title="Xóa playlist" color="red" onPress={confirmDelete} />}
    </View>
  );

  return (
    <FlatList
      data={playlist.songs}
      keyExtractor={(item) => String(item.song.id)}
      ListHeaderComponent={header}
      ListEmptyComponent={<Text>Playlist này chưa có bài hát nào.</Text>}
      refreshControl={<RefreshControl refreshing={refreshing} onRefresh={load} />}
      renderItem={({ item, index }) => (
        <Pressable onPress={() => playQueue(songs, index)}
                   onLongPress={() => playlist.isOwner && confirmRemoveSong(item.song)}>
          <Text>{index + 1}. {item.song.title} – {item.song.artistName} ({formatDuration(item.song.durationSeconds)})</Text>
        </Pressable>
      )}
    />
  );
}
```

| Chỗ | Giải thích |
|---|---|
| `useFocusEffect` | Chạy mỗi lần màn hình hiện lên. Sửa ở màn `EditPlaylist` xong bấm Quay lại thì màn này tự tải lại |
| `typeof playlistCover(...) === "string"` | Ảnh từ server là chuỗi địa chỉ (`{ uri }`), ảnh mặc định từ `require` là 1 số. `<Image>` nhận 2 kiểu khác nhau |
| `onLongPress` | Nhấn giữ 1 bài để bỏ khỏi playlist (chỉ chủ). Có thể thay bằng nút "⋯" trên mỗi dòng |
| `Alert.alert` | Hộp hỏi xác nhận của điện thoại. Xóa playlist bắt buộc hỏi (E10) |

Màn `EditPlaylistScreen`: chép logic của W6.4, thay `<input>` bằng `TextInput`, `Switch`, nút chọn ảnh gọi `pickCover()` (M4) rồi `playlistApi.updateCover(playlist.id, cover)`. Lưu xong gọi `saveDetail(detail)` rồi `navigation.goBack()`. Nhớ gửi đủ 3 trường ở E5.

Màn `UserPlaylistsScreen`: gọi `playlistApi.publicOf(route.params.userId)` (E3), hiện bằng `FlatList` lưới (`numColumns={2}`), tiêu đề lấy từ `route.params.ownerName`. Trả `[]` thì hiện "Chưa có playlist công khai nào".

Màn `MyPlaylistsScreen`: lấy `playlists` từ `useMyPlaylists()` hiện bằng `FlatList`, kéo xuống để làm mới thì gọi `reload()`. Nút "+ Tạo playlist" mở `CreatePlaylist`; đủ 50 playlist thì khóa nút.

---

### M7. "Thêm vào playlist": `src/playlist/AddToPlaylistSheet.js`

```jsx
import { useState } from "react";
import { FlatList, Modal, Pressable, Text, View } from "react-native";
import { useNavigation } from "@react-navigation/native";
import { playlistApi } from "../api/playlistApi";
import { getErrorMessage, getRawMessage } from "../api/errors";
import { useMyPlaylists } from "./MyPlaylistsContext";

// visible: đang mở hay không. song: bài hát cần thêm. onDone(text): hiện thông báo ngắn
export default function AddToPlaylistSheet({ visible, song, onClose, onDone }) {
  const navigation = useNavigation();
  const { playlists, saveDetail } = useMyPlaylists();
  const [busyId, setBusyId] = useState(null);

  async function add(playlist) {
    setBusyId(playlist.id);
    try {
      saveDetail(await playlistApi.addSong(playlist.id, song.id));   // E8
      onDone(`Đã thêm vào ${playlist.name}`);
    } catch (e) {
      const raw = getRawMessage(e);
      onDone(raw === "Song is already in this playlist" || raw === "Data already exists"
        ? `Bài hát đã có trong ${playlist.name}` : getErrorMessage(e));
    } finally {
      setBusyId(null);
      onClose();
    }
  }

  return (
    <Modal visible={visible} transparent animationType="slide" onRequestClose={onClose}>
      <Pressable style={{ flex: 1 }} onPress={onClose} />
      <View style={{ maxHeight: "60%", backgroundColor: "white", padding: 16 }}>
        <Pressable onPress={() => { onClose(); navigation.navigate("CreatePlaylist", { initialSong: song }); }}>
          <Text>+ Tạo playlist mới</Text>
        </Pressable>
        <FlatList
          data={playlists}
          keyExtractor={(p) => String(p.id)}
          ListEmptyComponent={<Text>Bạn chưa có playlist nào</Text>}
          renderItem={({ item }) => (
            <Pressable onPress={() => add(item)} disabled={busyId !== null}>
              <Text>{item.name} {busyId === item.id ? "..." : ""}</Text>
            </Pressable>
          )}
        />
      </View>
    </Modal>
  );
}
```

- `onRequestClose`: bắt buộc trên Android, chạy khi người dùng bấm nút Quay lại của điện thoại.
- Phần trống phía trên (`Pressable` có `flex: 1`) bấm vào thì đóng, giống bảng trượt của các app khác.
- Thông báo ngắn trên Android: `ToastAndroid.show(text, ToastAndroid.SHORT)`. iPhone không có toast có sẵn: dùng `Alert.alert` hoặc 1 thư viện toast.

---

### M8. Hàng chờ trên trình phát: viết lại `src/player/PlayerContext.js`

Giống W6.8 nhưng cho `expo-audio`. Thay toàn bộ file ở `docs/song.md` M4 bằng bản dưới:

```jsx
import { createContext, useContext, useEffect, useRef, useState } from "react";
import { setAudioModeAsync, useAudioPlayer, useAudioPlayerStatus } from "expo-audio";
import { songApi } from "../api/songApi";
import { mediaUrl } from "../utils/media";

const PlayerContext = createContext(null);

export function PlayerProvider({ children }) {
  const player = useAudioPlayer(null);             // 1 trình phát cho cả app, chưa có bài
  const status = useAudioPlayerStatus(player);     // currentTime, duration (giây), playing, didJustFinish
  const [song, setSong] = useState(null);
  const [queue, setQueue] = useState([]);          // hàng chờ. Rỗng = đang phát bài lẻ
  const [index, setIndex] = useState(-1);          // vị trí bài đang phát trong hàng chờ
  const recentIds = useRef([]);

  // Cho phép phát khi điện thoại để chế độ im lặng, và khi app chạy nền
  useEffect(() => {
    setAudioModeAsync({ playsInSilentMode: true, shouldPlayInBackground: true, interruptionMode: "doNotMix" });
  }, []);

  function startSong(nextSong) {
    player.replace({ uri: mediaUrl(nextSong.audioUrl) });
    player.play();
    setSong(nextSong);
    // Điều khiển ở màn hình khóa (bắt buộc trên Android để nghe nền lâu)
    player.setActiveForLockScreen(true, {
      title: nextSong.title,
      artist: nextSong.artistName,
      artworkUrl: mediaUrl(nextSong.coverUrl) ?? undefined,
    });
    recentIds.current = [nextSong.id, ...recentIds.current.filter((id) => id !== nextSong.id)].slice(0, 30);
    songApi.play(nextSong.id).catch(() => {}); // ghi lượt nghe: lỗi cũng không được làm dừng nhạc
  }

  function playSong(nextSong) {                  // bài lẻ: bỏ hàng chờ cũ
    setQueue([]);
    setIndex(-1);
    startSong(nextSong);
  }

  function playQueue(songs, startIndex = 0) {    // cả playlist
    if (songs.length === 0) return;
    setQueue(songs);
    setIndex(startIndex);
    startSong(songs[startIndex]);
  }

  function next() {
    if (index < 0 || index + 1 >= queue.length) return false;
    setIndex(index + 1);
    startSong(queue[index + 1]);
    return true;
  }

  function previous() {
    if (index > 0) {
      setIndex(index - 1);
      startSong(queue[index - 1]);
    } else {
      player.seekTo(0);
    }
  }

  // Hết bài: còn hàng chờ thì phát tiếp, hết thì xin bài gợi ý
  useEffect(() => {
    if (!status.didJustFinish || !song) return;
    if (next()) return;
    setQueue([]);
    setIndex(-1);
    songApi.nextSongs(song.id, 1, recentIds.current)
      .then((suggested) => { if (suggested.length > 0) startSong(suggested[0]); })
      .catch(() => {});
  }, [status.didJustFinish]);

  const value = {
    song, queue, index,
    playing: status.playing,
    time: status.currentTime,                    // giây
    togglePlay: () => (status.playing ? player.pause() : player.play()),
    seek: (seconds) => player.seekTo(seconds),   // tua: không ghi lượt nghe
    playSong, playQueue, next, previous,
  };
  return <PlayerContext.Provider value={value}>{children}</PlayerContext.Provider>;
}

export function usePlayer() {
  return useContext(PlayerContext);
}
```

| Chỗ | Giải thích |
|---|---|
| `startSong` | Chính là `playSong` cũ của `docs/song.md` M4, đổi tên để dùng chung |
| `playSong` vẫn giữ tên cũ | Các màn hình của module Song không phải sửa |
| Effect theo `status.didJustFinish` | Chạy đúng lúc vừa hết bài. Đọc `queue`, `index` mới nhất vì component đã vẽ lại sau mỗi lần đổi |
| Màn hình khóa | Mỗi bài trong hàng chờ đều cập nhật tên, ảnh ở màn hình khóa |

Nút ⏮ ⏭ ở màn hình khóa: `expo-audio` hiện nút theo hệ điều hành. Nếu cần nút "bài tiếp" ở màn hình khóa gọi đúng `next()`, xem tài liệu `expo-audio` (phần lock screen controls) của phiên bản Expo đang dùng, vì cách khai báo thay đổi theo phiên bản.

---

### M9. Lỗi hay gặp khi làm mobile

| Triệu chứng | Nguyên nhân | Cách sửa |
|---|---|---|
| Đổi ảnh bìa báo `Only JPG, PNG or WEBP images are allowed` | Ảnh HEIC của iPhone, hoặc khai `type: "image/jpg"` | Đổi sang JPG bằng `pickCover` (M4), `type: "image/jpeg"` |
| Đổi ảnh bìa báo `Image must not exceed 2MB` | Gửi ảnh gốc của máy ảnh | Thu nhỏ trước (M4) |
| Đổi ảnh bìa báo `File is required` | Key không phải `cover` | `form.append("cover", ...)` |
| Tạo playlist báo `Invalid value for songIds` | `form.append("songIds", selected.map(...))` gửi cả mảng | `forEach` từng id (M3) |
| Ảnh bìa không hiện | Quên ghép `BASE_URL`; bản build thật chưa cho phép `http`; `<Image>` thiếu `width`, `height` | `playlistCover` (W4); `docs/user.md` M3; thêm kích thước |
| Ảnh mặc định không hiện | Truyền `{ uri: require(...) }` | Ảnh từ `require` truyền thẳng vào `source` (M6) |
| Cảnh báo "VirtualizedLists should never be nested" | `FlatList` nằm trong `ScrollView` | Dùng `ListHeaderComponent` (M5, M6) |
| Phải bấm 2 lần mới chọn được bài khi bàn phím đang mở | Thiếu `keyboardShouldPersistTaps` | `keyboardShouldPersistTaps="handled"` (M5) |
| Sửa xong quay về, màn chi tiết vẫn hiện dữ liệu cũ | Chỉ tải 1 lần trong `useEffect` | `useFocusEffect` (M6) |
| Bấm nút Quay lại của Android khi đang mở menu thêm bài thì thoát màn hình | `Modal` thiếu `onRequestClose` | M7 |
| Hết bài thì phát bài gợi ý chứ không phát bài sau của playlist | Trình phát cũ chưa có hàng chờ | Thay `PlayerContext.js` bằng bản M8 |

---

### M10. Checklist trước khi bàn giao app

- [ ] Màn Thư viện hiện playlist của tôi (có ổ khóa cho riêng tư), kéo xuống để làm mới; sửa ở đâu cũng cập nhật ở đây.
- [ ] Tạo playlist: tên, mô tả, công tắc công khai, chọn ảnh (đổi sang JPG), tìm và chọn bài; nút Tạo khóa khi chưa chọn bài và khi đang gửi.
- [ ] Ảnh chụp bằng iPhone (HEIC) đổi ảnh bìa được.
- [ ] Màn chi tiết: ảnh (có ảnh mặc định), tên, mô tả, người tạo, số bài, tổng thời lượng; người khác không thấy nút sửa.
- [ ] Playlist riêng tư của người khác, playlist không tồn tại: hiện thông báo và nút Quay lại.
- [ ] Sửa thông tin gửi đủ 3 trường; quay về màn chi tiết thấy dữ liệu mới.
- [ ] Bỏ bài, xóa playlist có hỏi xác nhận.
- [ ] Menu "Thêm vào playlist" có ở mọi chỗ có bài hát; thêm trùng hiện thông báo nhẹ; nút Quay lại của Android đóng menu.
- [ ] Phát playlist đúng thứ tự, kể cả khi tắt màn hình; hết playlist thì phát bài gợi ý.
- [ ] Mọi message lỗi hiện bằng tiếng Việt (bảng W5.3).

---

## PHẦN C — ĐỌC CODE TỪNG FILE CỦA MODULE PLAYLIST

### C0. Cách đọc phần này

- Code trích là code thật trên nhánh `main`, đã bỏ comment và dòng `import`. File thật có comment tiếng Việt rất chi tiết, nên mở song song trong IntelliJ.
- `// ...` = đoạn lặp lại, đã lược. Chú thích `// ①`... do tài liệu thêm.
- Getter / setter viết tay theo 1 khuôn như module User (`docs/user.md` A5.2), chỉ nhắc khi có điểm đặc biệt.
- Module chỉ có 12 file, đọc từ dưới lên:

| Mục | Nội dung |
|---|---|
| C1 | `Playlist` (bảng `playlists`) |
| C2 | `PlaylistSong` (bảng `playlist_songs`) |
| C3 | `PlaylistRepository` |
| C4 | `PlaylistSongRepository` |
| C5 | DTO request (`CreatePlaylistRequest`, `UpdatePlaylistRequest`) |
| C6 | DTO response (Summary, Detail, `PlaylistSongResponse`) |
| C7 | `PlaylistMapper` |
| C8 | `PlaylistService`: hàm phụ trợ |
| C9 | `PlaylistService`: tạo playlist |
| C10 | `PlaylistService`: xem danh sách, xem chi tiết |
| C11 | `PlaylistService`: sửa thông tin, ảnh bìa |
| C12 | `PlaylistService`: thêm / bỏ bài |
| C13 | `PlaylistService`: xóa playlist |
| C14 | `PlaylistController` |
| C15 | Theo dấu: tạo → thêm bài → bài bị ẩn → xem lại → xóa |
| C16 | Ví dụ luyện tập: tự thêm 1 API mới |
| C17 | Bài tập tự kiểm tra (có đáp án) |

---

### C1. `entity/Playlist.java` — bảng `playlists`

```java
@Entity
@Table(name = "playlists")
public class Playlist {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User owner;

    @Column(nullable = false, length = 100)
    private String name;

    @Column(length = 300)
    private String description;

    @Column(name = "is_public", nullable = false)
    private boolean isPublic = false;

    @Column(name = "cover_url", length = 255)
    private String coverUrl;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }

    public void markUpdated() {
        updatedAt = LocalDateTime.now();
    }

    // ... getter, setter; riêng isPublic: getter tên isPublic(), setter tên setPublic(...)
}
```

| Code | Giải thích |
|---|---|
| `owner` — `@ManyToOne` LAZY, cột `user_id` | Chủ playlist. Field Java tên `owner` (dễ hiểu nghĩa), cột database tên `user_id` (quy ước chung) |
| `name` 100, `description` 300 | Khớp `@Size` của DTO. `description` được trống |
| `boolean isPublic = false` | Kiểu nguyên thủy (cột NOT NULL, A7.1). Mặc định riêng tư |
| Tên field `isPublic` (không phải `public`) | `public` là từ khóa của Java, không đặt làm tên biến được. Cột trong MySQL ghi rõ `is_public`, lưu 0 / 1 |
| `coverUrl` | Ảnh bìa riêng người dùng tải lên. `null` = không có ảnh riêng → dùng ảnh bài đầu tiên (mục 7.5) |
| `@PrePersist` / `@PreUpdate` | Tự điền thời gian (`docs/song.md` A8) |
| `markUpdated()` | Method nghiệp vụ nhỏ: chủ động đặt lại `updatedAt`. Cần vì thêm / bỏ bài chỉ đổi bảng `playlist_songs`, bảng `playlists` không có gì thay đổi → Hibernate sẽ không chạy `UPDATE` → `@PreUpdate` không chạy → `updatedAt` đứng yên. Gọi `markUpdated()` làm object "có thay đổi" → `save` chạy `UPDATE` → playlist được tính là "vừa sửa" |
| Không có `@Version` | 2 tab cùng sửa thì lần sau ghi đè lần trước (mục 14, 16.1) |

---

### C2. `entity/PlaylistSong.java` — bảng `playlist_songs`

```java
@Entity
@Table(
        name = "playlist_songs",
        uniqueConstraints = {
                @UniqueConstraint(name = "uk_playlist_songs_playlist_song", columnNames = {"playlist_id", "song_id"})
        }
)
public class PlaylistSong {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "playlist_id", nullable = false)
    private Playlist playlist;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "song_id", nullable = false)
    private Song song;

    @Column(name = "added_at", nullable = false, updatable = false)
    private LocalDateTime addedAt;

    @PrePersist
    protected void onCreate() {
        addedAt = LocalDateTime.now();
    }

    protected PlaylistSong() {}

    public PlaylistSong(Playlist playlist, Song song) {
        this.playlist = playlist;
        this.song = song;
    }

    // ... chỉ có getter, không có setter
}
```

| Code | Giải thích |
|---|---|
| Entity riêng cho bảng nối | Vì cần thêm cột `added_at` (A1) |
| `@UniqueConstraint(... {"playlist_id", "song_id"})` | Không cho 1 bài nằm 2 lần trong cùng 1 playlist (A2) |
| 2 quan hệ `@ManyToOne` | Mỗi dòng thuộc 1 playlist, trỏ tới 1 bài |
| `addedAt`, `updatable = false` + `@PrePersist` | Tự điền lúc thêm, không bao giờ đổi. Là căn cứ sắp thứ tự bài (thêm trước đứng trước) |
| `protected PlaylistSong() {}` | Hibernate bắt buộc cần 1 constructor không tham số để tạo object khi đọc từ database lên. Class đã tự viết constructor có tham số nên Java không tự tạo constructor rỗng nữa → phải tự viết. Để `protected` (không phải `public`): Hibernate vẫn dùng được, còn code ở package khác (như `service`) không gọi được `new PlaylistSong()` rỗng, tránh tạo ra 1 dòng thiếu playlist hoặc thiếu bài |
| `public PlaylistSong(Playlist, Song)` | Cách duy nhất để code tạo dòng mới: phải có đủ playlist và bài |
| Không có setter | 1 dòng đã tạo thì không "chuyển" sang playlist khác hay bài khác được. Muốn đổi → xóa rồi tạo mới |

---

### C3. `repository/PlaylistRepository.java`

```java
public interface PlaylistRepository extends JpaRepository<Playlist, Long> {

    long countByOwnerId(Long ownerId);

    @Query("SELECT p FROM Playlist p JOIN FETCH p.owner WHERE p.id = :playlistId")
    Optional<Playlist> findWithOwnerById(@Param("playlistId") Long playlistId);

    @Query("SELECT p FROM Playlist p JOIN FETCH p.owner o "
            + "WHERE o.id = :ownerId "
            + "ORDER BY p.createdAt DESC, p.id DESC")
    List<Playlist> findMyPlaylists(@Param("ownerId") Long ownerId);

    @Query("SELECT p FROM Playlist p JOIN FETCH p.owner o "
            + "WHERE o.id = :ownerId "
            + "AND p.isPublic = true "
            + "AND o.accountStatus = com.winhmm.myspotify.enums.AccountStatus.ACTIVE "
            + "ORDER BY p.createdAt DESC, p.id DESC")
    List<Playlist> findPublicPlaylists(@Param("ownerId") Long ownerId);
}
```

| Method | Ý nghĩa | Dùng cho |
|---|---|---|
| `countByOwnerId` | `SELECT COUNT(*) FROM playlists WHERE user_id = ?`. Tên method bắt đầu bằng `count` → Spring sinh câu đếm, trả `long` | Kiểm tra giới hạn 50 playlist |
| `findWithOwnerById` | Tìm 1 playlist theo id, đọc kèm chủ (A3) | Xem chi tiết; mọi thao tác sửa (để kiểm tra chủ) |
| `findMyPlaylists` | Mọi playlist của 1 người (công khai + riêng tư), mới tạo trước | "Playlist của tôi" |
| `findPublicPlaylists` | Chỉ playlist công khai, và chủ phải đang `ACTIVE` | Trang cá nhân người khác |
| `ORDER BY p.createdAt DESC, p.id DESC` | Mới tạo lên trước; 2 playlist tạo cùng 1 thời điểm thì id lớn hơn (tạo sau) lên trước → thứ tự luôn cố định giữa các lần gọi | |
| `JOIN FETCH p.owner o` | Đọc kèm chủ và đặt bí danh `o` để dùng tiếp trong `WHERE` | |

Trong JPQL, `p.isPublic` là tên **field Java** (không phải tên cột `is_public`, `docs/song.md` A4.1).

---

### C4. `repository/PlaylistSongRepository.java`

```java
public interface PlaylistSongRepository extends JpaRepository<PlaylistSong, Long> {

    boolean existsByPlaylistIdAndSongId(Long playlistId, Long songId);

    long countByPlaylistId(Long playlistId);

    Optional<PlaylistSong> findByPlaylistIdAndSongId(Long playlistId, Long songId);
```

3 method sinh từ tên (`docs/user.md` A9.5). `PlaylistId` = đi từ field `playlist` sang `id`; `SongId` = `song.id`.

| Method | SQL tương đương (gọn) | Dùng cho |
|---|---|---|
| `existsByPlaylistIdAndSongId` | `SELECT 1 ... WHERE playlist_id = ? AND song_id = ? LIMIT 1` | Bài đã có trong playlist chưa |
| `countByPlaylistId` | `SELECT COUNT(*) ... WHERE playlist_id = ?` | Giới hạn 200 bài. Đếm mọi dòng, kể cả bài không còn phát hành (mục 16.1 dòng 3) |
| `findByPlaylistIdAndSongId` | `SELECT * ... WHERE playlist_id = ? AND song_id = ?` | Tìm dòng để bỏ bài khỏi playlist |

```java
    @Query("SELECT ps FROM PlaylistSong ps JOIN FETCH ps.song s "
            + "WHERE ps.playlist.id = :playlistId AND " + SongRepository.PUBLISHED_CONDITION
            + " ORDER BY ps.addedAt ASC, ps.id ASC")
    List<PlaylistSong> findPlayableSongs(@Param("playlistId") Long playlistId,
                                         @Param("now") LocalDateTime now);

    @Query("SELECT COUNT(ps) FROM PlaylistSong ps JOIN ps.song s "
            + "WHERE ps.playlist.id = :playlistId AND " + SongRepository.PUBLISHED_CONDITION)
    long countPlayableSongs(@Param("playlistId") Long playlistId,
                            @Param("now") LocalDateTime now);

    @Query("SELECT s.coverUrl FROM PlaylistSong ps JOIN ps.song s "
            + "WHERE ps.playlist.id = :playlistId AND " + SongRepository.PUBLISHED_CONDITION
            + " ORDER BY ps.addedAt ASC, ps.id ASC")
    List<String> findPlayableCoverUrls(@Param("playlistId") Long playlistId,
                                       @Param("now") LocalDateTime now,
                                       Pageable pageable);
```

| Method | Ý nghĩa |
|---|---|
| `findPlayableSongs` | Các dòng của playlist mà bài đang phát hành, đọc kèm bài (`JOIN FETCH ps.song s`), thêm trước đứng trước. Đây là danh sách hiện ra ở trang chi tiết |
| `countPlayableSongs` | Đếm số bài đang phát hành. `JOIN ps.song s` (không `FETCH`): chỉ cần để lọc, không cần đọc bài |
| `findPlayableCoverUrls` | Ảnh bìa của các bài đang phát hành, cùng thứ tự. Gọi với `PageRequest.of(0, 1)` để lấy ảnh đầu tiên (A4.2) |
| `" ORDER BY ..."` | Có dấu cách ở đầu, vì `PUBLISHED_CONDITION` kết thúc không có dấu cách (`docs/song.md` A4.2) |
| Bí danh bài là `s` | Bắt buộc, để khớp `PUBLISHED_CONDITION` (A4.1) |
| Bài không còn phát hành | Không bị xóa khỏi `playlist_songs`, chỉ bị lọc ra lúc đọc. Phát hành lại → tự hiện lại đúng vị trí cũ (vì `addedAt` không đổi) |

```java
    @Modifying
    @Query("DELETE FROM PlaylistSong ps WHERE ps.playlist.id = :playlistId")
    int deleteAllByPlaylistId(@Param("playlistId") Long playlistId);
}
```

Xóa mọi dòng của 1 playlist trong 1 câu (A5).

---

### C5. DTO request

#### C5.1. `CreatePlaylistRequest` — tạo playlist (form-data)

```java
public class CreatePlaylistRequest {

    @NotBlank(message = "Name is required")
    @Size(max = 100, message = "Name must not exceed 100 characters")
    private String name;

    @Size(max = 300, message = "Description must not exceed 300 characters")
    private String description;

    private Boolean isPublic;

    @NotEmpty(message = "At least 1 song is required")
    @Size(max = 200, message = "Maximum 200 songs per playlist")
    private List<Long> songIds = new ArrayList<>();

    private MultipartFile cover;

    public Boolean getIsPublic() { return isPublic; }
    public void setIsPublic(Boolean isPublic) { this.isPublic = isPublic; }

    public void setSongIds(List<Long> songIds) {
        this.songIds = (songIds != null) ? songIds : new ArrayList<>();
    }

    // ... getter, setter khác
}
```

| Code | Giải thích |
|---|---|
| Form-data (không phải JSON) | Vì có thể kèm ảnh bìa (`docs/song.md` A11) |
| `Boolean isPublic` không có nhãn | Không gửi → `null` → riêng tư (A7.1) |
| `setIsPublic(...)` | Tên setter quyết định tên key form-data là `isPublic` (A7.2) |
| `@NotEmpty` trên `List` | Danh sách phải có ít nhất 1 phần tử. (`@NotBlank` chỉ dùng cho chuỗi) |
| `@Size(max = 200)` trên `List` | Tối đa 200 phần tử (tính cả id trùng; Service bỏ trùng rồi đếm lại) |
| `songIds` gửi thế nào | Lặp key `songIds = 40`, `songIds = 12`, hoặc 1 key `songIds = 40,12` (`docs/song.md` A11.3) |
| Setter `songIds` đổi `null` thành rỗng | Phòng hờ, giống `UploadSongRequest` |
| `MultipartFile cover` không nhãn | Ảnh bìa tùy chọn; kiểm tra định dạng ở `FileStorageService` |

#### C5.2. `UpdatePlaylistRequest` — sửa thông tin (JSON)

```java
public class UpdatePlaylistRequest {

    @NotBlank(message = "Name is required")
    @Size(max = 100, message = "Name must not exceed 100 characters")
    private String name;

    @Size(max = 300, message = "Description must not exceed 300 characters")
    private String description;

    @NotNull(message = "isPublic is required")
    private Boolean isPublic;

    // ... getter, setter (getIsPublic / setIsPublic)
}
```

- JSON vì không có file. Đổi ảnh bìa là API riêng.
- **Thay toàn bộ** 3 thông tin: không gửi `description` = xóa mô tả (mục 8.5).
- `isPublic` bắt buộc (A7.1).

---

### C6. DTO response

| DTO | Dùng ở | Field |
|---|---|---|
| `PlaylistSummaryResponse` | Danh sách (của tôi, công khai của 1 người) | `id`, `name`, `coverUrl`, `isPublic`, `ownerId`, `ownerName`, `songCount`, `createdAt`, `updatedAt` |
| `PlaylistDetailResponse` | Chi tiết 1 playlist; kết quả của mọi thao tác sửa | Như trên, thêm `description`, `hasCustomCover`, `isOwner`, `songs` |
| `PlaylistSongResponse` | 1 phần tử của `songs` | `song` (`SongResponse` của module Song), `addedAt` |

Hai DTO lớn dùng Builder viết tay (`docs/song.md` C8.1). Điểm đặc biệt là tên getter:

```java
    public boolean getIsPublic() { return isPublic; }
    public boolean getHasCustomCover() { return hasCustomCover; }
    public boolean getIsOwner() { return isOwner; }
```

Viết `getIsPublic()` chứ không phải `isPublic()` → JSON giữ đúng tên `isPublic` (A7.2, mục 9.5).

Vì sao danh sách dùng **Summary** (ít trường) còn chi tiết dùng **Detail**? Danh sách 50 playlist mà mỗi cái kèm 200 bài thì response khổng lồ. Danh sách chỉ cần đủ để vẽ 1 ô (tên, ảnh, số bài); bấm vào mới tải chi tiết.

---

### C7. `mapper/PlaylistMapper.java`

```java
public class PlaylistMapper {

    private PlaylistMapper() {}

    public static PlaylistSummaryResponse toSummaryResponse(Playlist playlist, long songCount, String coverUrl) {
        return PlaylistSummaryResponse.builder()
                .id(playlist.getId())
                .name(playlist.getName())
                .coverUrl(coverUrl)
                .isPublic(playlist.isPublic())
                .ownerId(playlist.getOwner().getId())
                .ownerName(playlist.getOwner().getUsername())
                .songCount(songCount)
                .createdAt(playlist.getCreatedAt())
                .updatedAt(playlist.getUpdatedAt())
                .build();
    }
```

- `songCount`, `coverUrl` được truyền vào (Service đã tính sẵn bằng truy vấn), không lấy từ Entity.
- `ownerName` = username của chủ (không phải nghệ danh: mọi người dùng đều tạo được playlist, không chỉ nghệ sĩ).

```java
    public static PlaylistDetailResponse toDetailResponse(Playlist playlist, List<PlaylistSong> items, boolean isOwner) {
        List<PlaylistSongResponse> songs = new ArrayList<>();
        for (PlaylistSong item : items) {
            songs.add(toPlaylistSongResponse(item));
        }

        String coverUrl = playlist.getCoverUrl();
        if (coverUrl == null && !items.isEmpty()) {
            coverUrl = items.get(0).getSong().getCoverUrl();
        }

        return PlaylistDetailResponse.builder()
                .id(playlist.getId())
                .name(playlist.getName())
                .description(playlist.getDescription())
                .coverUrl(coverUrl)
                .hasCustomCover(playlist.getCoverUrl() != null)
                .isPublic(playlist.isPublic())
                .ownerId(playlist.getOwner().getId())
                .ownerName(playlist.getOwner().getUsername())
                .isOwner(isOwner)
                .songCount(songs.size())
                .createdAt(playlist.getCreatedAt())
                .updatedAt(playlist.getUpdatedAt())
                .songs(songs)
                .build();
    }

    public static PlaylistSongResponse toPlaylistSongResponse(PlaylistSong item) {
        return new PlaylistSongResponse(SongMapper.toSongResponse(item.getSong()), item.getAddedAt());
    }
}
```

| Code | Giải thích |
|---|---|
| `items` | Đã là danh sách bài đang phát hành, đúng thứ tự (`findPlayableSongs`) |
| Tính `coverUrl` | Có ảnh riêng → dùng; không có → ảnh bài đầu tiên; playlist rỗng → `null` |
| `hasCustomCover` | Dựa trên ảnh riêng (`playlist.getCoverUrl()`), không phải `coverUrl` sau khi tính. Frontend dùng để quyết định có hiện nút "Gỡ ảnh bìa" không |
| `songCount(songs.size())` | Đếm bài hiện ra được, không phải mọi dòng trong bảng |
| `SongMapper.toSongResponse(...)` | Dùng lại mapper của module Song: bài trong playlist có đúng cùng dạng JSON với bài ở mọi chỗ khác, frontend dùng chung 1 component hiển thị bài |

---

### C8. `PlaylistService` — khai báo và hàm phụ trợ

```java
@Service
public class PlaylistService {

    private static final int MAX_PLAYLISTS_PER_USER = 50;
    private static final int MAX_SONGS_PER_PLAYLIST = 200;
    private static final String COVER_FOLDER = "playlists";

    private final PlaylistRepository playlistRepository;
    private final PlaylistSongRepository playlistSongRepository;
    private final SongRepository songRepository;
    private final UserRepository userRepository;
    private final FileStorageService fileStorageService;

    // ... constructor nhận 5 bean trên
```

Đọc các hàm phụ trợ (cuối file) trước, vì method nào cũng dùng.

```java
    private User getUser(Long userId) {
        return userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("User does not exist"));
    }

    private Playlist getOwnedPlaylist(Long ownerId, Long playlistId) {
        Playlist playlist = playlistRepository.findWithOwnerById(playlistId)
                .orElseThrow(() -> new IllegalArgumentException("Playlist does not exist"));
        if (!playlist.getOwner().getId().equals(ownerId)) {
            throw new AccessDeniedException("You are not the owner of this playlist");
        }
        return playlist;
    }
```

- `getOwnedPlaylist`: chốt bảo mật của mọi thao tác sửa. Không có playlist → 400; có nhưng của người khác → 403 (A6).
- `.equals(...)` chứ không phải `==`: `getId()` trả `Long` (object). So 2 object `Long` bằng `==` là so "có phải cùng 1 object trong bộ nhớ không", với số lớn hơn 127 sẽ ra sai dù giá trị bằng nhau. Luôn dùng `.equals` để so giá trị.

```java
    private List<Song> loadPlayableSongs(List<Long> songIds) {
        Set<Long> uniqueIds = new LinkedHashSet<>();                                  // ①
        if (songIds != null) {
            for (Long songId : songIds) {
                if (songId != null) {
                    uniqueIds.add(songId);
                }
            }
        }
        if (uniqueIds.isEmpty()) {
            throw new IllegalArgumentException("At least 1 song is required");
        }
        if (uniqueIds.size() > MAX_SONGS_PER_PLAYLIST) {
            throw new IllegalArgumentException(
                    "Maximum " + MAX_SONGS_PER_PLAYLIST + " songs per playlist");
        }

        Map<Long, Song> songsById = new HashMap<>();                                  // ②
        for (Song song : songRepository.findPublishedByIds(uniqueIds, LocalDateTime.now())) {
            songsById.put(song.getId(), song);
        }

        List<Song> result = new ArrayList<>();                                        // ③
        for (Long songId : uniqueIds) {
            Song song = songsById.get(songId);
            if (song == null) {
                throw new IllegalArgumentException("Song does not exist: " + songId);
            }
            result.add(song);
        }
        return result;
    }
```

| Bước | Giải thích |
|---|---|
| ① `LinkedHashSet` | Bỏ trùng mà vẫn giữ thứ tự người dùng chọn (`[40, 12, 40]` → `40, 12`). Bỏ ô `null`. Đếm lại sau khi bỏ trùng |
| ② | Lấy mọi bài đang phát hành trong 1 câu `IN` (dùng lại truy vấn của module Song) |
| ③ | Duyệt theo thứ tự đã chọn. Id nào không có trong kết quả (không tồn tại hoặc không phát hành) → báo đúng id đó (`Song does not exist: 99`) để frontend biết bài nào lỗi |
| Trả `List<Song>` đúng thứ tự | Lúc lưu, bài đứng trước được lưu trước → `addedAt` sớm hơn → hiện trước |

```java
    private String cleanDescription(String description) {
        if (description == null || description.isBlank()) {
            return null;
        }
        return description.trim();
    }
```

Mô tả rỗng hoặc toàn dấu cách → lưu `null` (không lưu chuỗi rỗng). Có chữ → bỏ dấu cách 2 đầu. Tên playlist thì không cần hàm này vì `@NotBlank` đã chặn tên rỗng, chỉ cần `trim()`.

```java
    private PlaylistDetailResponse buildDetail(Playlist playlist, Long viewerId) {
        List<PlaylistSong> items = playlistSongRepository.findPlayableSongs(playlist.getId(), LocalDateTime.now());
        boolean isOwner = playlist.getOwner().getId().equals(viewerId);
        return PlaylistMapper.toDetailResponse(playlist, items, isOwner);
    }

    private List<PlaylistSummaryResponse> toSummaries(List<Playlist> playlists) {
        LocalDateTime now = LocalDateTime.now();
        List<PlaylistSummaryResponse> result = new ArrayList<>();
        for (Playlist playlist : playlists) {
            long songCount = playlistSongRepository.countPlayableSongs(playlist.getId(), now);
            String coverUrl = resolveCover(playlist, now);
            result.add(PlaylistMapper.toSummaryResponse(playlist, songCount, coverUrl));
        }
        return result;
    }

    private String resolveCover(Playlist playlist, LocalDateTime now) {
        if (playlist.getCoverUrl() != null) {
            return playlist.getCoverUrl();
        }
        List<String> covers = playlistSongRepository.findPlayableCoverUrls(
                playlist.getId(), now, PageRequest.of(0, 1));
        return covers.isEmpty() ? null : covers.get(0);
    }
```

| Hàm | Giải thích |
|---|---|
| `buildDetail` | Hàm dùng chung để dựng response chi tiết: lấy bài đang phát hành → xác định người xem có phải chủ không → gọi mapper. Hầu hết method public đều kết thúc bằng hàm này |
| `toSummaries` | Mỗi playlist: đếm bài + tìm ảnh bìa → đổi sang Summary. `now` lấy 1 lần cho cả danh sách → mọi playlist được tính theo cùng 1 mốc thời gian |
| `resolveCover` | Có ảnh riêng → dùng luôn, không tốn câu SQL. Không có → hỏi database ảnh của bài đầu tiên (`LIMIT 1`) |
| Số câu SQL | Mỗi playlist trong danh sách tốn 1–2 câu phụ (đếm + ảnh). 50 playlist → tối đa ~100 câu. Chấp nhận được với giới hạn 50 (mục 16.1 dòng 4) |

---

### C9. `createPlaylist` — tạo playlist

```java
    @Transactional
    public PlaylistDetailResponse createPlaylist(Long ownerId, String name, String description,
                                                 Boolean isPublic, List<Long> songIds,
                                                 MultipartFile coverFile) {
        // GIAI ĐOẠN 1: kiểm tra
        User owner = getUser(ownerId);
        if (playlistRepository.countByOwnerId(ownerId) >= MAX_PLAYLISTS_PER_USER) {
            throw new IllegalArgumentException(
                    "Maximum " + MAX_PLAYLISTS_PER_USER + " playlists per account");
        }
        List<Song> songs = loadPlayableSongs(songIds);

        // GIAI ĐOẠN 2: lưu ảnh bìa (nếu có)
        String coverUrl = null;
        if (coverFile != null && !coverFile.isEmpty()) {
            coverUrl = fileStorageService.saveImage(coverFile, COVER_FOLDER);
        }

        try {
            // GIAI ĐOẠN 3: lưu database
            Playlist playlist = new Playlist();
            playlist.setOwner(owner);
            playlist.setName(name.trim());
            playlist.setDescription(cleanDescription(description));
            playlist.setPublic(Boolean.TRUE.equals(isPublic));
            playlist.setCoverUrl(coverUrl);
            Playlist saved = playlistRepository.save(playlist);

            List<PlaylistSong> items = new ArrayList<>();
            for (Song song : songs) {
                items.add(new PlaylistSong(saved, song));
            }
            playlistSongRepository.saveAll(items);

            return buildDetail(saved, ownerId);
        } catch (RuntimeException exception) {
            // GIAI ĐOẠN 4: lỗi → dọn ảnh
            fileStorageService.delete(coverUrl);
            throw exception;
        }
    }
```

(Chú thích `// GIAI ĐOẠN` do tài liệu thêm.)

| Phần | Giải thích |
|---|---|
| `@Transactional` | Lưu 1 dòng `playlists` + nhiều dòng `playlist_songs` là 1 khối. Lỗi giữa chừng (ví dụ dòng thứ 3) → hủy hết, không để lại playlist dở dang (mục 14) |
| Giai đoạn 1 | Mọi kiểm tra không cần file làm trước, sai thì chưa tốn công lưu ảnh |
| Giai đoạn 2 | Ảnh sai định dạng / quá 2 MB → lỗi ngay, chưa có gì để dọn |
| `save(playlist)` → `saved` | `INSERT` → MySQL cấp id. `saved` mang id đó, dùng để tạo các dòng nối |
| `saveAll(items)` | Lưu cả danh sách dòng nối. Thứ tự lưu = thứ tự bài đã chọn → `addedAt` tăng dần theo đúng thứ tự |
| `buildDetail(saved, ownerId)` | Đọc lại danh sách bài trong cùng transaction (Hibernate tự ghi các dòng vừa thêm xuống trước khi chạy câu đọc, nên đọc ra đủ) |
| Giai đoạn 4 | Database tự hoàn tác nhờ `@Transactional`; nhưng file ảnh trên ổ đĩa thì phải tự tay dọn (`docs/user.md` A9.7) |

---

### C10. Xem danh sách và chi tiết

```java
    public List<PlaylistSummaryResponse> getMyPlaylists(Long ownerId) {
        return toSummaries(playlistRepository.findMyPlaylists(ownerId));
    }

    public List<PlaylistSummaryResponse> getPublicPlaylists(Long userId) {
        return toSummaries(playlistRepository.findPublicPlaylists(userId));
    }
```

2 method 1 dòng: mọi điều kiện lọc nằm trong câu truy vấn (C3). Xem playlist công khai của 1 người không tồn tại / bị khóa → mảng rỗng `[]` (không báo lỗi).

```java
    public PlaylistDetailResponse getPlaylistDetail(Long viewerId, Long playlistId) {
        Playlist playlist = playlistRepository.findWithOwnerById(playlistId)
                .orElseThrow(() -> new IllegalArgumentException("Playlist does not exist"));
        boolean isOwner = playlist.getOwner().getId().equals(viewerId);
        if (!isOwner) {
            if (playlist.getOwner().getAccountStatus() != AccountStatus.ACTIVE) {
                throw new IllegalArgumentException("Playlist does not exist");
            }
            if (!playlist.isPublic()) {
                throw new IllegalArgumentException("This playlist is private");
            }
        }
        return buildDetail(playlist, viewerId);
    }
```

| Người xem | Playlist | Kết quả |
|---|---|---|
| Chủ | Bất kỳ | Được Xem được (kể cả riêng tư) |
| Người khác | Chủ đã bị khóa / vô hiệu hóa / xóa | 400 `Playlist does not exist` (như thể không tồn tại) |
| Người khác | Riêng tư | 400 `This playlist is private` |
| Người khác | Công khai, chủ đang hoạt động | Được Xem được, `isOwner = false` |

Kiểm tra "chủ còn hoạt động" trước "công khai hay không": tài khoản bị khóa thì không lộ cả thông tin "playlist này riêng tư".

---

### C11. Sửa thông tin, ảnh bìa

```java
    public PlaylistDetailResponse updatePlaylist(Long ownerId, Long playlistId, String name,
                                                 String description, Boolean isPublic) {
        Playlist playlist = getOwnedPlaylist(ownerId, playlistId);
        playlist.setName(name.trim());
        playlist.setDescription(cleanDescription(description));
        playlist.setPublic(Boolean.TRUE.equals(isPublic));
        Playlist saved = playlistRepository.save(playlist);
        return buildDetail(saved, ownerId);
    }
```

Thay cả 3 thông tin mỗi lần (mục 8.5). Không có `@Transactional`: chỉ 1 lần ghi.

```java
    public PlaylistDetailResponse updateCover(Long ownerId, Long playlistId, MultipartFile coverFile) {
        Playlist playlist = getOwnedPlaylist(ownerId, playlistId);
        String oldCoverUrl = playlist.getCoverUrl();
        String newCoverUrl = fileStorageService.saveImage(coverFile, COVER_FOLDER);   // ①
        Playlist saved;
        try {
            playlist.setCoverUrl(newCoverUrl);
            saved = playlistRepository.save(playlist);                                 // ②
        } catch (RuntimeException exception) {
            fileStorageService.delete(newCoverUrl);
            throw exception;
        }
        fileStorageService.delete(oldCoverUrl);                                        // ③
        return buildDetail(saved, ownerId);
    }

    public PlaylistDetailResponse removeCover(Long ownerId, Long playlistId) {
        Playlist playlist = getOwnedPlaylist(ownerId, playlistId);
        String oldCoverUrl = playlist.getCoverUrl();
        if (oldCoverUrl == null) {
            throw new IllegalArgumentException("Playlist has no custom cover");
        }
        playlist.setCoverUrl(null);
        Playlist saved = playlistRepository.save(playlist);
        fileStorageService.delete(oldCoverUrl);
        return buildDetail(saved, ownerId);
    }
```

- Đổi ảnh: khuôn quen thuộc "lưu mới → ghi database → xóa cũ; ghi database lỗi thì xóa mới" (`docs/user.md` C18.3). Ở đây `try` chỉ bọc đúng bước ② (bước có thể lỗi), bước ③ nằm ngoài → nếu xóa ảnh cũ có trục trặc gì thì cũng không xóa nhầm ảnh mới.
- `Playlist saved;` khai báo trước `try`, gán bên trong: để dùng được biến này sau khối `try`.
- Gỡ ảnh: chỉ gỡ được khi đang có ảnh riêng. Gỡ xong, playlist tự quay về ảnh của bài đầu tiên.

---

### C12. Thêm và bỏ bài

```java
    @Transactional
    public PlaylistDetailResponse addSong(Long ownerId, Long playlistId, Long songId) {
        Playlist playlist = getOwnedPlaylist(ownerId, playlistId);                       // ①
        Song song = songRepository.findPublishedById(songId, LocalDateTime.now())
                .orElseThrow(() -> new IllegalArgumentException("Song does not exist"));  // ②
        if (playlistSongRepository.existsByPlaylistIdAndSongId(playlistId, songId)) {
            throw new IllegalArgumentException("Song is already in this playlist");     // ③
        }
        if (playlistSongRepository.countByPlaylistId(playlistId) >= MAX_SONGS_PER_PLAYLIST) {
            throw new IllegalArgumentException(
                    "Maximum " + MAX_SONGS_PER_PLAYLIST + " songs per playlist");       // ④
        }
        playlistSongRepository.save(new PlaylistSong(playlist, song));                   // ⑤
        playlist.markUpdated();                                                          // ⑥
        playlistRepository.save(playlist);
        return buildDetail(playlist, ownerId);
    }
```

| Bước | Giải thích |
|---|---|
| ① | Phải là chủ (400 / 403) |
| ② | Chỉ thêm được bài đang phát hành |
| ③ | Đã có → 400. Hai request cùng lúc cùng lọt qua bước này → ràng buộc duy nhất của database chặn request thứ 2 → 409 (A2) |
| ④ | Đủ 200 dòng → không thêm được (đếm mọi dòng, kể cả bài đang bị ẩn) |
| ⑤ | `INSERT` 1 dòng nối, `addedAt` = bây giờ → bài mới luôn ở cuối playlist |
| ⑥ | Đánh dấu playlist "vừa sửa" (C1) rồi lưu → `UPDATE playlists SET updated_at = ...` |
| `@Transactional` | Thêm dòng nối và cập nhật `updatedAt` cùng thành công hoặc cùng hủy |

```java
    @Transactional
    public PlaylistDetailResponse removeSong(Long ownerId, Long playlistId, Long songId) {
        Playlist playlist = getOwnedPlaylist(ownerId, playlistId);
        PlaylistSong item = playlistSongRepository.findByPlaylistIdAndSongId(playlistId, songId)
                .orElseThrow(() -> new IllegalArgumentException("Song is not in this playlist"));
        playlistSongRepository.delete(item);
        playlist.markUpdated();
        playlistRepository.save(playlist);
        return buildDetail(playlist, ownerId);
    }
```

- **Không** kiểm tra bài còn phát hành hay không: bỏ được cả bài đang bị ẩn (nếu biết id), để dọn chỗ.
- `delete(item)`: xóa thật dòng nối (`DELETE`). Bài hát không bị ảnh hưởng gì.

---

### C13. `deletePlaylist` — xóa playlist

```java
    @Transactional
    public void deletePlaylist(Long ownerId, Long playlistId) {
        Playlist playlist = getOwnedPlaylist(ownerId, playlistId);
        String coverUrl = playlist.getCoverUrl();
        playlistSongRepository.deleteAllByPlaylistId(playlistId);   // xóa con trước
        playlistRepository.delete(playlist);                        // rồi xóa cha
        playlistRepository.flush();                                 // ghi xuống MySQL ngay
        fileStorageService.delete(coverUrl);                        // cuối cùng mới xóa file
    }
```

Giải thích chi tiết ở A5:

- **Xóa thật** (không phải xóa mềm như bài hát hay tài khoản): playlist là dữ liệu cá nhân, không có giá trị lịch sử cần giữ.
- Thứ tự con → cha vì khóa ngoại.
- `flush()` để mọi lỗi database lộ ra trước khi xóa file ảnh.
- `coverUrl` được lấy ra trước khi xóa playlist (sau khi xóa thì không đọc được nữa).
- `delete(null)` không làm gì: playlist không có ảnh riêng thì bước cuối tự bỏ qua. Ảnh của các bài hát không bao giờ bị xóa ở đây.

---

### C14. `controller/PlaylistController.java`

```java
@RestController
@RequestMapping("/api/playlists")
public class PlaylistController {

    private final PlaylistService playlistService;
    private final UserService userService;

    // ... constructor

    private Long me(Authentication authentication) {
        return userService.getByEmail(authentication.getName()).getId();
    }

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<PlaylistDetailResponse> createPlaylist(Authentication authentication,
                                                                 @Valid @ModelAttribute CreatePlaylistRequest request) {
        PlaylistDetailResponse response = playlistService.createPlaylist(
                me(authentication),
                request.getName(),
                request.getDescription(),
                request.getIsPublic(),
                request.getSongIds(),
                request.getCover());
        return ResponseEntity.ok(response);
    }

    @GetMapping("/me")
    public ResponseEntity<List<PlaylistSummaryResponse>> getMyPlaylists(Authentication authentication) {
        return ResponseEntity.ok(playlistService.getMyPlaylists(me(authentication)));
    }

    @GetMapping("/users/{userId}")
    public ResponseEntity<List<PlaylistSummaryResponse>> getPublicPlaylists(@PathVariable Long userId) {
        return ResponseEntity.ok(playlistService.getPublicPlaylists(userId));
    }

    @GetMapping("/{playlistId}")
    public ResponseEntity<PlaylistDetailResponse> getPlaylist(Authentication authentication,
                                                              @PathVariable Long playlistId) {
        return ResponseEntity.ok(playlistService.getPlaylistDetail(me(authentication), playlistId));
    }

    @PostMapping("/{playlistId}/songs/{songId}")
    public ResponseEntity<PlaylistDetailResponse> addSong(Authentication authentication,
                                                          @PathVariable Long playlistId,
                                                          @PathVariable Long songId) {
        return ResponseEntity.ok(playlistService.addSong(me(authentication), playlistId, songId));
    }

    // ... updatePlaylist (JSON), updateCover (form-data "cover"), removeCover,
    //     removeSong, deletePlaylist: cùng 1 khuôn
}
```

| Code | Giải thích |
|---|---|
| Không có `@PreAuthorize` | Mọi role (USER, ARTIST, ADMIN) đều dùng được. "Chỉ chủ được sửa" kiểm tra trong Service (A6). `SecurityConfig` đã bắt phải đăng nhập |
| `@PostMapping(consumes = MULTIPART_FORM_DATA_VALUE)` không có đường dẫn | Xử lý đúng `POST /api/playlists` |
| `/me` và `/{playlistId}` | Cùng dạng `GET /api/playlists/<gì đó>`; đường dẫn cố định `/me` được ưu tiên (`docs/song.md` C18) |
| `/users/{userId}` | Không cần `Authentication`: kết quả không phụ thuộc ai đang xem |
| `/{playlistId}/songs/{songId}` | 2 biến trên đường dẫn, mỗi biến 1 `@PathVariable`, tên khớp tên trong ngoặc nhọn. Không cần body |
| Controller rất mỏng | Service đã trả DTO (A8), Controller chỉ gọi và trả |

Bảng 10 API (tiền tố `/api/playlists`):

| API | Service | Body |
|---|---|---|
| `POST` (gốc) | `createPlaylist` | form-data: `name`, `description`, `isPublic`, `songIds`, `cover` |
| `GET /me` | `getMyPlaylists` | |
| `GET /users/{userId}` | `getPublicPlaylists` | |
| `GET /{playlistId}` | `getPlaylistDetail` | |
| `PUT /{playlistId}` | `updatePlaylist` | JSON `UpdatePlaylistRequest` |
| `PUT /{playlistId}/cover` | `updateCover` | form-data `cover` |
| `DELETE /{playlistId}/cover` | `removeCover` | |
| `POST /{playlistId}/songs/{songId}` | `addSong` | |
| `DELETE /{playlistId}/songs/{songId}` | `removeSong` | |
| `DELETE /{playlistId}` | `deletePlaylist` | → `{"message": "Playlist deleted"}` |

---

### C15. Theo dấu: tạo → thêm bài → bài bị ẩn → xem lại → xóa

Lan (id 7) tạo playlist "Nhạc chill" với 2 bài 40 và 12.

#### Bước 1 — Tạo

```http
POST /api/playlists
Authorization: Bearer <token của Lan>
Content-Type: multipart/form-data

name = Nhạc chill
songIds = 40,12
```

```text
JwtAuthenticationFilter, RateLimitFilter, luật URL (cần đăng nhập) ✔       (docs/user.md C25)
Spring điền CreatePlaylistRequest; @Valid: name ✔, songIds có 2 phần tử ✔
me(): SELECT * FROM users WHERE email = 'lan@gmail.com'                     → 7
PlaylistService.createPlaylist (C9)                                         → BEGIN
  SELECT * FROM users WHERE id = 7
  SELECT COUNT(*) FROM playlists WHERE user_id = 7                          → 4 (< 50 ✔)
  SELECT ... FROM songs WHERE id IN (40, 12) AND <đã phát hành>             → đủ 2 bài ✔
  (không có ảnh → bỏ qua lưu ảnh)
  INSERT INTO playlists (user_id, name, description, is_public, cover_url, created_at, updated_at)
         VALUES (7, 'Nhạc chill', NULL, 0, NULL, <bây giờ>, <bây giờ>)      → id 3
  INSERT INTO playlist_songs (playlist_id, song_id, added_at) VALUES (3, 40, 21:00:00.100)
  INSERT INTO playlist_songs (playlist_id, song_id, added_at) VALUES (3, 12, 21:00:00.105)
  buildDetail: SELECT ps.*, s.* FROM playlist_songs ps JOIN songs s ...
               WHERE ps.playlist_id = 3 AND <đã phát hành> ORDER BY ps.added_at, ps.id
                                                                            → COMMIT
200 { id: 3, name: "Nhạc chill", isPublic: false, isOwner: true, songCount: 2,
      coverUrl: <ảnh bài 40>, hasCustomCover: false, songs: [ bài 40, bài 12 ] }
```

#### Bước 2 — Thêm bài 25

```http
POST /api/playlists/3/songs/25
```

```text
PlaylistService.addSong (C12)                                               → BEGIN
  SELECT p.*, u.* FROM playlists p JOIN users u ... WHERE p.id = 3          → chủ là 7 = Lan ✔
  SELECT ... FROM songs WHERE id = 25 AND <đã phát hành>                    ✔
  SELECT 1 FROM playlist_songs WHERE playlist_id = 3 AND song_id = 25       → chưa có ✔
  SELECT COUNT(*) FROM playlist_songs WHERE playlist_id = 3                 → 2 (< 200 ✔)
  INSERT INTO playlist_songs (3, 25, <bây giờ>)
  UPDATE playlists SET updated_at = <bây giờ>, ... WHERE id = 3             (markUpdated)
                                                                            → COMMIT
200 { ..., songCount: 3, songs: [ 40, 12, 25 ] }
```

#### Bước 3 — Nghệ sĩ của bài 40 ẩn bài

Module Song: `UPDATE songs SET status = 'HIDDEN' ... WHERE id = 40`. Không có code nào của Playlist chạy. Dòng `(3, 40)` trong `playlist_songs` vẫn còn nguyên.

#### Bước 4 — Lan mở lại playlist

```http
GET /api/playlists/3
```

```text
findPlayableSongs: bài 40 không còn thỏa <đã phát hành> → bị lọc ra
200 { ..., songCount: 2, coverUrl: <ảnh bài 12>, songs: [ 12, 25 ] }
```

Ảnh bìa tự đổi sang ảnh bài 12 (giờ là bài đầu tiên đang phát hành). Nghệ sĩ hiện lại bài 40 → bài 40 tự quay về **đứng đầu** (vì `added_at` của nó sớm nhất).

#### Bước 5 — Bạn của Lan (id 9) thử sửa

```http
PUT /api/playlists/3
Authorization: Bearer <token của bạn Lan>

{"name": "Của tôi", "isPublic": true}
```

```text
getOwnedPlaylist: chủ là 7, người gọi là 9 → AccessDeniedException
GlobalExceptionHandler → 403 {"message": "You do not have permission to access this resource"}
(chưa có gì bị thay đổi)
```

#### Bước 6 — Lan xóa playlist

```http
DELETE /api/playlists/3
```

```text
PlaylistService.deletePlaylist (C13)                                        → BEGIN
  getOwnedPlaylist ✔
  DELETE FROM playlist_songs WHERE playlist_id = 3                          → xóa 3 dòng (cả dòng bài 40)
  DELETE FROM playlists WHERE id = 3                                        (gửi ngay nhờ flush)
  (không có ảnh riêng → bỏ qua xóa file)
                                                                            → COMMIT
200 {"message": "Playlist deleted"}
```

Bài 40, 12, 25 vẫn nguyên vẹn trong bảng `songs`.

---

### C16. Ví dụ luyện tập: tự thêm 1 API mới

> **Cẩn thận:** Đây là bài tập, code dưới đây không có trong dự án.

**Yêu cầu giả định:** nút "Công khai / Riêng tư" bật tắt nhanh trên trang chi tiết, không phải gửi lại tên và mô tả như API sửa.
API: `PUT /api/playlists/{playlistId}/visibility`, body JSON `{"isPublic": true}`.

**Bước 1 — DTO request mới** (`dto/playlist/UpdateVisibilityRequest.java`):

```java
public class UpdateVisibilityRequest {

    @NotNull(message = "isPublic is required")
    private Boolean isPublic;

    public Boolean getIsPublic() { return isPublic; }
    public void setIsPublic(Boolean isPublic) { this.isPublic = isPublic; }
}
```

Getter / setter tên `getIsPublic` / `setIsPublic` để key JSON là `isPublic` (A7.2).

**Bước 2 — Service** (`PlaylistService.java`, thêm method):

```java
public PlaylistDetailResponse updateVisibility(Long ownerId, Long playlistId, boolean isPublic) {
    Playlist playlist = getOwnedPlaylist(ownerId, playlistId);   // dùng lại chốt bảo mật: chỉ chủ
    playlist.setPublic(isPublic);
    Playlist saved = playlistRepository.save(playlist);
    return buildDetail(saved, ownerId);                          // dùng lại hàm dựng response
}
```

**Bước 3 — Controller** (`PlaylistController.java`, thêm method):

```java
@PutMapping("/{playlistId}/visibility")
public ResponseEntity<PlaylistDetailResponse> updateVisibility(Authentication authentication,
                                                               @PathVariable Long playlistId,
                                                               @Valid @RequestBody UpdateVisibilityRequest request) {
    return ResponseEntity.ok(playlistService.updateVisibility(
            me(authentication), playlistId, request.getIsPublic()));
}
```

**Bước 4 — Database?** Không đổi gì.

**Bước 5 — Test bằng Postman:**

| Thử | Mong đợi |
|---|---|
| Chủ playlist, `{"isPublic": true}` | 200, `isPublic: true` |
| Chủ playlist, body `{}` | 400 `isPublic is required` |
| Chủ playlist, `{"isPublic": "abc"}` | 400 `Invalid request data` |
| Người khác | 403 |
| Playlist id không tồn tại | 400 `Playlist does not exist` |
| Người khác gọi `GET /api/playlists/users/{idChủ}` sau khi bật công khai | Thấy playlist này |

**Bước 6 — Git:** nhánh riêng → commit → Pull Request (`docs/user.md` C26).

---

### C17. Bài tập tự kiểm tra (có đáp án)

1. Vì sao bảng nối playlist – bài hát là 1 entity riêng (`PlaylistSong`) chứ không dùng `@ManyToMany` như nghệ sĩ feat?
2. Bấm "Thêm vào playlist" 2 lần thật nhanh cho cùng 1 bài. 2 request nhận gì?
3. `findWithOwnerById` khác `findById` có sẵn ở điểm nào? Vì sao cần?
4. Bạn của Lan gọi `DELETE /api/playlists/3` (playlist của Lan). Mã gì? Message gì?
5. Tạo playlist với `songIds = 40,40,12`. Playlist có mấy bài?
6. Tạo playlist với `songIds = 40,99` mà bài 99 đang bị ẩn. Kết quả? Có playlist nào được tạo ra không?
7. Tạo playlist kèm ảnh bìa hợp lệ nhưng có 1 bài không tồn tại. File ảnh có bị bỏ lại trên ổ đĩa không?
8. Playlist có 3 bài, bài đầu tiên bị Admin gỡ. `coverUrl` (khi không có ảnh riêng) và `songCount` thay đổi thế nào?
9. Thêm bài vào playlist thì `updatedAt` của playlist có đổi không? Nhờ dòng code nào?
10. Vì sao JSON có trường `isPublic` chứ không phải `public`, dù Entity dùng getter `isPublic()`?
11. Tạo playlist mà không gửi key `isPublic`. Playlist công khai hay riêng tư?
12. Trong `deletePlaylist`, nếu bỏ dòng `deleteAllByPlaylistId(...)` thì chuyện gì xảy ra?
13. Trong `deletePlaylist`, `flush()` để làm gì?
14. Tài khoản của Lan bị Admin khóa. Người khác mở playlist công khai của Lan nhận gì?

**Đáp án**

1. Mỗi dòng nối cần thêm cột `added_at` (để sắp thứ tự bài). `@ManyToMany` chỉ tạo bảng 2 cột, không chứa được cột thêm (A1).
2. Request đầu 200. Request sau: thường là 400 `Song is already in this playlist`; nếu 2 request trùng đúng thời điểm (cùng qua bước kiểm tra) thì ràng buộc duy nhất chặn → 409 `Data already exists` (A2, C12).
3. `findWithOwnerById` dùng `JOIN FETCH p.owner`: đọc kèm chủ playlist trong cùng 1 câu SQL. Mọi thao tác đều cần kiểm tra chủ ngay sau đó, nên tránh được 1 câu SQL phụ (A3).
4. **403** `You do not have permission to access this resource`: `getOwnedPlaylist` ném `AccessDeniedException` (A6, C8).
5. **2 bài** (40, 12): `LinkedHashSet` bỏ trùng, giữ thứ tự (C8).
6. **400** `Song does not exist: 99`. Không: lỗi ở giai đoạn kiểm tra, chưa ghi gì (C8, C9).
7. Lỗi xảy ra ở giai đoạn 1 (`loadPlayableSongs`), trước khi lưu ảnh → ảnh chưa từng được lưu. (Nếu lỗi xảy ra sau khi lưu ảnh, khối `catch` sẽ xóa ảnh, C9.)
8. `coverUrl` tự đổi sang ảnh của bài thứ 2 (giờ là bài đầu đang phát hành); `songCount` từ 3 xuống 2. Dòng nối vẫn còn trong database (C4, C7).
9. **Có**, nhờ `playlist.markUpdated()` rồi `playlistRepository.save(playlist)`. Không có dòng này thì bảng `playlists` không thay đổi gì, `@PreUpdate` không chạy (C1, C12).
10. Entity không bao giờ đi ra JSON. JSON được tạo từ DTO, và DTO cố ý đặt getter `getIsPublic()` → Jackson ra trường `isPublic` (A7.2, C6).
11. **Riêng tư**: `null` → `Boolean.TRUE.equals(null)` = `false` (A7.1).
12. MySQL từ chối xóa playlist vì còn dòng `playlist_songs` trỏ tới (khóa ngoại) → lỗi → transaction rollback → không xóa được gì (A5).
13. Bắt Hibernate gửi câu `DELETE` xuống MySQL ngay, để nếu có lỗi thì lỗi xảy ra trước khi xóa file ảnh bìa (A5, C13).
14. **400** `Playlist does not exist` khi mở chi tiết; danh sách playlist công khai của Lan trả mảng rỗng `[]` (C3, C10).

---

## PHẦN D — FRONTEND, TEST, VẬN HÀNH VÀ PHỤ LỤC

---

## 11. TÓM TẮT CHO FRONTEND (WEB VÀ MOBILE)

Từ bản 01/12/2026, hướng dẫn frontend đầy đủ nằm ở 3 phần riêng: Phần W (web React), Phần M (mobile React Native) và Phần E (từng API). Mục 11 còn lại là bản tóm tắt: những việc frontend nào cũng phải làm đúng, mỗi việc chỉ tới chỗ đọc chi tiết.

### 11.1. Đường dẫn ảnh và giá trị `null`

- `coverUrl` (của playlist và của bài hát), `audioUrl` là đường dẫn tương đối (`/uploads/...`). Luôn ghép với địa chỉ server trước khi dùng (`mediaUrl`, `playlistCover`: W4). File ở `/uploads/**` mở được không cần token (E0.7).
- `coverUrl` của playlist là `null` (không có ảnh riêng, bài đầu tiên cũng không có ảnh, hoặc playlist rỗng): hiện ảnh mặc định.
- `description` có thể `null`: không hiện dòng mô tả; mở hộp sửa thì để ô trống.
- Tên trường đúng chính xác: `isPublic`, `isOwner`, `hasCustomCover`, `songIds`, `ownerName`, `songCount`, `addedAt` (E0.3).

### 11.2. Danh sách "Playlist của tôi" dùng chung

- Gọi E2 1 lần sau khi đăng nhập, cất ở 1 chỗ dùng chung cho thanh bên và menu "Thêm vào playlist" (W5.4; mobile chép nguyên file đó, M2).
- Mọi API tạo / sửa trả chi tiết playlist: dùng nó cập nhật luôn ô tương ứng trong danh sách (`saveDetail`), không gọi lại E2.
- Xóa playlist (E10) thì bỏ ô đó khỏi danh sách.

### 11.3. Tạo playlist

- Gửi `FormData`: `name`, `description`, `isPublic` (`"true"` / `"false"`), `songIds` (lặp key, mỗi lần 1 id, đúng thứ tự), `cover` (không bắt buộc). Không tự đặt `Content-Type` (E1).
- Kiểm tra trước: tên 1–100 ký tự, mô tả tối đa 300, ít nhất 1 bài, tối đa 200 bài, ảnh JPG / PNG / WEBP tối đa 2MB (web: W6.2; mobile đổi ảnh sang JPG: M4).
- Khóa nút Tạo trong lúc gửi (bấm 2 lần = 2 playlist). Đủ 50 playlist thì khóa nút "Tạo playlist".
- Gặp `Song does not exist: <id>`: bỏ bài có id đó khỏi danh sách đã chọn (W6.2).

### 11.4. Trang chi tiết playlist

- Gọi E4. 2 lỗi `This playlist is private` và `Playlist does not exist` hiện thành trang thông báo (W6.3, M6).
- `isOwner` quyết định hiện / ẩn mọi nút sửa. Người khác bấm sửa sẽ nhận 403 (E0.8).
- Hiện bài đúng thứ tự server trả. Cột "Ngày thêm" lấy từ `addedAt` (giờ Việt Nam, không cộng trừ 7 tiếng).

### 11.5. Sửa thông tin, ảnh bìa, xóa

- E5 thay cả 3 thông tin: luôn gửi đủ `name`, `description`, `isPublic`. Quên `description` là mô tả bị xóa (W6.4).
- Đổi ảnh bìa: key `cover` (E6). Nút "Gỡ ảnh bìa" chỉ hiện khi `hasCustomCover` (E7).
- Xóa playlist: bắt buộc hỏi xác nhận, không khôi phục được (E10).
- Mọi API sửa trả chi tiết mới: thay dữ liệu trang bằng response.

### 11.6. Bỏ bài khỏi playlist

- E9, chỉ chủ thấy nút. Bỏ rồi thêm lại thì bài về cuối (W6.5).

### 11.7. Trang cá nhân

- E3 trả playlist công khai của 1 người; mọi trường hợp "không có gì" đều trả `[]` (W6.7).
- Chưa có API hồ sơ công khai: tên lấy từ `ownerName` truyền qua trang.

### 11.8. Phát cả playlist

- Hàng chờ = `playlist.songs.map((item) => item.song)`, đúng thứ tự. Phát từ bài được bấm, bài sau nối tiếp; hết playlist thì chuyển sang gợi ý (web: W6.8, mobile: M8).
- Mỗi bài bắt đầu phát đều ghi 1 lượt nghe (`docs/song.md` E4), lỗi thì bỏ qua.
- "Phát ngẫu nhiên": xáo trộn ở frontend (`shuffle`, W4), không có API.

### 11.9. "Thêm vào playlist" trên mỗi bài hát

Mục này được trỏ tới từ `docs/song.md` W6.3 và từ `docs/song.md` mục 23.3.

- Đặt menu "Thêm vào playlist" ở mọi chỗ có bài hát: danh sách, tìm kiếm, trang nghệ sĩ, chi tiết bài, màn "Đang phát".
- Danh sách để chọn là playlist của tôi (11.2). Dòng đầu "+ Tạo playlist mới" mở hộp tạo với bài này chọn sẵn.
- Bấm 1 playlist thì gọi E8. `Song is already in this playlist` và 409 `Data already exists` đều nghĩa là "bài đã có": báo nhẹ, không phải lỗi.
- Code đầy đủ: W6.6 (web), M7 (mobile).

### 11.10. Lỗi

- Mọi lỗi có dạng `{ "message": "..." }`. Dịch bằng bảng W5.3 (gộp vào `errors.js` có sẵn: W5.1).
- Lỗi chung (401, 429, 500, lỗi mạng): E0.5. Lỗi cần xử lý riêng ở module Playlist: W5.2.
- Lỗi hay gặp do code frontend: W7 (web), M9 (mobile).

### 11.11. Nếu dùng AI để viết code frontend

Đưa cho AI: Phần E, Phần W (hoặc M) và mục 7 của tài liệu này, kèm yêu cầu:

- Viết theo đúng stack, cấu trúc thư mục, cách gọi API đang có trong dự án frontend (axios / `request` dùng chung, `AuthContext`, router). Không tạo bộ gọi API mới nếu dự án đã có.
- Giữ nguyên chính xác tên trường (phân biệt hoa thường): `songIds`, `isPublic`, `isOwner`, `hasCustomCover`, `coverUrl`, `ownerId`, `ownerName`, `songCount`, `addedAt`.
- Mọi đường dẫn file là tương đối, phải ghép địa chỉ server.
- Không sửa backend, không tự bịa thêm API không có trong Phần E.
- Dùng lại component hiển thị bài hát và trình phát nhạc đang có.
- Tự kiểm tra theo checklist W8 (web) hoặc M10 (mobile).

---

## 12. HƯỚNG DẪN TEST BẰNG POSTMAN

### 12.1. Chuẩn bị

1. **2 tài khoản** đang hoạt động: A (chủ playlist) và **B** (người khác). Đăng nhập cả 2 qua `POST /api/auth/login`, lưu `token` và `userId` của từng người.
2. Ít nhất 4 bài hát đang phát hành. Lấy id bằng `GET /api/songs?page=0&size=20` (ghi lại 4 id, gọi là S1, S2, S3, S4; nên có ít nhất 1 bài có ảnh bìa).
3. Nếu test ẩn bài: 1 tài khoản **ARTIST** là chủ của 1 trong các bài trên.
4. 1 ảnh JPG dưới 2MB, 1 ảnh trên 2MB, 1 file `.txt` đổi đuôi thành `.jpg`.
5. Postman: tạo Environment có biến `baseUrl = http://localhost:8080` (hoặc VPS), `tokenA`, `tokenB`. Mỗi request: tab **Authorization → Bearer Token → `{{tokenA}}`**.

### 12.2. Kịch bản chính (chạy theo thứ tự)

| # | Tài khoản | Request | Kết quả mong đợi |
|---|---|---|---|
| 1 | A | `POST /api/playlists` form-data: `name=Test 1`, `songIds=S1`, `songIds=S2`, `songIds=S3` | 200, `isPublic: false`, `songCount: 3`, `songs` đúng thứ tự S1, S2, S3, `hasCustomCover: false`, `coverUrl` = ảnh của S1 (hoặc `null`), `isOwner: true`. Ghi lại `id` = P |
| 2 | A | `GET /api/playlists/me` | Mảng có P ở đầu, `songCount: 3` |
| 3 | A | `GET /api/playlists/P` | Giống kết quả bước 1 |
| 4 | B | `GET /api/playlists/P` | 400 `This playlist is private` |
| 5 | B | `GET /api/playlists/users/{userIdA}` | `[]` (P đang riêng tư) |
| 6 | A | `PUT /api/playlists/P` JSON `{"name":"Test 1 sửa","description":"Mô tả","isPublic":true}` | 200, tên/mô tả mới, `isPublic: true`, `updatedAt` mới |
| 7 | B | `GET /api/playlists/P` | 200, `isOwner: false` |
| 8 | B | `GET /api/playlists/users/{userIdA}` | Mảng có P |
| 9 | B | `PUT /api/playlists/P` (body hợp lệ) | 403 |
| 10 | B | `POST /api/playlists/P/songs/S4` | 403 |
| 11 | B | `DELETE /api/playlists/P` | 403 |
| 12 | A | `POST /api/playlists/P/songs/S4` | 200, S4 nằm cuối, `songCount: 4` |
| 13 | A | `POST /api/playlists/P/songs/S4` (lần 2) | 400 `Song is already in this playlist` |
| 14 | A | `DELETE /api/playlists/P/songs/S2` | 200, còn S1, S3, S4 |
| 15 | A | `DELETE /api/playlists/P/songs/S2` (lần 2) | 400 `Song is not in this playlist` |
| 16 | A | `POST /api/playlists/P/songs/S2` | 200, S2 giờ nằm cuối: S1, S3, S4, S2 |
| 17 | A | `PUT /api/playlists/P/cover` form-data `cover` = ảnh JPG | 200, `hasCustomCover: true`, `coverUrl` bắt đầu `/uploads/playlists/` |
| 18 | — | Mở `{{baseUrl}}` + `coverUrl` trên trình duyệt | Thấy ảnh |
| 19 | A | `PUT /api/playlists/P/cover` lại với ảnh khác | 200, `coverUrl` mới. Dùng Postman `GET` đường dẫn ảnh cũ → 404 (file đã bị xóa; mở bằng trình duyệt có thể vẫn thấy do cache 1 giờ) |
| 20 | A | `DELETE /api/playlists/P/cover` | 200, `hasCustomCover: false`, `coverUrl` = ảnh của bài đầu (S1) |
| 21 | A | `DELETE /api/playlists/P/cover` (lần 2) | 400 `Playlist has no custom cover` |
| 22 | A | `DELETE /api/playlists/P` | 200 `{"message":"Playlist deleted"}` |
| 23 | A | `GET /api/playlists/P` | 400 `Playlist does not exist` |
| 24 | A | `GET /api/playlists/me` | Không còn P |

### 12.3. Kịch bản kiểm tra dữ liệu sai (tạo playlist)

| # | Body form-data | Kết quả mong đợi |
|---|---|---|
| 1 | Không có `name` | 400 `Name is required` |
| 2 | `name` = `"   "` | 400 `Name is required` |
| 3 | `name` dài 101 ký tự | 400 `Name must not exceed 100 characters` |
| 4 | `description` dài 301 ký tự | 400 `Description must not exceed 300 characters` |
| 5 | Không có `songIds` | 400 `At least 1 song is required` |
| 6 | `songIds = abc` | 400 `Invalid value for songIds` |
| 7 | `songIds = 999999` (không tồn tại) | 400 `Song does not exist: 999999` |
| 8 | `isPublic = abc` | 400 `Invalid value for isPublic` |
| 9 | `songIds = S1`, `songIds = S1`, `songIds = S2` | 200, chỉ 2 bài S1, S2 (bỏ trùng) |
| 10 | 1 key `songIds = S3,S1,S2` | 200, đúng thứ tự S3, S1, S2 |
| 11 | Không gửi `isPublic` | 200, `isPublic: false` |
| 12 | `cover` = ảnh > 2MB | 400 `Image must not exceed 2MB` |
| 13 | `cover` = file .txt đổi đuôi .jpg | 400 `Only JPG, PNG or WEBP images are allowed` hoặc `Invalid or corrupted image file` |
| 14 | Body raw JSON thay vì form-data | 415 |
| 15 | Không có token | 401 |

### 12.4. Kịch bản sửa thông tin sai

| # | Body JSON | Kết quả mong đợi |
|---|---|---|
| 1 | `{"description":"x","isPublic":true}` | 400 `Name is required` |
| 2 | `{"name":"x","description":"x"}` | 400 `isPublic is required` |
| 3 | `{"name":"x","isPublic":"abc"}` | 400 `Invalid request data` |
| 4 | `{"name":"x","isPublic":true}` (không có description) | 200, `description: null` (mô tả bị xóa) |
| 5 | `{"name":"  x  ","description":"   ","isPublic":true}` | 200, `name: "x"`, `description: null` |
| 6 | JSON thiếu dấu `}` | 400 `Invalid request data` |

### 12.5. Kịch bản "bài đang phát hành"

| # | Thao tác | Kết quả mong đợi |
|---|---|---|
| 1 | A tạo playlist Q gồm S1, S2, S3 (S1 có ảnh bìa, Q không có ảnh riêng) | `coverUrl` = ảnh S1 |
| 2 | ARTIST chủ bài S1 ẩn bài: `PUT /api/artist/songs/S1/hide` | |
| 3 | A `GET /api/playlists/Q` | `songs` chỉ còn S2, S3; `songCount: 2`; `coverUrl` = ảnh S2 (hoặc `null`) |
| 4 | A `GET /api/playlists/me` | Q có `songCount: 2` |
| 5 | A `POST /api/playlists/Q/songs/S1` | 400 `Song does not exist` |
| 6 | ARTIST hiện lại: `PUT /api/artist/songs/S1/show` | |
| 7 | A `GET /api/playlists/Q` | Lại đủ S1, S2, S3, S1 đứng đầu như cũ |

### 12.6. Kịch bản giới hạn và tài khoản bị khóa (tùy chọn)

| # | Thao tác | Kết quả mong đợi |
|---|---|---|
| 1 | A tạo đủ 50 playlist, tạo cái thứ 51 | 400 `Maximum 50 playlists per account` |
| 2 | Playlist có 200 bài, thêm bài thứ 201 | 400 `Maximum 200 songs per playlist` (dễ test hơn bằng cách tạm đổi hằng số trên local) |
| 3 | A có playlist công khai P. Admin khóa A | B: `GET /api/playlists/P` → 400 `Playlist does not exist`; `GET /api/playlists/users/{userIdA}` → `[]` |
| 4 | Admin mở khóa A | B xem lại được P |
| 5 | `GET /api/playlists/abc` | 400 `Invalid parameter: playlistId` |
| 6 | `GET /api/playlists/users/abc` | 400 `Invalid parameter: userId` |

### 12.7. Kiểm tra trực tiếp trong MySQL (tùy chọn)

```bash
mysql -u myspotify -p myspotify_db
```

(Nhập mật khẩu khi được hỏi. Không ghi mật khẩu vào câu lệnh.)

```sql
-- Playlist của 1 tài khoản
SELECT id, name, is_public, cover_url, created_at, updated_at FROM playlists WHERE user_id = 21;

-- Các dòng của 1 playlist, đúng thứ tự hiển thị (kể cả bài đang bị ẩn)
SELECT ps.id, ps.song_id, s.title, s.status, ps.added_at
FROM playlist_songs ps JOIN songs s ON s.id = ps.song_id
WHERE ps.playlist_id = 3
ORDER BY ps.added_at, ps.id;

-- Sau khi xóa playlist 3: phải không còn dòng nào
SELECT COUNT(*) FROM playlist_songs WHERE playlist_id = 3;
```

---

## 13. BẢO MẬT VÀ PHÂN QUYỀN

### 13.1. Ma trận quyền

| API | Chưa đăng nhập | Chủ playlist | Người khác |
|---|---|---|---|
| Tạo playlist | 401 | — | Được (tạo cho chính mình) |
| Playlist của tôi | 401 | Được | Được (của chính họ) |
| Playlist công khai của 1 người | 401 | Được | Được |
| Chi tiết | 401 | Được | Chỉ khi công khai + chủ còn hoạt động |
| Sửa, đổi/gỡ ảnh, thêm/bỏ bài, xóa | 401 | Được | 403 |
| File ảnh `/uploads/playlists/...` | Được | Được | Được |

### 13.2. Các lớp bảo vệ

| Lớp | Chặn cái gì | Ở đâu |
|---|---|---|
| Token JWT + phiên Redis | Người lạ, token cũ | `JwtAuthenticationFilter` |
| Rate limit | Spam: 100 request / 60 giây / tài khoản | `RateLimitFilter` |
| Id lấy từ token | Giả làm người khác: không API nào nhận id người gọi từ frontend | `PlaylistController.me(...)` |
| Kiểm tra chủ playlist | Sửa playlist người khác | `PlaylistService.getOwnedPlaylist` |
| Kiểm tra quyền xem | Xem playlist riêng tư / của tài khoản bị khóa | `getPlaylistDetail`, `findPublicPlaylists` |
| DTO tách biệt | Lộ dữ liệu: response chỉ có `ownerId`, `ownerName`, không có email hay thông tin khác của chủ | `PlaylistMapper` |
| DTO request | Gửi kèm trường lạ (VD `owner`, `id`) để phá: DTO chỉ có đúng các trường được phép | `CreatePlaylistRequest`, `UpdatePlaylistRequest` |
| Kiểm tra ảnh | Upload file độc: định dạng, dung lượng, chữ ký file | `FileStorageService.saveImage` |
| Tên file UUID | Ghi đè, đoán đường dẫn | `FileStorageService` |
| Câu truy vấn tham số hóa | SQL injection | Spring Data JPA |

### 13.3. Ví dụ tấn công và cách hệ thống chặn

| Kẻ xấu thử | Kết quả |
|---|---|
| B gọi `DELETE /api/playlists/3` (của A) | 403, playlist A không sao |
| B dò `GET /api/playlists/1`, `/2`, `/3`... | Playlist riêng tư → `This playlist is private`, không thấy nội dung |
| Gửi `ownerId` / `owner` trong body tạo playlist | Bị bỏ qua, chủ luôn là người có token |
| Thêm bài chưa duyệt vào playlist để "nghe trước" | 400 `Song does not exist` |
| Đặt tên playlist chứa `' OR 1=1 --` | Lưu như chữ bình thường |
| Upload `virus.html` đổi tên `anh.jpg` | 400 (không đúng chữ ký ảnh) |

---

## 14. XỬ LÝ ĐỒNG THỜI (NHIỀU REQUEST CÙNG LÚC)

| Tình huống | Cơ chế | Kết quả |
|---|---|---|
| Bấm "Thêm" 2 lần đúng cùng lúc cùng 1 bài | Service kiểm tra trước; database có `UNIQUE (playlist_id, song_id)` chặn request thứ 2 | Request 1: 200. Request 2: 400 `Song is already in this playlist` hoặc 409 `Data already exists` |
| Tạo playlist bị lỗi giữa chừng (VD lưu bài thứ 3 lỗi) | `@Transactional` | Hủy toàn bộ, không để lại playlist dở dang; ảnh bìa vừa lưu bị xóa |
| Xóa playlist | `@Transactional`: xóa `playlist_songs` + `playlists` cùng 1 khối | Hoặc xóa hết, hoặc không xóa gì |
| Đổi ảnh bìa lỗi khi lưu database | Lưu ảnh mới → lưu DB → mới xóa ảnh cũ | Playlist luôn có 1 ảnh hợp lệ |

Giới hạn đã biết (chấp nhận được trong phạm vi dự án, xem mục 16):

- Giới hạn 50 playlist / 200 bài kiểm tra bằng "đếm rồi mới lưu". 2 request đúng cùng lúc ở sát giới hạn có thể vượt 1 đơn vị.
- Bảng `playlists` không có cột `version` (optimistic locking). 2 tab cùng sửa thông tin 1 playlist → lần lưu sau ghi đè lần lưu trước.

---

## 15. CẤU HÌNH, DEPLOY VÀ DATABASE

### 15.1. Không có cấu hình riêng

Module Playlist không thêm khóa cấu hình mới. Dùng lại:

- `app.upload-dir` (thư mục lưu ảnh, ảnh playlist nằm ở `<upload-dir>/playlists/`).
- `spring.servlet.multipart.max-file-size=100MB` / `max-request-size=110MB` (giới hạn upload tổng).
- Rate limit chung.

### 15.2. Deploy

1. Làm trên nhánh tính năng (ví dụ `playlist`), mở Pull Request, merge vào `main`.
2. GitHub Actions tự build và chạy `deploy.sh` trên VPS.

> **Cẩn thận:** VPS dùng `spring.jpa.hibernate.ddl-auto=validate`: Hibernate chỉ kiểm tra, không tự tạo bảng. Với môi trường mới (VPS mới, database mới), phải tạo 2 bảng `playlists`, `playlist_songs` trước (SQL ở mục 6.4), nếu không ứng dụng không khởi động được (lỗi thiếu bảng).

### 15.3. Lưu ý khi xóa dữ liệu bằng SQL

- **Xóa hẳn 1 bài hát** (`DELETE FROM songs ...`): phải xóa các dòng trong `playlist_songs` trước, nếu không MySQL báo lỗi khóa ngoại:
  ```sql
  DELETE FROM playlist_songs WHERE song_id = 15;
  ```
  (Bình thường nghệ sĩ "xóa bài" chỉ là xóa mềm `status = DELETED`, dòng vẫn còn → không gặp lỗi này.)
- **Xóa hẳn 1 tài khoản** bằng SQL: phải xóa `playlist_songs` của các playlist của họ → xóa `playlists` → rồi mới xóa `users`. (Bình thường tài khoản chỉ bị xóa mềm.)
- **Xóa playlist bằng SQL**: xóa `playlist_songs` trước, rồi `playlists`. File ảnh bìa riêng phải tự xóa tay trên VPS.

### 15.4. Chạy thử trên máy của bạn

1. Chạy được backend trên máy theo `docs/user.md` mục 21.7.
2. Có ít nhất vài bài đang phát hành để cho vào playlist: làm theo `docs/song.md` mục 24.5 (tạo nghệ sĩ → đăng bài → Admin duyệt).
3. Lần chạy đầu, `ddl-auto=update` tự tạo 2 bảng `playlists`, `playlist_songs`. Kiểm tra trong MySQL:
   ```sql
   SHOW CREATE TABLE playlist_songs;
   ```
   Phải thấy dòng `UNIQUE KEY uk_playlist_songs_playlist_song (playlist_id, song_id)` và 2 khóa ngoại.
4. Chạy kịch bản Postman ở mục 12.2. Sau mỗi bước, nhìn lại dữ liệu:
   ```sql
   SELECT id, user_id, name, is_public, cover_url, updated_at FROM playlists;
   SELECT * FROM playlist_songs ORDER BY playlist_id, added_at;
   ```
5. Thử tình huống "bài bị ẩn" bằng tài khoản nghệ sĩ (`PUT /api/artist/songs/{id}/hide`), rồi mở lại playlist: bài biến mất, nhưng dòng trong `playlist_songs` vẫn còn (C15 bước 3, 4).

---

## 16. GIỚI HẠN ĐÃ BIẾT VÀ HƯỚNG PHÁT TRIỂN

### 16.1. Giới hạn hiện tại

| # | Giới hạn | Ảnh hưởng | Hướng cải thiện |
|---|---|---|---|
| 1 | Không đổi được thứ tự bài (kéo thả) | Không đưa được 1 bài lên đầu; bỏ rồi thêm lại thì bài về cuối | Thêm cột `position` + API sắp xếp lại |
| 2 | Sau khi tạo chỉ thêm được từng bài 1 | Thêm nhiều bài tốn nhiều request | API thêm nhiều bài 1 lần |
| 3 | Bài bị ẩn / bị xóa vẫn chiếm chỗ trong giới hạn 200 nhưng không hiện ra | Playlist hiện 198 bài mà không thêm được bài mới; người dùng không thấy bài để bỏ | Không đếm bài không phát hành, hoặc API dọn bài không còn phát hành |
| 4 | Danh sách playlist: khoảng 2 câu SQL phụ cho mỗi playlist (đếm bài + ảnh dự phòng) | Chậm hơn khi có nhiều playlist (tối đa 50 nên vẫn ổn) | Gom bằng 1 câu `GROUP BY` |
| 5 | Chi tiết playlist: thông tin nghệ sĩ, feat, thể loại của từng bài được tải thêm (truy vấn phụ) | Playlist 200 bài có thể nhiều câu SQL | `JOIN FETCH` / `@EntityGraph` |
| 6 | Không có cột `version` | 2 tab cùng sửa → lần sau ghi đè lần trước | `@Version` như bảng `songs` |
| 7 | Giới hạn 50/200 không nguyên tử | 2 request sát giới hạn đúng cùng lúc có thể vượt 1 | Khóa dòng (`SELECT ... FOR UPDATE`) hoặc đếm bằng Redis |
| 8 | Admin không có công cụ quản lý playlist | Tên / ảnh playlist công khai phản cảm không gỡ được | API Admin ẩn/xóa playlist; lọc từ ngữ khi tạo/sửa tên |
| 9 | Chưa có API hồ sơ công khai của người dùng | Trang cá nhân người khác thiếu tên, ảnh đại diện | `GET /api/users/{userId}/public-profile` |
| 10 | Ảnh bìa dự phòng chỉ xét bài đầu tiên | Bài đầu không có ảnh → playlist không có ảnh dù bài sau có | Lấy bài đầu tiên có ảnh; hoặc ghép lưới 4 ảnh như Spotify |
| 11 | Tên playlist được phép trùng | Người dùng dễ nhầm | Có thể giữ nguyên (Spotify cũng cho trùng) |

### 16.2. Ý tưởng mở rộng

- Kéo thả sắp xếp bài, thêm nhiều bài 1 lần.
- Thích / theo dõi playlist của người khác; mục "Playlist đã thích".
- Tìm kiếm playlist công khai.
- Gợi ý bài hát để thêm vào playlist (dựa trên thể loại các bài đang có, kết hợp service AI Python).
- Playlist cộng tác (nhiều người cùng thêm bài).
- Chia sẻ playlist riêng tư bằng link bí mật.
- Lọc từ ngữ không phù hợp ở tên/mô tả playlist (service FastAPI nhỏ).

---

## 17. CÂU HỎI THƯỜNG GẶP

**H: Mình chưa học Spring Boot, đọc từ đâu?**
Đ: Phần A của `docs/user.md` (kiến thức chung) → Phần A của `docs/song.md` (truy vấn, upload file) → Phần A của tài liệu này → lộ trình thứ 2 ở mục 1.2. Module Playlist nhỏ (12 file) nên là module dễ đọc trọn vẹn nhất để luyện.

**H: Vì sao chỉ cần đăng nhập là gọi được API sửa playlist, không có `@PreAuthorize`?**
Đ: Mọi role đều được có playlist. Câu hỏi "playlist này có phải của bạn không" cần đọc database nên kiểm tra trong Service (`getOwnedPlaylist`), sai thì 403 (A6, C8).

**H: Trong `PlaylistSongRepository` gõ thiếu bí danh `s` (viết `JOIN FETCH ps.song` không có `s`) thì sao?**
Đ: `PUBLISHED_CONDITION` dùng `s.status`, `s.releaseAt`... không có bí danh `s` → câu JPQL sai → ứng dụng không khởi động được (A4.1).

**H: Tạo playlist mà không chọn bài được không?**
Đ: Không. Tạo bắt buộc có ít nhất 1 bài (giống Spotify gợi ý bài lúc tạo). Tạo xong có thể bỏ hết bài.

**H: Playlist mới tạo sao người khác không thấy?**
Đ: Mặc định là riêng tư. Gửi `isPublic=true` lúc tạo, hoặc sửa sang công khai sau.

**H: Bài hát trong playlist tự nhiên biến mất?**
Đ: Bài đó không còn phát hành (nghệ sĩ ẩn bài, Admin gỡ bài, nghệ sĩ bị khóa, hoặc bài bị xóa). Khi bài phát hành lại, nó tự xuất hiện lại đúng vị trí cũ.

**H: Ảnh bìa playlist tự đổi dù tôi không làm gì?**
Đ: Playlist không có ảnh riêng thì dùng ảnh của bài đang phát hành đầu tiên. Bài đầu bị bỏ hoặc bị ẩn → ảnh tự đổi theo bài kế tiếp. Muốn cố định → tải ảnh riêng.

**H: Playlist hiện 198 bài mà thêm bài mới bị báo đủ 200?**
Đ: Có 2 bài đang bị ẩn/bị xóa vẫn chiếm chỗ (mục 7.1, 16.1 dòng 3).

**H: Sửa tên playlist xong mô tả bị mất?**
Đ: API sửa thay toàn bộ 3 thông tin. Không gửi `description` = xóa mô tả. Phải gửi lại mô tả cũ.

**H: Bỏ 1 bài rồi thêm lại, sao bài đó xuống cuối?**
Đ: Thêm lại là 1 dòng mới với `addedAt` mới. Thứ tự luôn theo thời điểm thêm.

**H: Tôi là ADMIN, sao không sửa/xóa được playlist của người khác?**
Đ: Đúng thiết kế hiện tại: Admin cũng chỉ là "người khác" với playlist. Chưa có API quản trị playlist (mục 16).

**H: Gọi `GET /api/playlists/users/{id của tôi}` sao không thấy playlist riêng tư?**
Đ: API này cho thấy đúng những gì người khác nhìn thấy. Xem đủ → `GET /api/playlists/me`.

**H: Xóa playlist có xóa bài hát không?**
Đ: Không. Chỉ xóa playlist, danh sách bài của nó và ảnh bìa riêng. Bài hát gốc, lượt nghe, các playlist khác không bị ảnh hưởng.

**H: Nghe nhạc trong playlist có được tính lượt nghe không?**
Đ: Có, nếu frontend gọi `POST /api/songs/{songId}/play` khi bắt đầu phát mỗi bài (giống phát ở chỗ khác).

**H: Vì sao tạo playlist dùng form-data còn sửa thông tin dùng JSON?**
Đ: Tạo playlist có thể kèm ảnh bìa (file) → bắt buộc form-data. Sửa thông tin không có file → dùng JSON cho gọn. Đổi ảnh có API riêng (form-data).

**H: `songIds` gửi thế nào trong Postman?**
Đ: Body → form-data → thêm nhiều dòng cùng key `songIds`, mỗi dòng 1 id. Hoặc 1 dòng giá trị `15,22,9`.

**H: Thời gian `createdAt` có số lẻ dài sau giây?**
Đ: Là phần lẻ của giây (micro giây), bình thường. Frontend định dạng lại khi hiển thị.

**H: Xem playlist riêng tư của người khác sao nhận 400 chứ không phải 403?**
Đ: Theo thiết kế của module: 403 chỉ dành cho việc sửa, xóa playlist của người khác (mục 7.7). Xem playlist riêng tư báo 400 `This playlist is private` để frontend hiện đúng câu thông báo (E4).

**H: Có phân trang danh sách bài trong playlist không?**
Đ: Không. 1 playlist tối đa 200 bài, E4 trả tất cả 1 lần. Web hiện cả bảng; mobile dùng `FlatList` để cuộn mượt (M6).

**H: Hết bài cuối của playlist thì sao?**
Đ: Do frontend quyết định. Trình phát mẫu ở W6.8, M8 chuyển sang chế độ gợi ý (`docs/song.md` E9), giống Spotify tự phát tiếp.

**H: Đang nghe playlist mà thêm, bỏ bài thì hàng chờ có đổi theo không?**
Đ: Không. Hàng chờ là bản chụp lúc bấm Phát (W6.8). Bấm Phát lại để lấy hàng chờ mới.

**H: Mở 2 tab, xóa playlist ở tab này thì tab kia thế nào?**
Đ: Tab kia vẫn hiện playlist cũ cho tới khi tải lại. Bấm gì ở playlist đó cũng nhận `Playlist does not exist`: hiện trang "Không tìm thấy playlist" và gọi lại E2 (W5.2).

**H: Frontend biết người đang xem có phải chủ playlist không bằng cách nào?**
Đ: Đọc `isOwner` trong chi tiết playlist (E4). Không cần tự so `ownerId` với id của mình.

---

## 18. PHỤ LỤC

### 18.1. Bảng tổng hợp API

| # | Method | URL | Body | Trả về | Lỗi đặc trưng |
|---|---|---|---|---|---|
| 1 | POST | `/api/playlists` | form-data: `name`, `description`, `isPublic`, `songIds`, `cover` | `PlaylistDetailResponse` | `Maximum 50 playlists per account`, `Song does not exist: <id>` |
| 2 | GET | `/api/playlists/me` | — | `PlaylistSummaryResponse[]` | |
| 3 | GET | `/api/playlists/users/{userId}` | — | `PlaylistSummaryResponse[]` | |
| 4 | GET | `/api/playlists/{playlistId}` | — | `PlaylistDetailResponse` | `This playlist is private` |
| 5 | PUT | `/api/playlists/{playlistId}` | JSON: `name`, `description`, `isPublic` | `PlaylistDetailResponse` | `isPublic is required`, 403 |
| 6 | PUT | `/api/playlists/{playlistId}/cover` | form-data: `cover` | `PlaylistDetailResponse` | `File is required`, 403 |
| 7 | DELETE | `/api/playlists/{playlistId}/cover` | — | `PlaylistDetailResponse` | `Playlist has no custom cover`, 403 |
| 8 | POST | `/api/playlists/{playlistId}/songs/{songId}` | — | `PlaylistDetailResponse` | `Song is already in this playlist`, `Maximum 200 songs per playlist`, 403, 409 |
| 9 | DELETE | `/api/playlists/{playlistId}/songs/{songId}` | — | `PlaylistDetailResponse` | `Song is not in this playlist`, 403 |
| 10 | DELETE | `/api/playlists/{playlistId}` | — | `{ "message": "Playlist deleted" }` | 403 |

### 18.2. Bảng message lỗi nghiệp vụ và nơi phát sinh

| Message | Phát sinh ở |
|---|---|
| `Name is required` | `CreatePlaylistRequest`, `UpdatePlaylistRequest` (`@NotBlank`) |
| `Name must not exceed 100 characters` | 2 DTO trên (`@Size`) |
| `Description must not exceed 300 characters` | 2 DTO trên (`@Size`) |
| `isPublic is required` | `UpdatePlaylistRequest` (`@NotNull`) |
| `At least 1 song is required` | `CreatePlaylistRequest` (`@NotEmpty`) + `PlaylistService.loadPlayableSongs` |
| `Maximum 200 songs per playlist` | `CreatePlaylistRequest` (`@Size`) + `loadPlayableSongs` + `addSong` |
| `Maximum 50 playlists per account` | `PlaylistService.createPlaylist` |
| `Song does not exist: <id>` | `PlaylistService.loadPlayableSongs` |
| `Song does not exist` | `PlaylistService.addSong` |
| `Song is already in this playlist` | `PlaylistService.addSong` |
| `Song is not in this playlist` | `PlaylistService.removeSong` |
| `Playlist does not exist` | `getPlaylistDetail`, `getOwnedPlaylist` |
| `This playlist is private` | `getPlaylistDetail` |
| `Playlist has no custom cover` | `PlaylistService.removeCover` |
| `User does not exist` | `PlaylistService.getUser` |
| 403 (chủ playlist) | `PlaylistService.getOwnedPlaylist` (`AccessDeniedException`) |
| Lỗi ảnh (`Image ...`, `Only JPG...`, `Invalid or corrupted image file`) | `FileStorageService.saveImage` |
| `Invalid value for <trường>` | `GlobalExceptionHandler` (sai kiểu ở form-data) |
| `Invalid request data` | `GlobalExceptionHandler` (JSON sai) |
| `Invalid parameter: <tên>` | `GlobalExceptionHandler` (id trong đường dẫn không phải số) |
| `File is required` | `GlobalExceptionHandler` (thiếu key file) |
| `Data already exists` | `GlobalExceptionHandler` (vi phạm UNIQUE) |

### 18.3. Bản đồ "muốn sửa X thì mở file nào"

| Muốn thay đổi | Mở file |
|---|---|
| Thêm / sửa API, đường dẫn | `controller/PlaylistController.java` |
| Quy tắc nghiệp vụ (ai xem, ai sửa, giới hạn...) | `service/PlaylistService.java` |
| Số playlist tối đa | `PlaylistService.MAX_PLAYLISTS_PER_USER` |
| Số bài tối đa | `PlaylistService.MAX_SONGS_PER_PLAYLIST` và `@Size(max = 200)` trong `CreatePlaylistRequest` |
| Độ dài tên / mô tả | `@Size` trong 2 DTO request và `length` trong `entity/Playlist.java` (+ `ALTER TABLE` trên VPS) |
| Thư mục lưu ảnh bìa | `PlaylistService.COVER_FOLDER` |
| Thứ tự playlist trong danh sách | `PlaylistRepository.findMyPlaylists`, `findPublicPlaylists` (`ORDER BY`) |
| Thứ tự bài trong playlist | `PlaylistSongRepository.findPlayableSongs`, `findPlayableCoverUrls` (`ORDER BY`) |
| Điều kiện "bài đang phát hành" | `SongRepository.PUBLISHED_CONDITION` (ảnh hưởng cả module Song) |
| Cách tính ảnh bìa | `PlaylistMapper.toDetailResponse` + `PlaylistService.resolveCover` |
| Trường JSON trả về | `dto/playlist/*Response.java` + `mapper/PlaylistMapper.java` |
| Thông báo lỗi chung | `exception/GlobalExceptionHandler.java` |

### 18.4. Tài liệu liên quan

- `docs/user.md`: tài khoản, đăng nhập, token, hồ sơ. Phần N, Phần A là kiến thức chung; Phần W, Phần M là phần nền của hướng dẫn frontend.
- `docs/song.md`: bài hát, điều kiện "đang phát hành", nghe nhạc, ghi lượt nghe, thể loại, trình phát nhạc (`PlayerContext`) mà W6.8, M8 viết lại.
- Hướng dẫn frontend phần thể loại (trước đây là file `GENRE_FRONTEND.md`) đã gộp vào `docs/song.md`.
- Swagger: `http://157.66.100.87:8080/swagger-ui.html`, xem danh sách API. Chưa có chỗ dán token nên chưa thử được các API của module Playlist (N5).
- Comment trong từng file code của module: giải thích chi tiết từng dòng, viết cho người chưa học Spring.

### 18.5. Bản đồ file → mục giải thích

| File | Nghiệp vụ (Phần B) | Giải thích code (Phần C) |
|---|---|---|
| `entity/Playlist.java` | 6.1, 7 | C1, A7 |
| `entity/PlaylistSong.java` | 6.2, 7.4 | C2, A1, A2 |
| `repository/PlaylistRepository.java` | 7.6 | C3, A3 |
| `repository/PlaylistSongRepository.java` | 7.3, 7.4, 7.5 | C4, A4, A5 |
| `dto/playlist/CreatePlaylistRequest.java`, `UpdatePlaylistRequest.java` | 8.1, 8.5 | C5, A7 |
| `dto/playlist/PlaylistSummaryResponse.java`, `PlaylistDetailResponse.java`, `PlaylistSongResponse.java` | 9 | C6, A7.2 |
| `mapper/PlaylistMapper.java` | 7.5, 9 | C7 |
| `service/PlaylistService.java` | 7, 8 | C8 → C13, A5, A6, A8 |
| `controller/PlaylistController.java` | 4, 8 | C14 |

### 18.6. Kiểu dữ liệu TypeScript cho frontend

Viết đúng theo các class DTO trong `dto/playlist/` và `dto/song/SongResponse.java`. Dùng được cho cả web (TypeScript) và mobile. Viết JavaScript thường thì coi như bảng tra tên trường.

```ts
// ===== Dùng chung =====
export interface MessageResponse { message: string; }            // E10 và mọi lỗi
export interface ArtistSummary { id: number; artistName: string; }

// ===== Bài hát (giống hệt các API bài hát, docs/song.md E1) =====
export interface SongResponse {
  id: number;
  title: string;
  audioUrl: string;              // đường dẫn tương đối, ghép BASE_URL để phát
  coverUrl: string | null;
  canvasUrl: string | null;
  durationSeconds: number;
  playCount: number;
  releaseAt: string;             // giờ Việt Nam, "2026-10-12T16:30:00"
  artistId: number;
  artistName: string;
  featuredArtists: ArtistSummary[];
  genreId: number | null;
  genreName: string | null;
}

// ===== 1 ô playlist trong danh sách (E2, E3) =====
export interface PlaylistSummary {
  id: number;
  name: string;
  coverUrl: string | null;       // đã tính sẵn: ảnh riêng → ảnh bài đầu → null
  isPublic: boolean;
  ownerId: number;
  ownerName: string;             // username của chủ
  songCount: number;             // chỉ đếm bài đang phát hành
  createdAt: string;
  updatedAt: string;
}

// ===== 1 bài trong playlist =====
export interface PlaylistSong {
  song: SongResponse;
  addedAt: string;
}

// ===== Chi tiết playlist (E1, E4 → E9) =====
export interface PlaylistDetail {
  id: number;
  name: string;
  description: string | null;
  coverUrl: string | null;
  hasCustomCover: boolean;
  isPublic: boolean;
  ownerId: number;
  ownerName: string;
  isOwner: boolean;              // người đang xem có phải chủ không
  songCount: number;             // = songs.length
  createdAt: string;
  updatedAt: string;
  songs: PlaylistSong[];         // đúng thứ tự thêm, có thể []
}

// ===== Dữ liệu gửi lên =====
export interface CreatePlaylistInput {   // E1, gửi bằng FormData
  name: string;                  // 1–100 ký tự
  description?: string;          // tối đa 300 ký tự
  isPublic?: boolean;            // không gửi = false
  songIds: number[];             // 1–200 bài, đúng thứ tự muốn xếp
  cover?: File | null;           // web: File. Mobile: { uri, name, type }
}

export interface UpdatePlaylistInput {   // E5, gửi JSON. Luôn gửi đủ 3 trường
  name: string;
  description: string | null;    // null hoặc "" = xóa mô tả
  isPublic: boolean;
}
```

### 18.7. Bảng tra: chức năng → API → nghiệp vụ → code

| Chức năng | Thẻ API | Nghiệp vụ | Hàm xử lý chính | Code | Web | Mobile |
|---|---|---|---|---|---|---|
| Tạo playlist | E1 | 7.1, 7.2, 7.3, 8.1 | `PlaylistService.createPlaylist` | C9 | W6.2 | M5 |
| Playlist của tôi | E2 | 8.2 | `PlaylistService.getMyPlaylists` | C10 | W5.4, W6.1 | M2, M6 |
| Playlist công khai của 1 người | E3 | 7.6, 8.3 | `PlaylistService.getPublicPlaylists` | C10 | W6.7 | M6 |
| Chi tiết 1 playlist | E4 | 7.3, 7.5, 7.6, 8.4 | `PlaylistService.getPlaylistDetail` | C10 | W6.3 | M6 |
| Sửa tên, mô tả, công khai | E5 | 7.7, 8.5 | `PlaylistService.updatePlaylist` | C11 | W6.4 | M6 |
| Đổi ảnh bìa | E6 | 7.5, 8.6 | `PlaylistService.updateCover` | C11 | W6.4 | M4, M6 |
| Gỡ ảnh bìa | E7 | 7.5, 8.7 | `PlaylistService.removeCover` | C11 | W6.4 | M6 |
| Thêm 1 bài | E8 | 7.3, 7.4, 8.8 | `PlaylistService.addSong` | C12, N4 | W6.6 | M7 |
| Bỏ 1 bài | E9 | 7.8, 8.9 | `PlaylistService.removeSong` | C12 | W6.5 | M6 |
| Xóa playlist | E10 | 7.9, 8.10 | `PlaylistService.deletePlaylist` | C13 | W6.3 | M6 |
| Phát cả playlist | (file `audioUrl`, `docs/song.md` E4) | 11.8 | Trình phát của frontend | | W6.8 | M8 |
