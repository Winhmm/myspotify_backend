# MODULE SONG — TÀI LIỆU ĐẦY ĐỦ

Nghiệp vụ, API, hướng dẫn frontend web, hướng dẫn mobile và giải thích code của module bài hát.

| Thông tin | Nội dung |
|---|---|
| Dự án | MySpotify Backend (Spring Boot 4.1.1, MySQL, Redis, MongoDB). `pom.xml` khai Java 17, VPS chạy JDK 25 |
| Package gốc | `com.winhmm.myspotify` |
| Cập nhật lần cuối | 16/11/2026 |
| Khớp với code | Nhánh `main`, commit `fec248e` (01/12/2026). Code module Song không thay đổi kể từ Pull Request #11 (Pull Request #12 chỉ thêm module bài đăng, không đụng tới module Song) |
| Tài liệu liên quan | `docs/user.md` (tài khoản, đăng nhập, xin làm nghệ sĩ; Phần N và Phần A của tài liệu đó là kiến thức chung, nên đọc trước), `docs/playlist.md` (module Playlist, dùng lại bài hát của module này), `postman_test/song.md` (test module Song bằng Postman) |

## BẠN LÀ AI? BẮT ĐẦU TỪ ĐÂU?

| Bạn là | Bắt đầu ở | Sau đó |
|---|---|---|
| Người chưa biết gì về công nghệ | Phần N của `docs/user.md`, rồi Phần N của tài liệu này | Mục 2, 8, 9, 10, 11 trong Phần B |
| Bạn làm frontend web (React) | Phần W | Tra từng API ở Phần E |
| Bạn làm frontend mobile (React Native) | Phần M | W5, W6, rồi tra từng API ở Phần E |
| Tester | `postman_test/song.md` | Phần E: mỗi API có sẵn các trường hợp lỗi để thử |
| Người làm backend | Phần B | Phần C |

Lộ trình đọc chi tiết cho từng người: mục 1.2.

---

## MỤC LỤC

**Mở đầu**

- 0. [Có gì mới trong bản cập nhật này](#0-có-gì-mới-trong-bản-cập-nhật-này)
- 1. [Cách đọc tài liệu này](#1-cách-đọc-tài-liệu-này)

**[Phần N. Nhập môn module Song cho người chưa biết gì về công nghệ](#phần-n--nhập-môn-module-song-cho-người-chưa-biết-gì-về-công-nghệ)**

- N1. [Module Song trong 10 phút](#n1-module-song-trong-10-phút)
- N2. [Một bài hát gồm những gì? Cất ở đâu?](#n2-một-bài-hát-gồm-những-gì-cất-ở-đâu)
- N3. [Nghe 1 bài nhạc qua mạng diễn ra thế nào?](#n3-nghe-1-bài-nhạc-qua-mạng-diễn-ra-thế-nào)
- N4. [SQL thực hành với dữ liệu bài hát](#n4-sql-thực-hành-với-dữ-liệu-bài-hát)
- N5. [Theo tính năng "Ghi nhận lượt nghe" đi xuyên qua 5 file code](#n5-theo-tính-năng-ghi-nhận-lượt-nghe-đi-xuyên-qua-5-file-code)
- N6. [Tự bấm thử: đăng nhập, lấy danh sách bài, nghe 1 bài](#n6-tự-bấm-thử-đăng-nhập-lấy-danh-sách-bài-nghe-1-bài)
- N7. [Từ điển "đời thường ↔ kỹ thuật" của module Song](#n7-từ-điển-đời-thường--kỹ-thuật-của-module-song)

**[Phần A. Kiến thức nền riêng cho module Song](#phần-a--kiến-thức-nền-riêng-cho-module-song)**

- A1. [Cần biết gì trước khi đọc tiếp?](#a1-cần-biết-gì-trước-khi-đọc-tiếp)
- A2. [Quan hệ giữa các bảng: một – một, nhiều – một, nhiều – nhiều](#a2-quan-hệ-giữa-các-bảng-một--một-nhiều--một-nhiều--nhiều)
- A3. [Tải lười (LAZY), "giữ phiên tới hết request" và vấn đề N+1](#a3-tải-lười-lazy-giữ-phiên-tới-hết-request-và-vấn-đề-n1)
- A4. [JPQL: tự viết câu truy vấn bằng @Query](#a4-jpql-tự-viết-câu-truy-vấn-bằng-query)
- A5. [Phân trang và sắp xếp](#a5-phân-trang-và-sắp-xếp)
- A6. [Câu lệnh UPDATE trực tiếp: @Modifying](#a6-câu-lệnh-update-trực-tiếp-modifying)
- A7. [Khóa lạc quan (optimistic locking) — @Version](#a7-khóa-lạc-quan-optimistic-locking--version)
- A8. [Tự động điền thời gian: @PrePersist, @PreUpdate](#a8-tự-động-điền-thời-gian-prepersist-preupdate)
- A9. [MongoDB — database dạng "tài liệu"](#a9-mongodb--database-dạng-tài-liệu)
- A10. [Chạy nền: @Async](#a10-chạy-nền-async)
- A11. [Upload file: form-data, MultipartFile và @ModelAttribute](#a11-upload-file-form-data-multipartfile-và-modelattribute)
- A12. [Phục vụ file và phát nhạc: HTTP Range, mã 206](#a12-phục-vụ-file-và-phát-nhạc-http-range-mã-206)
- A13. [Đọc "ruột" file: chữ ký đầu file và thời lượng](#a13-đọc-ruột-file-chữ-ký-đầu-file-và-thời-lượng)
- A14. [Gọi sang 1 service khác: RestClient](#a14-gọi-sang-1-service-khác-restclient)
- A15. [Regex nâng cao: đọc lời bài hát LRC](#a15-regex-nâng-cao-đọc-lời-bài-hát-lrc)
- A16. [Builder, generic và Function](#a16-builder-generic-và-function)
- A17. [Thời gian: LocalDateTime không có múi giờ](#a17-thời-gian-localdatetime-không-có-múi-giờ)
- A18. [Redis "chỉ ghi nếu chưa có": chống tăng lượt nghe ảo](#a18-redis-chỉ-ghi-nếu-chưa-có-chống-tăng-lượt-nghe-ảo)

**[Phần B. Nghiệp vụ: hệ thống làm gì](#phần-b--nghiệp-vụ-hệ-thống-làm-gì)**

- 2. [Module Song giải quyết bài toán gì?](#2-module-song-giải-quyết-bài-toán-gì)
- 3. [Từ điển thuật ngữ](#3-từ-điển-thuật-ngữ)
- 4. [Danh sách use case và API](#4-danh-sách-use-case-và-api)
- 5. [Kiến trúc và vị trí các file](#5-kiến-trúc-và-vị-trí-các-file)
- 6. [Hành trình của 1 request](#6-hành-trình-của-1-request)
- 7. [Dữ liệu: MySQL, MongoDB và ổ đĩa](#7-dữ-liệu-mysql-mongodb-và-ổ-đĩa)
- 8. [Trạng thái và vòng đời bài hát](#8-trạng-thái-và-vòng-đời-bài-hát)
- 9. [Luồng nghiệp vụ của nghệ sĩ (ARTIST)](#9-luồng-nghiệp-vụ-của-artist)
- 10. [Luồng nghiệp vụ của quản trị viên (ADMIN)](#10-luồng-nghiệp-vụ-của-admin)
- 11. [Luồng nghiệp vụ của người nghe](#11-luồng-nghiệp-vụ-của-người-nghe)
- 12. [Lịch sử nghe gần đây (MongoDB)](#12-lịch-sử-nghe-gần-đây-mongodb)
- 13. [Thể loại nhạc (Genre)](#13-thể-loại-nhạc-genre)
- 14. [Canvas: video nền ngắn của bài hát](#14-canvas--video-nền-ngắn-của-bài-hát)
- 15. [Lời bài hát (Lyrics)](#15-lời-bài-hát-lyrics)
- 16. [Gợi ý bài hát (Recommendation)](#16-gợi-ý-bài-hát-recommendation)
- 17. [Lưu trữ file nhạc, ảnh và video](#17-lưu-trữ-file-nhạc-ảnh-và-video)
- 18. [Bảo mật và phân quyền](#18-bảo-mật-và-phân-quyền)
- 19. [Xử lý đồng thời (nhiều người thao tác cùng lúc)](#19-xử-lý-đồng-thời-nhiều-người-thao-tác-cùng-lúc)
- 20. [Thời gian và múi giờ](#20-thời-gian-và-múi-giờ)
- 21. [Phân trang](#21-phân-trang)
- 22. [Xử lý lỗi](#22-xử-lý-lỗi)

**[Phần E. Từ điển API: 29 thẻ, mỗi API 1 thẻ](#phần-e--từ-điển-api-29-thẻ-mỗi-api-1-thẻ)**

- E0. [Những điều chung cho cả 29 API](#e0-những-điều-chung-cho-cả-29-api)
- E1. [Danh sách bài hát đang phát hành](#e1-danh-sách-bài-hát-đang-phát-hành): `GET /api/songs`
- E2. [Tìm kiếm bài hát](#e2-tìm-kiếm-bài-hát): `GET /api/songs/search`
- E3. [Chi tiết 1 bài hát](#e3-chi-tiết-1-bài-hát): `GET /api/songs/{songId}`
- E4. [Ghi nhận lượt nghe](#e4-ghi-nhận-lượt-nghe): `POST /api/songs/{songId}/play`
- E5. [Trang nghệ sĩ](#e5-trang-nghệ-sĩ): `GET /api/songs/artists/{artistId}`
- E6. [Danh sách thể loại](#e6-danh-sách-thể-loại): `GET /api/genres`
- E7. [Nghe gần đây của tôi](#e7-nghe-gần-đây-của-tôi): `GET /api/users/me/history`
- E8. [Lời bài hát (người nghe)](#e8-lời-bài-hát-người-nghe): `GET /api/songs/{songId}/lyrics`
- E9. [Gợi ý phát tiếp](#e9-gợi-ý-phát-tiếp): `GET /api/songs/{songId}/recommendations`
- E10. [Bài khác của cùng nghệ sĩ](#e10-bài-khác-của-cùng-nghệ-sĩ): `GET /api/songs/{songId}/recommendations/artist`
- E11. [Gợi ý theo thể loại yêu thích](#e11-gợi-ý-theo-thể-loại-yêu-thích): `GET /api/recommendations/genres`
- E12. [Đăng bài hát mới](#e12-đăng-bài-hát-mới): `POST /api/artist/songs`
- E13. [Bài hát của tôi](#e13-bài-hát-của-tôi): `GET /api/artist/songs`
- E14. [Tìm nghệ sĩ để thêm góp giọng](#e14-tìm-nghệ-sĩ-để-thêm-góp-giọng): `GET /api/artist/search-artists`
- E15. [Sửa tên bài và người góp giọng](#e15-sửa-tên-bài-và-người-góp-giọng): `PUT /api/artist/songs/{songId}`
- E16. [Đổi ảnh bìa](#e16-đổi-ảnh-bìa): `PUT /api/artist/songs/{songId}/cover`
- E17. [Đổi lịch phát hành](#e17-đổi-lịch-phát-hành): `PUT /api/artist/songs/{songId}/release`
- E18. [Ẩn bài](#e18-ẩn-bài): `PUT /api/artist/songs/{songId}/hide`
- E19. [Hiện lại bài](#e19-hiện-lại-bài): `PUT /api/artist/songs/{songId}/show`
- E20. [Xóa bài](#e20-xóa-bài): `DELETE /api/artist/songs/{songId}`
- E21. [Đổi video canvas](#e21-đổi-video-canvas): `PUT /api/artist/songs/{songId}/canvas`
- E22. [Gỡ video canvas](#e22-gỡ-video-canvas): `DELETE /api/artist/songs/{songId}/canvas`
- E23. [Lời bài hát của tôi (để sửa)](#e23-lời-bài-hát-của-tôi-để-sửa): `GET /api/artist/songs/{songId}/lyrics`
- E24. [Thêm hoặc sửa lời bài hát](#e24-thêm-hoặc-sửa-lời-bài-hát): `PUT /api/artist/songs/{songId}/lyrics`
- E25. [Xóa lời bài hát](#e25-xóa-lời-bài-hát): `DELETE /api/artist/songs/{songId}/lyrics`
- E26. [Admin: danh sách bài hát](#e26-admin-danh-sách-bài-hát): `GET /api/admin/songs`
- E27. [Admin: duyệt bài](#e27-admin-duyệt-bài): `PUT /api/admin/songs/{songId}/approve`
- E28. [Admin: từ chối bài](#e28-admin-từ-chối-bài): `PUT /api/admin/songs/{songId}/reject`
- E29. [Admin: gỡ bài đã duyệt](#e29-admin-gỡ-bài-đã-duyệt): `PUT /api/admin/songs/{songId}/remove`
- E30. [Bảng tra nhanh 29 API](#e30-bảng-tra-nhanh-29-api)

**[Phần W. Hướng dẫn cho bạn làm frontend web (React)](#phần-w--hướng-dẫn-cho-bạn-làm-frontend-web-react)**

- W1. [Bức tranh chung](#w1-bức-tranh-chung)
- W2. [Chuẩn bị](#w2-chuẩn-bị)
- W3. [File gọi API](#w3-file-gọi-api)
- W4. [Hàm tiện ích: src/utils/media.js](#w4-hàm-tiện-ích-srcutilsmediajs)
- W5. [Xử lý lỗi](#w5-xử-lý-lỗi)
- W6. [Từng màn hình](#w6-từng-màn-hình)
- W7. [Lỗi hay gặp khi làm web](#w7-lỗi-hay-gặp-khi-làm-web)
- W8. [Checklist trước khi bàn giao web](#w8-checklist-trước-khi-bàn-giao-web)

**[Phần M. Hướng dẫn cho bạn làm mobile app (React Native)](#phần-m--hướng-dẫn-cho-bạn-làm-mobile-app-react-native)**

- M1. [Mobile khác web ở đâu (với module Song)?](#m1-mobile-khác-web-ở-đâu-với-module-song)
- M2. [Chuẩn bị](#m2-chuẩn-bị)
- M3. [File gọi API: src/api/songApi.js](#m3-file-gọi-api-srcapisongapijs)
- M4. [Trình phát nhạc: src/player/PlayerContext.js](#m4-trình-phát-nhạc-srcplayerplayercontextjs)
- M5. [Video canvas: hiển thị và tải lên](#m5-video-canvas-hiển-thị-và-tải-lên)
- M6. [Lời bài hát chạy theo nhạc](#m6-lời-bài-hát-chạy-theo-nhạc)
- M7. [Danh sách dài: tự tải khi cuộn gần cuối](#m7-danh-sách-dài-tự-tải-khi-cuộn-gần-cuối)
- M8. [Đăng bài: chọn file nhạc, ảnh bìa, gửi có tiến trình](#m8-đăng-bài-chọn-file-nhạc-ảnh-bìa-gửi-có-tiến-trình)
- M9. [Lỗi hay gặp khi làm mobile](#m9-lỗi-hay-gặp-khi-làm-mobile)
- M10. [Checklist trước khi bàn giao app](#m10-checklist-trước-khi-bàn-giao-app)

**[Phần C. Đọc code từng file](#phần-c--đọc-code-từng-file-của-module-song)**

- C0. [Cách đọc phần này](#c0-cách-đọc-phần-này)
- C1. [enums/SongStatus.java](#c1-enumssongstatusjava)
- C2. [entity/Song.java — bảng songs](#c2-entitysongjava--bảng-songs)
- C3. [Genre và SongLyrics](#c3-genre-và-songlyrics)
- C4. [document/ListeningHistory.java — collection MongoDB](#c4-documentlisteninghistoryjava--collection-mongodb)
- C5. [repository/SongRepository.java — mọi truy vấn bài hát](#c5-repositorysongrepositoryjava--mọi-truy-vấn-bài-hát)
- C6. [Ba repository còn lại](#c6-ba-repository-còn-lại)
- C7. [DTO request — dữ liệu nhận vào](#c7-dto-request--dữ-liệu-nhận-vào)
- C8. [DTO response — dữ liệu trả ra](#c8-dto-response--dữ-liệu-trả-ra)
- C9. [mapper/SongMapper.java — Entity → DTO](#c9-mappersongmapperjava--entity--dto)
- C10. [service/FileStorageService.java — phần nhạc và video](#c10-servicefilestorageservicejava--phần-nhạc-và-video)
- C11. [service/SongService.java — chức năng của người nghe](#c11-servicesongservicejava--chức-năng-của-người-nghe)
- C12. [service/ListeningHistoryService.java — lịch sử nghe](#c12-servicelisteninghistoryservicejava--lịch-sử-nghe)
- C13. [service/ArtistSongService.java — nghệ sĩ quản lý bài](#c13-serviceartistsongservicejava--nghệ-sĩ-quản-lý-bài)
- C14. [service/AdminSongService.java — duyệt, từ chối, gỡ bài](#c14-serviceadminsongservicejava--duyệt-từ-chối-gỡ-bài)
- C15. [service/LyricsService.java — lời bài hát](#c15-servicelyricsservicejava--lời-bài-hát)
- C16. [client/RecommendClient.java — gọi sang service Python](#c16-clientrecommendclientjava--gọi-sang-service-python)
- C17. [service/RecommendationService.java — 3 kiểu gợi ý](#c17-servicerecommendationservicejava--3-kiểu-gợi-ý)
- C18. [SongController và GenreController — cửa ngõ của người nghe](#c18-songcontroller-và-genrecontroller--cửa-ngõ-của-người-nghe)
- C19. [controller/ArtistSongController.java — cửa ngõ của nghệ sĩ](#c19-controllerartistsongcontrollerjava--cửa-ngõ-của-nghệ-sĩ)
- C20. [controller/AdminSongController.java — cửa ngõ của Admin](#c20-controlleradminsongcontrollerjava--cửa-ngõ-của-admin)
- C21. [LyricsController, RecommendationController, ListeningHistoryController](#c21-lyricscontroller-recommendationcontroller-listeninghistorycontroller)
- C22. [Theo dấu: đăng bài → duyệt → nghe](#c22-theo-dấu-đăng-bài--duyệt--nghe)
- C23. [Ví dụ luyện tập: tự thêm 1 API mới](#c23-ví-dụ-luyện-tập-tự-thêm-1-api-mới)
- C24. [Bài tập tự kiểm tra (có đáp án)](#c24-bài-tập-tự-kiểm-tra-có-đáp-án)

**[Phần D. Frontend, cấu hình và phụ lục](#phần-d--frontend-cấu-hình-và-phụ-lục)**

- 23. [Tóm tắt cho frontend (web và mobile)](#23-tóm-tắt-cho-frontend-web-và-mobile)
- 24. [Cấu hình, môi trường và deploy](#24-cấu-hình-môi-trường-và-deploy)
- 25. [Giới hạn đã biết và hướng phát triển](#25-giới-hạn-đã-biết-và-hướng-phát-triển)
- 26. [Câu hỏi thường gặp](#26-câu-hỏi-thường-gặp)
- 27. [Phụ lục](#27-phụ-lục)

---

## 0. CÓ GÌ MỚI TRONG BẢN CẬP NHẬT NÀY

### 0.1. Bản 16/11/2026 (bản này)

Bản này viết lại cho cả người chưa biết gì về công nghệ và 2 bạn làm frontend, theo cùng khuôn với `docs/user.md`.

Code module Song không thay đổi. Mọi nội dung cũ đã được đối chiếu lại với code trên `main`.

Bốn phần mới:

| Phần mới | Dành cho | Nội dung |
|---|---|---|
| Phần N: Nhập môn | Người chưa từng học lập trình | Module Song trong 10 phút (không dùng thuật ngữ), 1 bài hát gồm những gì và cất ở đâu, nghe nhạc qua mạng diễn ra thế nào, SQL thực hành với dữ liệu bài hát, theo tính năng "Ghi nhận lượt nghe" xuyên qua 5 file code, tự bấm thử, từ điển "đời thường ↔ kỹ thuật" |
| Phần E: Từ điển API | Frontend web, mobile, tester | Mỗi API trong 29 API có 1 "thẻ" riêng: gửi gì, nhận gì, lỗi có thể gặp kèm đúng câu message, frontend nên làm gì với từng lỗi, server làm gì bên trong, lệnh `curl` để thử |
| Phần W: Hướng dẫn frontend web | Bạn làm web React | File gọi API viết sẵn đủ 29 hàm, trình phát nhạc dùng chung, lời bài hát chạy theo nhạc, canvas, đăng bài có thanh tiến trình, bảng nút theo trạng thái bài, trang duyệt bài, bảng dịch toàn bộ message lỗi sang tiếng Việt, lỗi hay gặp, checklist |
| Phần M: Hướng dẫn mobile app | Bạn làm React Native | Phát nhạc bằng `expo-audio` (kể cả khi tắt màn hình, điều khiển ở màn hình khóa), canvas bằng `expo-video`, chọn file nhạc và video, tải lên có tiến trình, lời bài hát chạy theo nhạc, danh sách tự tải khi cuộn |

Các thay đổi khác:

| Ở đâu | Thay đổi |
|---|---|
| Mục 4.1 (mới) | Đối chiếu 29 API với sơ đồ Use Case UC20 → UC36 của nhóm, và các chỗ sơ đồ Use Case, ERD khác với code hiện tại |
| Mục 23 | Rút gọn thành "tóm tắt cho frontend". Phần chi tiết chuyển sang Phần W và M |
| Mục 25 | Thêm 3 giới hạn liên quan web và mobile (dòng 20, 21, 22) |
| Mục 26 | Thêm câu hỏi thường gặp của frontend |
| Mục 27.6, 27.7 (mới) | Kiểu dữ liệu TypeScript của mọi response; bảng tra từ chức năng ra API, nghiệp vụ, code |
| Tên tài liệu liên quan | Đổi theo đúng tên file trong repo: `docs/user.md`, `docs/playlist.md`, `postman_test/song.md` |
| Cách trình bày | Sơ đồ vẽ bằng ký tự được thay bằng bảng và danh sách. Bớt chữ đậm và ký hiệu. Nhãn "mới" chỉ còn ở mục 0 này |

### 0.2. Bản 10/11/2026

Code không thay đổi, bản này bổ sung phần giải thích cho người chưa học Spring Boot:

| # | Bổ sung | Ở đâu |
|---|---|---|
| 1 | Phần A: kiến thức nền riêng cho module Song (quan hệ nhiều – nhiều, tải lười và N+1, JPQL, phân trang, `@Modifying`, khóa lạc quan, MongoDB, `@Async`, upload file, phát nhạc bằng Range, regex lời bài hát...) | A1 → A18 |
| 2 | Phần C: đọc code từng file của module Song | C0 → C24 |
| 3 | Theo dấu 1 bài hát từ lúc đăng → duyệt → tới giờ phát hành → người nghe bấm phát → lịch sử nghe | C22 |
| 4 | Bài luyện tập tự thêm API "Top bài nghe nhiều nhất" và 16 câu hỏi tự kiểm tra có đáp án | C23, C24 |
| 5 | Thử toàn bộ luồng Song trên máy cá nhân | 24.5 |

### 0.3. Bản 08/11/2026

| # | Thay đổi | Đọc ở mục |
|---|---|---|
| 1 | Thể loại nhạc: 25 thể loại có sẵn, đăng bài bắt buộc chọn 1 thể loại, không đổi được sau khi đăng, lọc bài theo thể loại | 13 |
| 2 | Canvas: video MP4 ngắn 7–10 giây chạy lặp phía sau trình phát | 14 |
| 3 | Lời bài hát: lời thường hoặc lời có mốc thời gian (chạy theo nhạc) | 15 |
| 4 | Gợi ý bài hát: hàng chờ phát tiếp, bài khác của cùng nghệ sĩ, bài theo thể loại (có service AI viết bằng Python) | 16 |
| 5 | `SongResponse` và `SongManageResponse` có thêm 3 trường: `canvasUrl`, `genreId`, `genreName` | 11, 13, 14 |
| 6 | Lịch sử nghe ghi chạy nền (`@Async`): API ghi lượt nghe trả kết quả ngay, không chờ MongoDB | 12.3 |
| 7 | 2 người cùng sửa 1 bài: người đến sau nhận 409 kèm message rõ ràng | 19.1, 22 |
| 8 | Quyền vào web (`accessStatus`): tài khoản phải được chủ dự án cho phép mới đăng nhập được | `docs/user.md` 7.3a |
| 9 | Liên kết với Playlist: bài bị ẩn / gỡ tự biến mất khỏi playlist | 7.7, 9.8 |
| 10 | Deploy tự động bằng GitHub Actions khi merge Pull Request vào `main` | 24.4 |

---

## 1. CÁCH ĐỌC TÀI LIỆU NÀY

### 1.1. Tài liệu gồm những phần nào?

| Phần | Trả lời câu hỏi | Ai cần đọc | Độ khó |
|---|---|---|---|
| N (N1 → N7) | "Module Song là gì? Bài hát cất ở đâu? Nghe nhạc qua mạng thế nào?" | Người chưa biết gì về công nghệ | Rất dễ |
| A (A1 → A18) | "JPQL, phân trang, MongoDB, `@Async`... là gì?" | Người chưa học Spring Boot (đọc Phần A của `docs/user.md` trước) | Trung bình |
| B (mục 2 → 22) | "Module Song làm gì, theo luật nào?" | Mọi người | Trung bình, không cần đọc code |
| E (E0 → E30) | "API này gửi gì, nhận gì, lỗi gì?" | Frontend web, mobile, tester | Tra cứu |
| W (W1 → W8) | "Làm web React cho module Song thế nào?" | Bạn làm web | Trung bình |
| M (M1 → M10) | "Làm app React Native cho module Song thế nào?" | Bạn làm mobile | Trung bình |
| C (C0 → C24) | "Code viết ra sao, từng dòng nghĩa là gì?" | Người đọc / sửa code backend | Khó nhất |
| D (mục 23 → 27) | "Cấu hình ra sao, có giới hạn gì, tra cứu nhanh" | Tra cứu khi cần | Tra cứu |

### 1.2. Bạn là ai? Đọc theo lộ trình nào?

| Bạn là | Đọc theo thứ tự | Có thể bỏ qua |
|---|---|---|
| Chưa biết gì về công nghệ, chỉ cần hiểu dự án (ví dụ để thuyết trình, viết báo cáo) | `docs/user.md` N1 → N3 → Phần N của tài liệu này → 2 → 8 → 9 → 10 → 11 → 13 → 14 → 15 → 16 | Phần A, C, E, W, M |
| Chưa biết gì, nhưng muốn đọc được code | Phần N của `docs/user.md` → Phần A của `docs/user.md` → Phần N → A1 → A18 → 2 → 22 → C0 → C24 → 24.5 (tự chạy) | Phần W, M |
| Bạn làm frontend web | N3 → 2 → 4 → 8 → E0 → cả Phần W → mở Phần E tra từng API khi làm từng màn hình | Phần C, mục 5, 6, 17, 19, 24 |
| Bạn làm frontend mobile | Như bạn làm web, nhưng đọc cả Phần M. Vẫn đọc W5 (bảng dịch lỗi) và W6 (luồng từng màn hình), vì 2 bên dùng chung | Phần C, mục 5, 6, 17, 19, 24 |
| Tester | 2 → 4 → 8 → 9 → 10 → 11 → 12 → 13 → 14 → 15 → 16 → 22 → Phần E → `postman_test/song.md` | Phần C (trừ C24), W, M |
| Backend sắp sửa code | Đọc hết, đặc biệt mục 5, 6, 7, 15, 16, 17, 18, 19 và Phần C | Không bỏ phần nào |

### 1.3. Ký hiệu dùng trong tài liệu

| Ký hiệu | Nghĩa |
|---|---|
| `chữ như thế này` | Tên trong code: class, method, cột database, tên trường JSON. Phải viết đúng từng chữ, đúng hoa thường |
| 400 `Song does not exist` | Server trả mã HTTP 400 kèm nội dung `{ "message": "Song does not exist" }` |
| "Người nghe" | Bất kỳ ai đã đăng nhập: `USER`, `ARTIST` hay `ADMIN` đều nghe nhạc được |
| "Đang phát hành" | Đã duyệt, đã tới giờ phát hành, nghệ sĩ hát chính còn hoạt động (mục 8.4) |
| `{songId}` trong đường dẫn | Chỗ trống, điền số thật vào. Ví dụ `/api/songs/{songId}` thành `/api/songs/40` |
| `docs/user.md` C20 | Mục C20 của tài liệu module User. Viết "C20" không kèm tên file là mục của tài liệu này |
| Khung có chữ "Cẩn thận" hoặc "Lưu ý" ở đầu | Chỗ dễ sai, đọc kỹ |

Base URL server: `http://157.66.100.87:8080`. Mọi API (trừ file `/uploads/**`) đều cần header `Authorization: Bearer <token>`.

### 1.4. Mẹo đọc

- Không cần nhớ hết. Đọc 1 lượt cho quen từ, gặp từ lạ thì tra N7, mục 3, Phần A.
- Đọc Phần C thì mở file thật trong IntelliJ bên cạnh (giữ `Ctrl` rồi bấm vào tên class / method để nhảy tới).
- Tự đi hết 1 vòng "đăng bài → duyệt → nghe" trên máy (24.5) là cách hiểu nhanh nhất: vừa làm vừa mở MySQL, Redis, MongoDB xem dữ liệu đổi.
- Bạn làm frontend: mỗi khi làm 1 màn hình, mở thẻ API tương ứng trong Phần E, xử lý đủ các dòng trong bảng "Lỗi riêng" của thẻ và các lỗi chung ở E0.5.

---

## PHẦN N — NHẬP MÔN MODULE SONG CHO NGƯỜI CHƯA BIẾT GÌ VỀ CÔNG NGHỆ

Phần này viết cho người chưa từng học lập trình. Đọc xong sẽ hiểu module Song làm gì, dữ liệu cất ở đâu, nghe 1 bài nhạc qua mạng diễn ra thế nào, và tự bấm thử được.

Những kiến thức chung cho mọi module đã có ở **Phần N của `docs/user.md`**, không nhắc lại ở đây:

| Muốn hiểu | Đọc ở `docs/user.md` |
|---|---|
| Máy tính nói chuyện với nhau qua mạng thế nào, frontend và backend là gì | N2 |
| Dữ liệu được cất ở đâu (MySQL, Redis) | N3 |
| SQL từ con số 0 | N4 |
| Java từ con số 0 | N5 |

Thời gian đọc từng mục:

| Mục | Nội dung | Thời gian đọc |
|---|---|---|
| N1 | Module Song trong 10 phút, không dùng thuật ngữ | 10 phút |
| N2 | Một bài hát gồm những gì, cất ở đâu | 10 phút |
| N3 | Nghe 1 bài nhạc qua mạng diễn ra thế nào | 5 phút |
| N4 | SQL thực hành với dữ liệu bài hát (có bài tập) | 20 phút |
| N5 | Theo tính năng "Ghi nhận lượt nghe" đi xuyên qua 5 file code | 15 phút |
| N6 | Tự bấm thử: đăng nhập, lấy danh sách bài, nghe 1 bài | 15 phút |
| N7 | Từ điển "đời thường ↔ kỹ thuật" của module Song | Tra cứu |

---

### N1. Module Song trong 10 phút

#### N1.1. Module Song làm gì?

Module Song lo mọi thứ về bài hát: nghệ sĩ đăng bài, quản trị viên duyệt bài, người nghe tìm và nghe bài, cùng các tiện ích đi kèm (thể loại, lời bài hát, video nền, gợi ý bài tiếp theo, lịch sử nghe).

Hãy tưởng tượng MySpotify là 1 hãng đĩa nhạc có cửa hàng nghe thử:

| Ngoài đời (hãng đĩa) | Trong MySpotify | Tên kỹ thuật |
|---|---|---|
| Ca sĩ gửi bản thu âm cho hãng | Nghệ sĩ bấm "Đăng bài", chọn file nhạc | Upload, trạng thái `PENDING` |
| Ban kiểm duyệt nghe thử rồi đồng ý | Quản trị viên duyệt bài | `APPROVED` |
| Ban kiểm duyệt trả bản thu về, kèm góp ý | Quản trị viên từ chối, ghi lý do | `REJECTED`, `rejectReason` |
| Hẹn ngày đĩa lên kệ | Nghệ sĩ đặt giờ phát hành | `releaseAt` |
| Đĩa đang bày trên kệ, khách nghe thử được | Bài đang phát hành, người nghe thấy | "Đã phát hành" (mục 8.4) |
| Ca sĩ tạm rút đĩa khỏi kệ | Nghệ sĩ ẩn bài | `HIDDEN` |
| Hãng thu hồi đĩa vi phạm | Quản trị viên gỡ bài | Gỡ bài (về `REJECTED`) |
| Kệ chia theo dòng nhạc: Ballad, Rock... | Thể loại | Genre |
| Tờ lời bài hát kẹp trong hộp đĩa | Lời bài hát, có thể chạy chữ theo nhạc | Lyrics, LRC |
| Màn hình nhỏ chiếu đoạn video ngắn lặp đi lặp lại cạnh kệ | Video nền 7–10 giây khi đang nghe | Canvas |
| Máy đếm số lần khách bấm nghe thử | Lượt nghe | `playCount` |
| Nhân viên gợi ý "nghe bài này rồi thì thử bài kia" | Gợi ý bài tiếp theo | Recommendation |
| Sổ ghi "khách này vừa nghe những đĩa nào" | Nghe gần đây | Listening history |

#### N1.2. Ai làm được gì?

| Ai | Làm được gì trong module Song |
|---|---|
| Người nghe (`USER`) | Xem danh sách, tìm kiếm, nghe bài, xem lời, xem trang nghệ sĩ, nhận gợi ý, xem "nghe gần đây" |
| Nghệ sĩ (`ARTIST`) | Mọi thứ của người nghe, cộng thêm: đăng bài, sửa tên bài, đổi ảnh bìa, đổi video nền, soạn lời, đặt lịch phát hành, ẩn / hiện, xóa bài của chính mình |
| Quản trị viên (`ADMIN`) | Mọi thứ của người nghe, cộng thêm: xem mọi bài ở mọi trạng thái, duyệt, từ chối, gỡ bài |
| Khách chưa đăng nhập | Không làm được gì: mọi chức năng của module Song đều cần đăng nhập |

Muốn thành nghệ sĩ thì người nghe phải gửi yêu cầu và được quản trị viên duyệt. Việc đó thuộc module User (`docs/user.md` mục 13).

#### N1.3. Hành trình của 1 bài hát

Câu chuyện bài "Chiều Mưa" của nghệ sĩ Mây Chiều, từ lúc đăng tới lúc có người nghe:

| Khi nào | Ai làm gì | Chuyện gì xảy ra |
|---|---|---|
| 20/12, 9:15 | Mây Chiều đăng bài "Chiều Mưa": chọn file nhạc, ảnh bìa, thể loại Ballad, thêm nghệ sĩ Gió Sớm góp giọng, hẹn phát hành 20:00 ngày 24/12 | Bài ở trạng thái "Chờ duyệt". Người nghe chưa thấy |
| 20/12, 10:00 | Mây Chiều soạn lời bài hát có mốc thời gian, tải lên video nền 8 giây | Bài vẫn chờ duyệt |
| 21/12, 8:00 | Quản trị viên nghe thử rồi bấm "Duyệt" | Bài ở trạng thái "Đã duyệt" nhưng chưa tới giờ, người nghe vẫn chưa thấy |
| 24/12, 20:00 | (Không ai làm gì) | Tới giờ hẹn, bài tự xuất hiện với người nghe |
| 24/12, 20:05 | Lan bấm nghe "Chiều Mưa" | Nhạc phát, lời chạy theo nhạc, video nền chạy phía sau. Lượt nghe tăng 1. Bài vào mục "Nghe gần đây" của Lan |
| 24/12, 20:08 | Bài sắp hết | App xin gợi ý và tự phát bài tiếp theo của Mây Chiều |
| 2/1 | Mây Chiều bấm "Ẩn" | Bài biến mất với người nghe, lượt nghe giữ nguyên |
| 3/1 | Mây Chiều bấm "Hiện" | Bài xuất hiện lại như cũ |

#### N1.4. 29 chức năng, chia 3 nhóm

| Nhóm | Số chức năng | Các chức năng |
|---|---|---|
| Người nghe | 11 | Xem danh sách (lọc theo thể loại) · Tìm kiếm · Xem chi tiết · Ghi nhận lượt nghe · Trang nghệ sĩ · Danh sách thể loại · Nghe gần đây · Xem lời · Gợi ý phát tiếp · Bài khác của cùng nghệ sĩ · Gợi ý theo thể loại |
| Nghệ sĩ | 14 | Đăng bài · Bài của tôi · Tìm nghệ sĩ để thêm góp giọng · Sửa tên và người góp giọng · Đổi ảnh bìa · Đổi lịch phát hành · Ẩn · Hiện · Xóa · Đổi video nền · Gỡ video nền · Xem lời để sửa · Lưu lời · Xóa lời |
| Quản trị viên | 4 | Xem mọi bài · Duyệt · Từ chối · Gỡ bài đã duyệt |

Mỗi chức năng là 1 API. Chi tiết từng API: Phần E (thẻ E1 → E29).

#### N1.5. Những việc module Song không làm

| Việc | Ai làm |
|---|---|
| Đăng ký, đăng nhập, xin làm nghệ sĩ, khóa tài khoản | Module User (`docs/user.md`) |
| Tạo playlist, thêm bài vào playlist | Module Playlist (`docs/playlist.md`) |
| Phát ra tiếng nhạc | Trình phát của frontend (thẻ `<audio>` trên web, thư viện phát nhạc trên điện thoại). Backend chỉ đưa file |
| Tính gợi ý theo thể loại bằng AI | 1 chương trình riêng viết bằng Python (mục 16.5). Backend chỉ hỏi chương trình đó |
| Vẽ giao diện | 2 bạn frontend (Phần W, Phần M) |

---

### N2. Một bài hát gồm những gì? Cất ở đâu?

#### N2.1. Các phần của 1 bài hát

1 bài hát không nằm gọn ở 1 chỗ. Mỗi phần được cất ở nơi hợp với nó nhất:

| Phần | Ví dụ | Cất ở đâu | Vì sao |
|---|---|---|---|
| Thông tin chữ: tên, nghệ sĩ, trạng thái, giờ phát hành, lượt nghe | "Chiều Mưa", `APPROVED`, 1520 lượt | MySQL, bảng `songs` | Cần tìm kiếm, lọc, sắp xếp nhanh |
| Danh sách người góp giọng | Gió Sớm | MySQL, bảng `song_featured_artists` | 1 bài có nhiều người, 1 người góp giọng nhiều bài |
| Thể loại | Ballad | MySQL, bảng `genres` (bài chỉ ghi số `genre_id`) | 25 thể loại dùng chung cho mọi bài |
| Lời bài hát | `[00:12.50] Chiều nay mưa rơi bên hiên` | MySQL, bảng `song_lyrics` | Chữ dài, không cần tìm kiếm |
| File nhạc, ảnh bìa, video nền | `7b1e....mp3`, `a90f....jpg`, `5d1e....mp4` | Ổ đĩa của máy chủ, thư mục `uploads/songs/` | File nặng (vài MB đến 100MB), database chỉ ghi đường dẫn |
| Lịch sử nghe | "Lan nghe bài 40 lúc 20:05" | MongoDB, collection `listening_history` | Rất nhiều dòng, chỉ thêm vào và đọc ra, tự xóa sau 90 ngày |
| Dấu "vừa nghe" để chống đếm trùng | `play:40:lan@gmail.com` | Redis, tự biến mất sau 30 giây | Chỉ cần nhớ tạm |

**MongoDB** là 1 loại database khác MySQL: thay vì bảng có cột cố định, nó cất từng "tài liệu" (document) dạng JSON. Hợp với dữ liệu ghi rất nhiều như lịch sử nghe. Giải thích kỹ hơn: mục A9.

#### N2.2. Năm trạng thái của 1 bài hát

| Trạng thái | Nghĩa đời thường | Người nghe thấy không? |
|---|---|---|
| `PENDING` | Chờ duyệt | Không |
| `APPROVED` | Đã duyệt | Có, khi đã tới giờ phát hành |
| `REJECTED` | Bị từ chối, hoặc bị gỡ vì vi phạm. Có kèm lý do | Không |
| `HIDDEN` | Nghệ sĩ tự ẩn | Không |
| `DELETED` | Nghệ sĩ đã xóa (không khôi phục được) | Không |

Bài chuyển trạng thái thế nào: mục 8.

#### N2.3. Khi nào người nghe thấy 1 bài?

Phải đủ cả 3 điều kiện. Thiếu 1 là bài biến mất khỏi mọi nơi: danh sách, tìm kiếm, gợi ý, lịch sử, playlist của người khác.

1. Bài đã được duyệt (`APPROVED`).
2. Đã tới giờ phát hành (`releaseAt`).
3. Nghệ sĩ hát chính vẫn đang hoạt động (không bị khóa, không tự vô hiệu hóa, không xóa tài khoản, vẫn là nghệ sĩ).

Điều kiện 3 có nghĩa: quản trị viên khóa 1 nghệ sĩ thì toàn bộ bài của người đó biến mất ngay. Mở khóa thì tất cả hiện lại. Dữ liệu không mất gì.

---

### N3. Nghe 1 bài nhạc qua mạng diễn ra thế nào?

Khi Lan bấm nút phát bài "Chiều Mưa", app làm 2 việc cùng lúc:

| Việc | App gửi gì | Máy chủ làm gì |
|---|---|---|
| (a) Lấy tiếng nhạc | Trình phát xin file `http://157.66.100.87:8080/uploads/songs/audio/7b1e....mp3` | Gửi file. Không cần token |
| (b) Báo "đã nghe" | `POST /api/songs/40/play` kèm token | Cộng 1 lượt nghe, ghi vào "Nghe gần đây" |

Việc (a) diễn ra như sau:

1. Trình phát không tải hết file rồi mới phát. Nó xin từng đoạn: "cho tôi đoạn đầu của file".
2. Máy chủ gửi đúng đoạn đó (mã trạng thái 206, nghĩa là "1 phần nội dung").
3. Trình phát vừa phát đoạn đã có, vừa xin đoạn tiếp theo.
4. Lan kéo thanh thời gian tới phút thứ 3: trình phát xin thẳng đoạn ở phút thứ 3, không cần tải đoạn giữa. Nhờ vậy tua được ngay.

Việc (b) có 2 điểm hay:

- Lan bấm nghe lại bài đó trong vòng 30 giây thì lượt nghe không tăng thêm. Máy chủ nhớ "Lan vừa nghe bài 40" trong 30 giây (Redis). Bấm liên tục để tăng lượt nghe ảo là vô ích.
- Việc ghi "Nghe gần đây" chạy nền: máy chủ trả lời app ngay, việc ghi vào MongoDB làm sau, mất chưa tới 1 giây. Lan không phải chờ.

---

### N4. SQL thực hành với dữ liệu bài hát

Mục này giả sử bạn đã đọc `docs/user.md` N4 (SQL từ con số 0): biết `SELECT`, `WHERE`, `ORDER BY`, `LIMIT`, `COUNT`, `GROUP BY`, `JOIN`.

> **Cẩn thận:** Chỉ chạy các câu dưới trên database ở máy của bạn (`docs/user.md` mục 21.7). Database trên máy chủ thật chứa dữ liệu thật của mọi người. Các câu ở mục này chỉ đọc (`SELECT`), không sửa gì.

#### N4.1. Các bảng của module Song

| Bảng | 1 dòng là | Cột quan trọng |
|---|---|---|
| `songs` | 1 bài hát | `id`, `artist_id`, `genre_id`, `title`, `audio_url`, `status`, `release_at`, `play_count` |
| `song_featured_artists` | 1 cặp "bài – người góp giọng" | `song_id`, `artist_id` |
| `genres` | 1 thể loại | `id`, `name` |
| `song_lyrics` | Lời của 1 bài (mỗi bài tối đa 1 dòng) | `song_id`, `content`, `updated_at` |
| `users` (của module User) | 1 tài khoản, nghệ sĩ cũng nằm ở đây | `id`, `artist_name`, `role`, `account_status` |

Đủ các cột và ý nghĩa: mục 7.

#### N4.2. 8 câu SQL hữu ích

**Câu 1.** 10 bài đăng gần nhất, ở mọi trạng thái:

```sql
SELECT id, title, status, release_at, created_at
FROM songs
ORDER BY created_at DESC
LIMIT 10;
```

**Câu 2.** Các bài đang chờ duyệt (giống trang "Chờ duyệt" của quản trị viên):

```sql
SELECT id, title, artist_id, created_at
FROM songs
WHERE status = 'PENDING'
ORDER BY created_at DESC;
```

**Câu 3.** Các bài đang phát hành, kèm nghệ danh (đúng 3 điều kiện ở N2.3):

```sql
SELECT s.id, s.title, u.artist_name, s.release_at
FROM songs s
JOIN users u ON u.id = s.artist_id
WHERE s.status = 'APPROVED'
  AND s.release_at <= NOW()
  AND u.account_status = 'ACTIVE'
  AND u.role = 'ARTIST'
ORDER BY s.release_at DESC;
```

Đọc: "Lấy mã, tên bài, nghệ danh, giờ phát hành, từ bảng bài hát nối với bảng tài khoản theo nghệ sĩ hát chính, chỉ những bài đã duyệt, đã tới giờ, nghệ sĩ còn hoạt động, mới phát hành trước". `s` và `u` là tên gọi tắt của 2 bảng.

**Câu 4.** 5 bài nhiều lượt nghe nhất:

```sql
SELECT id, title, play_count
FROM songs
WHERE status = 'APPROVED'
ORDER BY play_count DESC
LIMIT 5;
```

**Câu 5.** Mỗi trạng thái có bao nhiêu bài:

```sql
SELECT status, COUNT(*) AS so_bai
FROM songs
GROUP BY status;
```

**Câu 6.** Mỗi thể loại có bao nhiêu bài (kể cả thể loại chưa có bài nào):

```sql
SELECT g.name, COUNT(s.id) AS so_bai
FROM genres g
LEFT JOIN songs s ON s.genre_id = g.id
GROUP BY g.id, g.name
ORDER BY so_bai DESC;
```

`LEFT JOIN` giữ lại cả thể loại không có bài nào (đếm ra 0). `JOIN` thường sẽ bỏ mất các thể loại đó.

**Câu 7.** Bài số 40 có những ai góp giọng:

```sql
SELECT u.id, u.artist_name
FROM song_featured_artists f
JOIN users u ON u.id = f.artist_id
WHERE f.song_id = 40;
```

**Câu 8.** Lời của bài số 40:

```sql
SELECT content, updated_at
FROM song_lyrics
WHERE song_id = 40;
```

Không ra dòng nào nghĩa là bài chưa có lời.

#### N4.3. Bài tập (có đáp án)

1. Viết câu lấy tên và trạng thái mọi bài của nghệ sĩ có id 3.
2. Viết câu đếm xem nghệ sĩ có id 3 có bao nhiêu bài đang bị từ chối.
3. Viết câu lấy các bài đã duyệt nhưng chưa tới giờ phát hành (đã lên lịch).
4. Câu 3 ở N4.2 có `u.role = 'ARTIST'`. Bỏ điều kiện này đi thì sai ở trường hợp nào?
5. Vì sao `songs` không có cột lưu tên thể loại mà chỉ có `genre_id`?

**Đáp án**

1. Câu 1:

   ```sql
   SELECT title, status FROM songs WHERE artist_id = 3;
   ```

2. Câu 2:

   ```sql
   SELECT COUNT(*) FROM songs WHERE artist_id = 3 AND status = 'REJECTED';
   ```

3. Câu 3:

   ```sql
   SELECT id, title, release_at FROM songs
   WHERE status = 'APPROVED' AND release_at > NOW();
   ```

4. Khi quản trị viên đổi 1 nghệ sĩ về người nghe thường (`USER`) hoặc thành `ADMIN`: tài khoản vẫn `ACTIVE` nhưng không còn là nghệ sĩ. Thiếu điều kiện này thì bài của người đó vẫn hiện, sai luật (mục 8.4).
5. Để tên thể loại chỉ nằm ở 1 chỗ. Muốn đổi "Ballad" thành "Ballad Việt" chỉ cần sửa 1 dòng trong `genres`, mọi bài tự đổi theo. Nếu mỗi bài tự ghi tên thì phải sửa hàng nghìn dòng và dễ sai chính tả mỗi dòng 1 kiểu.

---

### N5. Theo tính năng "Ghi nhận lượt nghe" đi xuyên qua 5 file code

Mục này giả sử bạn đã đọc `docs/user.md` N5 (Java từ con số 0) và N6 (theo tính năng "Quên mật khẩu").

Khi Lan bắt đầu nghe bài 40, app gửi `POST /api/songs/40/play` kèm token. Yêu cầu đi lần lượt qua:

| Thứ tự | File | Ví như | Làm gì |
|---|---|---|---|
| 1 | `controller/SongController.java` | Lễ tân | Nhận yêu cầu, lấy số 40 và email của người gọi, chuyển cho người xử lý |
| 2 | `service/SongService.java` | Người xử lý | Kiểm tra bài, hỏi Redis "vừa nghe chưa?", quyết định có tính lượt nghe không |
| 3 | `repository/SongRepository.java` | Thủ kho MySQL | Cộng 1 vào cột `play_count` |
| 4 | `service/ListeningHistoryService.java` | Người ghi sổ (làm việc ở phòng bên) | Ghi "Lan nghe bài 40 lúc ..." ở luồng riêng |
| 5 | `repository/ListeningHistoryRepository.java` | Thủ kho MongoDB | Cất dòng lịch sử vào MongoDB |

#### File 1: `controller/SongController.java`, lễ tân

```java
@PostMapping("/{songId}/play")
public ResponseEntity<Map<String, String>> play(Authentication authentication,
                                                @PathVariable Long songId) {
    songService.play(songId, authentication.getName());
    return ResponseEntity.ok(Map.of("message", "Play recorded"));
}
```

| Dòng | Nghĩa |
|---|---|
| `@PostMapping("/{songId}/play")` | "Tôi nhận các yêu cầu `POST` tới đường dẫn `/api/songs/<số>/play`" (phần `/api/songs` ghi ở đầu class) |
| `Authentication authentication` | Thông tin người đang gọi, do bộ kiểm tra token điền sẵn. `authentication.getName()` là email của người đó |
| `@PathVariable Long songId` | Lấy số trên đường dẫn (40) cất vào biến `songId` |
| `songService.play(...)` | Nhờ người xử lý làm việc chính |
| `ResponseEntity.ok(Map.of("message", "Play recorded"))` | Trả lời mã 200, nội dung `{ "message": "Play recorded" }` |

#### File 2: `service/SongService.java`, người xử lý

```java
public void play(Long songId, String email) {
    getPublishedSong(songId);
    boolean shouldCount;
    try {
        Boolean firstTime = redisTemplate.opsForValue()
                .setIfAbsent("play:" + songId + ":" + email, "1", PLAY_COOLDOWN);
        shouldCount = Boolean.TRUE.equals(firstTime);
    } catch (Exception e) {
        shouldCount = true;
    }
    if(shouldCount) {
        songRepository.incrementPlayCount(songId);
        userRepository.findByEmail(email)
                .ifPresent(user -> listeningHistoryService.record(user.getId(), songId));
    }
}
```

Đọc thành tiếng Việt:

1. `getPublishedSong(songId)`: tìm bài 40 trong các bài đang phát hành. Không thấy thì báo lỗi `Song does not exist`, dừng luôn.
2. `setIfAbsent(...)`: nói với Redis "ghi khóa `play:40:lan@gmail.com` chỉ khi chưa có, giữ trong `PLAY_COOLDOWN` (30 giây)". Ghi được nghĩa là Lan chưa nghe bài này trong 30 giây qua: `firstTime` là `true`.
3. `Boolean.TRUE.equals(firstTime)`: so an toàn, kể cả khi `firstTime` là `null`.
4. `catch (Exception e)`: Redis bị lỗi thì vẫn tính lượt nghe. Ưu tiên không làm hỏng việc nghe nhạc.
5. `if(shouldCount)`: được tính thì nhờ thủ kho cộng 1 lượt nghe, rồi tìm id của Lan và nhờ người ghi sổ ghi lịch sử.
6. Hàm không trả về gì (`void`). Lễ tân luôn trả "Play recorded", dù lượt này có được tính hay không.

#### File 3: `repository/SongRepository.java`, thủ kho MySQL

```java
@Modifying
@Transactional
@Query("UPDATE Song s SET s.playCount = s.playCount + 1 WHERE s.id = :songId")
int incrementPlayCount(@Param("songId") Long songId);
```

Câu lệnh tự viết: "cộng 1 vào lượt nghe của bài có id bằng `songId`". Cộng ngay trong database chứ không đọc lên rồi mới cộng, nên 2 người nghe cùng lúc vẫn được tính đủ 2 lượt (mục A6).

#### File 4: `service/ListeningHistoryService.java`, người ghi sổ

```java
@Async
public void record(Long userId, Long songId) {
    try {
        historyRepository.save(new ListeningHistory(userId, songId, LocalDateTime.now()));
    } catch (Exception e) {
        log.warn("Could not save listening history (user {}, song {}): {}",
                userId, songId, e.getMessage());
    }
}
```

| Dòng | Nghĩa |
|---|---|
| `@Async` | "Làm việc này ở 1 luồng riêng". Người xử lý giao việc xong là đi tiếp ngay, không đứng chờ (mục A10) |
| `new ListeningHistory(userId, songId, LocalDateTime.now())` | Tạo 1 dòng sổ: ai, bài nào, lúc nào |
| `historyRepository.save(...)` | Nhờ thủ kho MongoDB cất dòng đó |
| `catch` ... `log.warn(...)` | MongoDB lỗi thì chỉ ghi 1 dòng cảnh báo vào nhật ký máy chủ. Người nghe không thấy lỗi gì |

#### File 5: `repository/ListeningHistoryRepository.java`, thủ kho MongoDB

```java
public interface ListeningHistoryRepository extends MongoRepository<ListeningHistory, String> {
    List<ListeningHistory> findTop100ByUserIdOrderByPlayedAtDesc(Long userId);
}
```

Không có dòng code nào viết cách lưu: `MongoRepository` có sẵn hàm `save`. Hàm `findTop100By...` dùng khi đọc "Nghe gần đây" (E7): Spring đọc tên hàm rồi tự hiểu "lấy 100 dòng mới nhất của người dùng này".

**Quy luật rút ra:** tính năng nào cũng đi theo đúng đường lễ tân (Controller) → người xử lý (Service) → thủ kho (Repository). Muốn tìm luật nghiệp vụ, mở Service. Giải thích kỹ từng file: Phần C (C11, C12, C18).

---

### N6. Tự bấm thử: đăng nhập, lấy danh sách bài, nghe 1 bài

Trang Swagger (`http://157.66.100.87:8080/swagger-ui.html`) không thử được module Song, vì Swagger của dự án chưa có chỗ dán token mà mọi API của module Song đều cần token. Dùng Postman (cách cài và các bước cơ bản: `docs/user.md` N7.2).

1. **Đăng nhập.** Method `POST`, địa chỉ `http://157.66.100.87:8080/api/auth/login`, tab Body → raw → JSON:
   ```json
   { "email": "<email của bạn>", "password": "<mật khẩu>" }
   ```
   Bấm Send, copy chuỗi `token` trong kết quả.
2. **Dán token.** Ở mọi request tiếp theo: tab Authorization → Auth Type chọn Bearer Token → dán token.
3. **Lấy danh sách bài.** Method `GET`, địa chỉ `http://157.66.100.87:8080/api/songs?page=0&size=5`. Bấm Send. Kết quả có `content` là danh sách bài.
4. **Nghe thử.** Copy `audioUrl` của 1 bài (ví dụ `/uploads/songs/audio/7b1e....mp3`). Mở trình duyệt, gõ `http://157.66.100.87:8080` rồi dán đường dẫn đó vào sau. Trình duyệt tự phát nhạc, tua được. Không cần token.
5. **Ghi lượt nghe.** Method `POST`, địa chỉ `http://157.66.100.87:8080/api/songs/<id của bài>/play`. Bấm Send 2 lần liên tiếp: cả 2 lần đều trả `Play recorded`, nhưng gọi lại bước 3 sẽ thấy `playCount` chỉ tăng 1 (lần thứ 2 nằm trong 30 giây).
6. **Xem "Nghe gần đây".** Method `GET`, địa chỉ `http://157.66.100.87:8080/api/users/me/history`. Bài vừa nghe đứng đầu.
7. **Xem lời.** Method `GET`, địa chỉ `http://157.66.100.87:8080/api/songs/<id>/lyrics`. Chưa có lời thì `lines` là `[]`.

Kịch bản test đầy đủ cho mọi API của module Song: `postman_test/song.md`. Thẻ từng API kèm mọi lỗi: Phần E.

> **Cẩn thận:** Đây là máy chủ thật. Đừng bấm Send hàng trăm lần liên tục: bạn sẽ bị chặn tạm (lỗi 429) và làm phiền người khác. Không đăng bài thử lên máy chủ thật nếu chưa hỏi chủ dự án: thử đăng bài trên máy của bạn (mục 24.5).

---

### N7. Từ điển "đời thường ↔ kỹ thuật" của module Song

| Từ kỹ thuật | Nghĩa đời thường |
|---|---|
| Upload | Tải file từ máy mình lên máy chủ |
| form-data (multipart) | Cách gửi kèm file, giống 1 bì thư có nhiều ngăn: ngăn chữ (tên bài) và ngăn file (file nhạc) |
| `audioUrl`, `coverUrl`, `canvasUrl` | Địa chỉ của file nhạc, ảnh bìa, video nền trên máy chủ |
| `PENDING`, `APPROVED`, `REJECTED`, `HIDDEN`, `DELETED` | Chờ duyệt, đã duyệt, bị từ chối, đã ẩn, đã xóa |
| `releaseAt` | Giờ phát hành |
| Đã phát hành (released) | Đã duyệt và đã tới giờ phát hành và nghệ sĩ còn hoạt động |
| Feat, featured artist | Nghệ sĩ góp giọng |
| Genre | Thể loại nhạc |
| Canvas | Video ngắn 7–10 giây chạy lặp lại phía sau khi nghe bài |
| Lyrics, LRC | Lời bài hát. LRC là cách viết lời có mốc thời gian, ví dụ `[00:12.50] Câu hát` |
| Synced | Lời có mốc thời gian, chạy chữ theo nhạc được |
| `playCount` | Số lượt nghe |
| Listening history | Lịch sử nghe, mục "Nghe gần đây" |
| Recommendation | Gợi ý bài nên nghe tiếp |
| Pagination, `PageResponse` | Chia danh sách dài thành nhiều trang, mỗi lần chỉ lấy 1 trang |
| Range request, mã 206 | Trình phát xin từng đoạn file, nhờ vậy vừa tải vừa phát và tua được |
| Xóa mềm (soft delete) | Chỉ đánh dấu "đã xóa", dòng dữ liệu vẫn còn trong database |
| MongoDB | Loại database cất dữ liệu dạng tài liệu JSON, dùng cho lịch sử nghe |
| `@Async` | Giao việc cho luồng khác làm, không đứng chờ |
| Optimistic locking, `version` | Cách phát hiện 2 người sửa cùng 1 bài cùng lúc, để người đến sau không ghi đè mất thay đổi của người đến trước |
| Service AI Python | Chương trình riêng tính gợi ý theo thể loại |

Từ điển chung (token, API, JSON, database...): `docs/user.md` N8.

---

## PHẦN A — KIẾN THỨC NỀN RIÊNG CHO MODULE SONG

Module Song dùng mọi kiến thức nền của module User (HTTP, JSON, bean, các tầng, JPA cơ bản, Redis, Spring Security, JWT...) và thêm khá nhiều thứ mới: quan hệ nhiều – nhiều giữa các bảng, câu truy vấn tự viết, phân trang, khóa lạc quan, MongoDB, chạy nền, upload file, phát nhạc, gọi sang 1 service khác...

- Kiến thức chung: đọc **Phần A của `docs/user.md`** (A1 → A16) trước.
- Phần A ở đây chỉ giải thích những gì module Song dùng thêm. Mỗi mục đều lấy ví dụ từ code thật của module.
- Chưa từng học lập trình: đọc Phần N của `docs/user.md` và Phần N của tài liệu này trước.

---

### A1. Cần biết gì trước khi đọc tiếp?

Tự kiểm tra nhanh. Câu nào chưa trả lời được thì đọc lại mục tương ứng trong `docs/user.md`:

| Câu hỏi | Đọc lại |
|---|---|
| `GET` khác `POST`, `PUT`, `DELETE` thế nào? Mã 400, 401, 403, 404 nghĩa là gì? | A2 |
| JSON viết thế nào? form-data dùng khi nào? | A3 |
| Bean là gì? Vì sao không thấy ai `new SongService(...)`? | A7 |
| Controller, Service, Repository, Entity, DTO, Mapper làm việc gì? | A8 |
| `@Entity`, `@Column`, `findByEmail` sinh SQL thế nào? `save()` lúc nào `INSERT`, lúc nào `UPDATE`? | A9 |
| `@Transactional` để làm gì? | A9.7 |
| Redis là gì, `INCR` / `TTL` dùng ra sao? | A10 |
| `@Valid`, `@NotBlank`, `@Size` hoạt động thế nào? | A11 |
| Lỗi được biến thành JSON `{"message": ...}` ở đâu? | A12 |
| `@PreAuthorize("hasRole('ARTIST')")` nghĩa là gì? `authentication.getName()` trả về gì? | A13 |

---

### A2. Quan hệ giữa các bảng: một – một, nhiều – một, nhiều – nhiều

Module User chỉ có 1 quan hệ (OTP thuộc về user). Module Song có đủ 3 loại:

| Loại | Ví dụ đời thường | Trong module Song | Nhãn JPA |
|---|---|---|---|
| Nhiều – một | Nhiều học sinh thuộc 1 lớp | Nhiều bài hát thuộc 1 nghệ sĩ chính; nhiều bài hát thuộc 1 thể loại | `@ManyToOne` |
| Một – một | 1 người có 1 căn cước | 1 bài hát có tối đa 1 bản lời | `@OneToOne` |
| Nhiều – nhiều | 1 học sinh học nhiều môn, 1 môn có nhiều học sinh | 1 bài có nhiều nghệ sĩ feat, 1 nghệ sĩ được feat trong nhiều bài | `@ManyToMany` |

#### A2.1. Nhiều – một: chỉ cần 1 cột khóa ngoại

```java
@ManyToOne(fetch = FetchType.LAZY)
@JoinColumn(name = "artist_id", nullable = false)
private User artist;
```

Bảng `songs` có cột `artist_id` chứa id của nghệ sĩ. Trong Java là cả object `User`, trong database chỉ là 1 con số.

#### A2.2. Nhiều – nhiều: cần 1 bảng trung gian

1 cột không chứa được nhiều id. Nên phải có bảng thứ 3, mỗi dòng là 1 cặp (bài, nghệ sĩ feat):

```java
@ManyToMany(fetch = FetchType.LAZY)
@JoinTable(
        name = "song_featured_artists",                         // tên bảng trung gian
        joinColumns = @JoinColumn(name = "song_id"),            // cột trỏ về bảng songs
        inverseJoinColumns = @JoinColumn(name = "artist_id")    // cột trỏ về bảng users
)
private Set<User> featuredArtists = new HashSet<>();
```

Bài "Hẹn Hò" (id 12) của nghệ sĩ A, feat B (id 5) và C (id 9):

Bảng `songs`:

| `id` | `title` | `artist_id` |
|---|---|---|
| 12 | Hẹn Hò | 3 (nghệ sĩ A) |

Bảng trung gian `song_featured_artists` (mỗi dòng nối 1 bài với 1 người feat):

| `song_id` | `artist_id` | Trỏ tới `users` |
|---|---|---|
| 12 | 5 | Nghệ sĩ B |
| 12 | 9 | Nghệ sĩ C |

Bảng `users`:

| `id` | `artist_name` |
|---|---|
| 5 | B |
| 9 | C |

- Bạn không cần tự `INSERT` vào bảng trung gian. Gán `song.setFeaturedArtists(tậpNghệSĩ)` rồi `save(song)`, Hibernate tự thêm / xóa các dòng cho khớp.
- Dùng `Set` (tập hợp, không cho trùng) thay vì `List`: 1 nghệ sĩ không thể được feat 2 lần trong cùng 1 bài.

#### A2.3. Một – một

```java
@OneToOne(fetch = FetchType.LAZY)
@JoinColumn(name = "song_id", nullable = false, unique = true)
private Song song;                         // trong SongLyrics
```

Giống nhiều – một, nhưng cột `song_id` có thêm `unique = true` → mỗi bài chỉ có đúng 1 dòng lời.

---

### A3. Tải lười (LAZY), "giữ phiên tới hết request" và vấn đề N+1

#### A3.1. LAZY là gì?

Mọi quan hệ trong module Song đều để `fetch = FetchType.LAZY` (tải lười). Đọc 1 bài hát lên thì Hibernate chỉ đọc bảng `songs`. Nghệ sĩ, thể loại, danh sách feat chưa được đọc. Thay vào đó Hibernate đặt 1 "người giữ chỗ" (proxy). Khi code chạm vào lần đầu, ví dụ `song.getArtist().getArtistName()`, người giữ chỗ mới chạy thêm 1 câu SQL lấy dữ liệu thật.

Lợi ích: chỉ đọc những gì thật sự dùng. Có những API chỉ cần tên bài, không cần nghệ sĩ.

#### A3.2. "Giữ phiên tới hết request" (Open Session In View)

Câu SQL "lấy thêm" chỉ chạy được khi phiên làm việc với database còn mở. `SongMapper` (chạy trong Controller, sau khi Service đã xong) vẫn gọi được `song.getArtist()` là nhờ Spring Boot mặc định bật `spring.jpa.open-in-view=true`: giữ phiên mở suốt cả request. Lúc khởi động, log có 1 dòng `WARN` nhắc về chế độ này; đó là bình thường.

Nếu ai đó tắt chế độ này (`spring.jpa.open-in-view=false`), mọi chỗ mapper đọc nghệ sĩ / thể loại / feat sẽ lỗi `LazyInitializationException` → phải sửa lại cách truy vấn trước.

#### A3.3. Vấn đề N+1

Trang danh sách 20 bài:

```text
1 câu:   SELECT ... FROM songs ... LIMIT 20                    ← lấy 20 bài
+ N câu: với mỗi bài, mapper đọc nghệ sĩ, thể loại, danh sách feat → thêm vài câu SQL
```

Tổng cộng "1 + N" câu (N = số bài). Hibernate có nhớ tạm trong 1 request, nên nghệ sĩ hay thể loại lặp lại không bị đọc lại, nhưng số câu SQL vẫn tăng theo kích thước trang. Với quy mô dự án học tập thì chấp nhận được; cách cải thiện (`JOIN FETCH`, `@EntityGraph`) ghi ở mục 25.

---

### A4. JPQL: tự viết câu truy vấn bằng `@Query`

Tên method kiểu `findByEmail` (A9.5 của User) chỉ đủ cho điều kiện đơn giản. Điều kiện "bài đã phát hành" gồm 4 điều kiện, ghép cả bảng `users` → phải tự viết.

#### A4.1. JPQL khác SQL thế nào?

JPQL (Java Persistence Query Language) trông giống SQL, nhưng viết bằng tên class và tên field Java, không phải tên bảng và tên cột:

| | SQL (MySQL hiểu) | JPQL (Hibernate hiểu, rồi tự dịch sang SQL) |
|---|---|---|
| Bảng / class | `songs` | `Song` |
| Cột / field | `release_at` | `releaseAt` |
| Đi sang bảng khác | `JOIN users u ON u.id = s.artist_id` rồi `u.account_status` | Viết thẳng `s.artist.accountStatus` |
| Enum | `'APPROVED'` | Tên đầy đủ: `com.winhmm.myspotify.enums.SongStatus.APPROVED` |

```java
@Query("SELECT s FROM Song s WHERE " + PUBLISHED_CONDITION)
Page<Song> findPublished(@Param("now") LocalDateTime now, Pageable pageable);
```

- `SELECT s FROM Song s`: "lấy các object `Song`, đặt bí danh là `s`".
- `:now` là tham số có tên. `@Param("now")` nối tham số Java `now` vào chỗ `:now`. Giá trị được điền an toàn (không bị SQL injection).

#### A4.2. Ghép chuỗi điều kiện dùng chung

```java
String PUBLISHED_CONDITION =
        "s.status = com.winhmm.myspotify.enums.SongStatus.APPROVED "
                + "AND s.releaseAt <= :now "
                + "AND s.artist.accountStatus = com.winhmm.myspotify.enums.AccountStatus.ACTIVE "
                + "AND s.artist.role = com.winhmm.myspotify.enums.Role.ARTIST";
```

Điều kiện "đã phát hành" dùng ở 6 câu truy vấn. Viết 1 lần thành hằng số, các câu `@Query` ghép vào bằng dấu `+`. Sửa luật phát hành → sửa đúng 1 chỗ.

> **Cẩn thận:** Khi ghép chuỗi phải để ý dấu cách: mỗi đoạn kết thúc bằng 1 dấu cách (`"... APPROVED "`), riêng đoạn cuối (`"... Role.ARTIST"`) không có, nên câu ghép phía sau phải tự bắt đầu bằng dấu cách (`" AND (..."`). Thiếu dấu cách → 2 từ dính vào nhau → ứng dụng không khởi động được vì Hibernate kiểm tra cú pháp mọi `@Query` lúc khởi động.

#### A4.3. Các từ khóa gặp trong `SongRepository`

| Từ khóa | Ý nghĩa | Ví dụ |
|---|---|---|
| `LEFT JOIN s.featuredArtists f` | Nối thêm danh sách feat, đặt bí danh `f`. `LEFT` = bài không có feat vẫn được giữ lại | Tìm kiếm theo tên nghệ sĩ feat |
| `DISTINCT` | Bỏ dòng trùng. Bài có 3 feat sau khi JOIN thành 3 dòng → gộp lại còn 1 | `SELECT DISTINCT s ...` |
| `LOWER(...) LIKE LOWER(CONCAT('%', :keyword, '%'))` | "Có chứa từ khóa", không phân biệt hoa thường. `%` = "bao nhiêu ký tự cũng được" | Tìm "tùng" khớp "Sơn Tùng" |
| `s.id IN :songIds` | id nằm trong 1 danh sách | Lấy nhiều bài theo danh sách id |
| `countQuery = "SELECT COUNT(DISTINCT s) ..."` | Câu đếm tổng số dòng, dùng cho phân trang (A5). Truy vấn có `JOIN` + `DISTINCT` thì phải tự viết câu đếm cho đúng | `searchPublished`, `findPublishedByArtist` |

---

### A5. Phân trang và sắp xếp

#### A5.1. Vì sao phải phân trang?

Có 10.000 bài mà API trả hết 1 lần → chậm, tốn mạng, điện thoại đơ. Phân trang = mỗi lần chỉ lấy 1 "trang" (ví dụ 20 bài).

#### A5.2. `Pageable`: "tôi muốn trang nào, mỗi trang bao nhiêu, sắp theo gì"

```java
PageRequest.of(safePage, safeSize, Sort.by(Sort.Direction.DESC, "releaseAt"))
```

- `safePage`: số trang, bắt đầu từ 0.
- `safeSize`: số phần tử mỗi trang.
- `Sort.by(DESC, "releaseAt")`: sắp theo field `releaseAt`, giảm dần (mới phát hành lên đầu).

Truyền `Pageable` làm tham số cuối của method repository, Spring tự thêm vào câu SQL:

```sql
... ORDER BY release_at DESC LIMIT 20 OFFSET 40      -- trang 2 (trang thứ 3), mỗi trang 20
```

và tự chạy thêm 1 câu `SELECT COUNT(...)` để biết tổng số dòng.

#### A5.3. `Page<Song>`: kết quả

| Method | Trả về |
|---|---|
| `getContent()` | `List<Song>` của trang này |
| `getNumber()` | Số trang hiện tại |
| `getSize()` | Kích thước trang |
| `getTotalElements()` | Tổng số phần tử (mọi trang) |
| `getTotalPages()` | Tổng số trang |

Dự án không trả thẳng `Page` ra JSON (JSON của nó dài và lộ chi tiết nội bộ Spring) mà đổi sang class riêng `PageResponse` gọn hơn (mục 21, C8).

#### A5.4. Chặn tham số xấu

```java
int safePage = Math.max(page, 0);                               // page âm → 0
int safeSize = Math.min(Math.max(size, 1), MAX_PAGE_SIZE);      // size < 1 → 1; size > 50 → 50
```

`Math.max(a, b)` lấy số lớn hơn, `Math.min(a, b)` lấy số nhỏ hơn. Kết hợp 2 hàm = "kẹp" giá trị vào khoảng [1, 50]. Không có bước này, ai đó gọi `?size=1000000` là server phải đọc cả bảng.

#### A5.5. Mẹo "lấy top N" bằng phân trang

Muốn "50 bài nghe nhiều nhất" thì không cần câu truy vấn mới: xin trang đầu tiên, cỡ 50, sắp theo lượt nghe giảm dần.

```java
PageRequest.of(0, size, Sort.by(Sort.Order.desc("playCount"), Sort.Order.desc("id")))
```

Sắp thêm theo `id` giảm dần để 2 bài bằng lượt nghe luôn ra cùng 1 thứ tự mỗi lần gọi (bài mới hơn trước). `RecommendationService` dùng mẹo này (C17).

---

### A6. Câu lệnh `UPDATE` trực tiếp: `@Modifying`

Cộng 1 lượt nghe kiểu thông thường:

```text
đọc bài lên (play_count = 100) → cộng 1 trong Java (101) → save (UPDATE ... SET play_count = 101)
```

Nếu 2 người nghe cùng lúc: cả 2 cùng đọc ra 100, cùng ghi 101 → mất 1 lượt.

Dự án cho database tự cộng, trong 1 câu duy nhất:

```java
@Modifying
@Transactional
@Query("UPDATE Song s SET s.playCount = s.playCount + 1 WHERE s.id = :songId")
int incrementPlayCount(@Param("songId") Long songId);
```

- MySQL tự đảm bảo 2 câu `UPDATE` cùng lúc trên 1 dòng được xếp hàng lần lượt → 100 → 101 → 102, không mất lượt nào.
- `@Modifying`: báo cho Spring đây là câu thay đổi dữ liệu (không phải `SELECT`). Thiếu nhãn này → lỗi.
- `@Transactional`: câu thay đổi dữ liệu bắt buộc chạy trong transaction.
- Trả về `int` = số dòng bị ảnh hưởng (0 nếu không có bài đó).

Kèm theo, field `playCount` trong Entity có `updatable = false`:

```java
@Column(name = "play_count", nullable = false, updatable = false)
private Long playCount = 0L;
```

Nghĩa là: khi Hibernate tự sinh câu `UPDATE` (lúc `save(song)` sau khi Artist sửa tên bài...), nó không bao giờ đụng tới cột `play_count`. Nếu không có dòng này, Artist sửa tên bài sẽ ghi đè lượt nghe bằng con số cũ đọc lúc trước. Chỉ câu `incrementPlayCount` mới đổi được cột này.

---

### A7. Khóa lạc quan (optimistic locking) — `@Version`

**Tình huống:** Artist mở trang sửa bài ở 2 tab. Admin bấm duyệt bài cùng lúc Artist bấm lưu tên mới. Hai bên cùng đọc bài lúc trạng thái `PENDING`, rồi cùng ghi. Người ghi sau sẽ đè mất thay đổi của người ghi trước mà không ai hay.

**Cách giải:** thêm 1 cột số phiên bản:

```java
@Version
@Column(nullable = false)
private long version;
```

Hibernate tự lo hết:

```text
Đọc bài: version = 7
Lưu:     UPDATE songs SET ..., version = 8 WHERE id = 12 AND version = 7
```

- Nếu không ai sửa chen ngang: câu `UPDATE` khớp 1 dòng → thành công, version lên 8.
- Nếu người khác đã lưu trước (version giờ là 8): `WHERE ... version = 7` không khớp dòng nào → Hibernate biết có xung đột → ném lỗi → `GlobalExceptionHandler` trả 409 `This data was changed by someone else, please reload and try again`.

Gọi là "lạc quan" vì nó không khóa gì trước, cứ để mọi người làm, chỉ kiểm tra lúc ghi (giả định xung đột hiếm). Test tự động `SongOptimisticLockTest` kiểm tra đúng tình huống 2 người cùng sửa 1 bài.

Câu `incrementPlayCount` (A6) không tăng version: lượt nghe tăng liên tục, nếu nó tăng version thì Artist đang sửa bài sẽ bị 409 suốt.

---

### A8. Tự động điền thời gian: `@PrePersist`, `@PreUpdate`

```java
@PrePersist
protected void onCreate() {
    createdAt = LocalDateTime.now();
    updatedAt = LocalDateTime.now();
}

@PreUpdate
protected void onUpdate() {
    updatedAt = LocalDateTime.now();
}
```

- `@PrePersist`: Hibernate tự gọi method này ngay trước khi `INSERT` lần đầu.
- `@PreUpdate`: tự gọi ngay trước mỗi lần `UPDATE`.

Nhờ vậy không Service nào phải nhớ gán `createdAt` / `updatedAt`. Cột `created_at` còn có `updatable = false` → sau lần đầu không bao giờ bị sửa.

`SongLyrics` dán cả 2 nhãn lên cùng 1 method `onSave()`: lời bài hát chỉ cần 1 mốc "sửa lần cuối".

---

### A9. MongoDB — database dạng "tài liệu"

#### A9.1. Vì sao có thêm 1 database nữa?

Lịch sử nghe: mỗi lượt nghe 1 bản ghi, ghi rất nhiều, chỉ cần đọc "10 bài gần nhất của tôi", và sau 90 ngày có thể vứt. MongoDB hợp với kiểu dữ liệu này (mục 12.2 giải thích kỹ).

#### A9.2. Từ vựng MongoDB so với MySQL

| MySQL | MongoDB |
|---|---|
| Database | Database |
| Bảng (table) | Collection (`listening_history`) |
| Dòng (row) | Document (1 lượt nghe) |
| Cột cố định cho mọi dòng | Mỗi document là 1 cục JSON, các trường có thể khác nhau |
| `id` tự tăng 1, 2, 3 | `_id` là chuỗi ngẫu nhiên 24 ký tự hệ 16 (ObjectId), ví dụ `6731f0c2a1b2c3d4e5f60718` |
| JOIN giữa các bảng | Không có JOIN kiểu MySQL |

1 document trong `listening_history`:

```json
{
  "_id": "6731f0c2a1b2c3d4e5f60718",
  "userId": 7,
  "songId": 12,
  "playedAt": "2026-11-10T21:30:05.123Z",
  "_class": "com.winhmm.myspotify.document.ListeningHistory"
}
```

(`_class` do Spring tự thêm, ghi tên class Java. MongoDB lưu thời gian dạng chuẩn quốc tế UTC nên có chữ `Z`; đọc ra Java lại là giờ máy chủ.)

#### A9.3. Code Java

```java
@Document(collection = "listening_history")                      // ≈ @Entity + @Table
public class ListeningHistory {
    @Id
    private String id;                                           // ObjectId → String
    private Long userId;
    private Long songId;
    private LocalDateTime playedAt;
}

public interface ListeningHistoryRepository extends MongoRepository<ListeningHistory, String> {
    List<ListeningHistory> findTop100ByUserIdOrderByPlayedAtDesc(Long userId);
}
```

Đặt tên method để Spring tự sinh truy vấn: giống hệt JPA (A9.5 của User), chỉ khác là sinh ra truy vấn MongoDB thay vì SQL.

Chú ý: document chỉ lưu `userId` và `songId` là con số, không phải object `User` / `Song`. MongoDB và MySQL là 2 hệ khác nhau, không nối thẳng được với nhau.

#### A9.4. Chỉ mục và TTL

```java
@CompoundIndex(name = "idx_user_played_at", def = "{'userId': 1, 'playedAt': -1}")
```

Chỉ mục 2 trường: `userId` tăng dần (1), `playedAt` giảm dần (-1). Khớp đúng truy vấn "lượt nghe của user X, mới nhất trước".

```java
@Indexed(name = "idx_played_at_ttl", expireAfter = "90d")
private LocalDateTime playedAt;
```

**TTL index**: MongoDB tự xóa document khi `playedAt` đã quá 90 ngày. Không cần viết code dọn dẹp. (Việc xóa do MongoDB chạy định kỳ, nên có thể trễ một chút.)

Các chỉ mục này chỉ được tự tạo khi cấu hình có `spring.data.mongodb.auto-index-creation=true` (mục 24.2).

#### A9.5. "Ghép" dữ liệu 2 database bằng code

Muốn hiển thị lịch sử nghe kèm tên bài, ảnh bìa: MongoDB chỉ có `songId`. Nên code làm 2 bước (mục 12.5, C12):

1. Lấy danh sách `songId` từ MongoDB.
2. Lấy các bài đó từ MySQL bằng 1 câu `WHERE id IN (...)`, rồi ghép trong Java.

---

### A10. Chạy nền: `@Async`

Ghi lịch sử nghe vào MongoDB (có thể ở tận máy chủ Atlas nước ngoài) mất cả trăm mili giây. Không lý do gì bắt người nghe chờ việc đó.

```java
@Async
public void record(Long userId, Long songId) { ... }
```

- `@Async`: khi method này được gọi từ 1 bean khác, Spring giao nó cho 1 luồng (thread) khác chạy, còn luồng hiện tại đi tiếp ngay, không chờ.
- Ví dụ thực tế: gọi điện đặt bánh rồi cúp máy làm việc khác, không đứng chờ tới lúc bánh nướng xong.
- Phải có `@EnableAsync` trên class khởi động (`MyspotifyApplication`) thì nhãn này mới có tác dụng.

| Luồng xử lý request `/play` | Luồng nền |
|---|---|
| 1. Kiểm tra bài, Redis, cộng 1 lượt nghe | |
| 2. Gọi `listeningHistoryService.record()`, giao việc cho luồng nền | Ghi MongoDB (chậm). Lỗi thì chỉ ghi log `WARN` |
| 3. Trả 200 ngay cho người nghe, không chờ luồng nền | |

Hệ quả cần nhớ:

- Lỗi trong method `@Async` không quay về được người dùng (request đã trả lời xong rồi). Nên trong `record` có `try / catch` ghi log, người nghe vẫn nhận 200.
- Method `@Async` trả `void`. Nó không có kết quả gì để trả lại.
- Gọi method `@Async` từ chính class của nó (`this.record(...)`) thì không chạy nền: Spring chỉ "chen vào" được khi gọi qua bean khác. Dự án gọi từ `SongService` sang `ListeningHistoryService` nên đúng.

---

### A11. Upload file: form-data, `MultipartFile` và `@ModelAttribute`

#### A11.1. Hai cách nhận dữ liệu trong Controller

| | `@RequestBody` | `@ModelAttribute` |
|---|---|---|
| Body dạng | JSON | form-data (hoặc tham số trên URL) |
| Gửi được file? | Không | Có |
| Ai điền vào object | Jackson đọc JSON | Spring đọc từng "ngăn" của form, gọi setter theo tên ngăn |
| Dùng ở module Song | Sửa tên bài, đổi lịch, từ chối bài, lưu lời | Đăng bài (có file nhạc, ảnh) |

```java
@PostMapping(value = "/songs", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
public ResponseEntity<SongManageResponse> uploadSong(Authentication authentication,
                                                     @Valid @ModelAttribute UploadSongRequest request) { ... }
```

Form gửi lên có các ngăn `title`, `genreId`, `audio`, `cover`, `featuredArtistIds`, `releaseAt` → Spring gọi `setTitle(...)`, `setGenreId(...)`, `setAudio(...)`... **Tên ngăn phải khớp tên field** (phân biệt hoa thường).

#### A11.2. `MultipartFile` — 1 file gửi lên

| Method | Trả về |
|---|---|
| `isEmpty()` | File rỗng (0 byte) hoặc không chọn file |
| `getSize()` | Dung lượng, tính bằng byte |
| `getOriginalFilename()` | Tên file gốc trên máy người gửi, ví dụ `bai-hat.mp3` |
| `getContentType()` | Loại file do trình duyệt / Postman khai, ví dụ `image/png` |
| `getInputStream()` | "Vòi" để đọc nội dung file từng chút một |

#### A11.3. Gửi danh sách và thời gian qua form-data

Form-data chỉ chứa **chữ** (và file). Spring tự đổi chữ thành kiểu Java:

| Field | Gửi thế nào | Spring đổi thành |
|---|---|---|
| `Long genreId` | `genreId = 7` | `7L` |
| `List<Long> featuredArtistIds` | Lặp lại ngăn: `featuredArtistIds = 5`, `featuredArtistIds = 9`. Hoặc 1 ngăn ngăn cách bằng dấu phẩy: `featuredArtistIds = 5,9` | `[5, 9]` |
| `LocalDateTime releaseAt` có `@DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME)` | `releaseAt = 2026-12-24T20:00:00` | Ngày giờ |

Gửi sai kiểu (ví dụ `genreId = abc`, `releaseAt = 24/12/2026`) → Spring không đổi được → 400 `Invalid value for genreId` (hoặc `releaseAt`). Đó là nhánh `isBindingFailure()` trong `GlobalExceptionHandler` (`docs/user.md` C24).

#### A11.4. Hai lớp giới hạn dung lượng

```properties
spring.servlet.multipart.max-file-size=100MB
spring.servlet.multipart.max-request-size=110MB
```

1. **Cửa ngoài** (Spring, trước khi vào code): 1 file > 100MB hoặc cả request > 110MB → 413 `File is too large`.
2. **Cửa trong** (`FileStorageService`, đúng từng loại): MP3 ≤ 20MB, WAV ≤ 100MB, ảnh ≤ 2MB, video ≤ 50MB → 400 kèm message cụ thể.

---

### A12. Phục vụ file và phát nhạc: HTTP Range, mã 206

Nghe nhạc không đi qua Controller nào. `WebMvcConfig` (`docs/user.md` C14.2) nối đường dẫn `/uploads/**` với thư mục trên ổ đĩa; trình phát nhạc của trình duyệt tải thẳng file.

File nhạc vài MB. Trình duyệt không tải hết rồi mới phát, mà xin từng đoạn bằng header `Range`:

```http
GET /uploads/songs/audio/3f2a9c1e-....mp3
Range: bytes=1048576-2097151                 ← "cho tôi đoạn từ byte 1.048.576 tới 2.097.151"
```

```http
HTTP/1.1 206 Partial Content                 ← 206 = "đây là 1 phần của file"
Content-Range: bytes 1048576-2097151/5242880 ← phần nào, trên tổng bao nhiêu byte
Accept-Ranges: bytes
```

Người nghe kéo thanh thời gian tới phút thứ 3 → trình duyệt tính ra byte tương ứng, xin đúng đoạn đó → tua tức thì, không phải tải lại từ đầu. Spring tự làm phần này với file tĩnh; dự án không phải viết dòng code nào.

Vì sao `CorsConfig` có `Content-Range`, `Accept-Ranges` trong danh sách "header JavaScript được đọc"? Để các thư viện trình phát nhạc viết bằng JavaScript đọc được thông tin này.

---

### A13. Đọc "ruột" file: chữ ký đầu file và thời lượng

#### A13.1. Chữ ký đầu file (magic bytes)

Đã giải thích ở `docs/user.md` C20 cho ảnh. Video MP4 cũng có chữ ký: byte thứ 4 → 7 luôn là 4 chữ `ftyp`.

```text
00 00 00 20   66 74 79 70   69 73 6F 6D ...
```

| Byte | Giá trị | Nghĩa |
|---|---|---|
| 0 → 3 | `00 00 00 20` | Kích thước của hộp đầu tiên |
| 4 → 7 | `66 74 79 70` | 4 chữ `f` `t` `y` `p`: chữ ký của file MP4 |
| 8 trở đi | `69 73 6F 6D ...` | Phần còn lại của hộp |

#### A13.2. Thời lượng file nhạc

Server tự đo thời lượng, không tin con số người dùng gửi:

- **MP3**: dùng thư viện `mp3agic` (`new Mp3File(...).getLengthInSeconds()`). File hỏng → thư viện ném lỗi → `Invalid or corrupted audio file`.
- **WAV**: dùng thư viện có sẵn của Java (`AudioSystem`). File WAV chứa số khung âm thanh (frame) và số khung mỗi giây → thời lượng = số khung ÷ số khung mỗi giây. Ví dụ 9.261.000 khung ÷ 44.100 khung/giây = 210 giây.

#### A13.3. Thời lượng video MP4 (đọc tay, không cần thư viện)

File MP4 được cấu tạo từ các "hộp" (box) lồng nhau. Mỗi hộp bắt đầu bằng 8 byte: 4 byte kích thước + 4 byte tên (4 chữ cái).

```text
[ftyp: loại file] [moov: thông tin phim [mvhd: thông số chung: timescale, duration] [trak...] ] [mdat: dữ liệu hình và tiếng]
```

- `findBox` đi lần lượt từng hộp: đọc kích thước, đọc tên, đúng tên cần tìm thì trả vị trí, không đúng thì nhảy qua đúng bằng kích thước hộp.
- Tìm `moov` ở cấp ngoài cùng, rồi tìm `mvhd` bên trong `moov`.
- Trong `mvhd` có 2 con số: `timescale` (1 giây chia thành bao nhiêu "tích tắc") và `duration` (phim dài bao nhiêu tích tắc). Thời lượng = `duration ÷ timescale` giây. Ví dụ `duration = 8400`, `timescale = 1000` → 8,4 giây.
- `mvhd` có 2 phiên bản: bản 0 dùng số 4 byte, bản 1 (phim rất dài) dùng số 8 byte, code đọc cả 2.

Không cần nhớ chi tiết này. Ý chính: server tự đo thời lượng canvas để chặn video ngoài khoảng 7–10 giây.

---

### A14. Gọi sang 1 service khác: `RestClient`

#### A14.1. Service gợi ý viết bằng Python

Gợi ý bài theo thể loại do 1 chương trình riêng viết bằng Python đảm nhận, mặc định chạy cùng máy với backend ở cổng 8000 (`http://127.0.0.1:8000`, mục 16.5). Backend Java gọi sang nó bằng HTTP, giống hệt cách frontend gọi backend:

1. Frontend gửi request tới backend Java (cổng 8080).
2. Backend Java gửi tiếp 1 request HTTP sang service Python (cổng 8000).
3. Service Python trả về danh sách id bài hát.
4. Backend Java lấy thông tin các bài đó trong MySQL, trả kết quả cho frontend.

#### A14.2. `RestClient` — "Postman viết bằng code"

```java
RecommendApiResponse response = restClient.post()                   // method POST
        .uri("/recommend/genres")                                    // đường dẫn (nối sau base-url)
        .contentType(MediaType.APPLICATION_JSON)                     // body là JSON
        .body(Map.of("genre_ids", genreIds, "top_n", topN))          // body: Map → Jackson → JSON
        .retrieve()                                                  // gửi đi, nhận về
        .body(RecommendApiResponse.class);                           // JSON trả về → object Java
```

Request thật được gửi sang Python:

```http
POST http://127.0.0.1:8000/recommend/genres
Content-Type: application/json

{"genre_ids": [1, 7], "top_n": 20}
```

#### A14.3. Thời gian chờ và phương án dự phòng

Service Python có thể tắt, treo hoặc lỗi. Backend không được chết theo:

- **Timeout 3 giây** (`app.recommend.timeout-ms`): quá 3 giây không kết nối được / không trả lời → bỏ cuộc.
- **Bắt lỗi**: mọi lỗi gọi HTTP (`RestClientException`: không kết nối được, quá giờ, Python trả 4xx / 5xx) → ghi log `WARN`, coi như Python trả danh sách rỗng.
- **Phương án B**: nhận danh sách rỗng → tự lấy "bài nhiều lượt nghe nhất trong các thể loại đó" từ MySQL.

Người dùng luôn nhận được gợi ý, chỉ là kém "thông minh" hơn khi Python tắt. Kỹ thuật này gọi là **xuống cấp nhẹ nhàng** (graceful degradation).

#### A14.4. Tên trường kiểu Python: `@JsonProperty`

Python quen đặt tên `recommended_ids` (chữ thường, gạch dưới), Java quen `recommendedIds`. Nối 2 bên:

```java
@JsonProperty("recommended_ids")
private List<Long> recommendedIds;
```

= "trường JSON tên `recommended_ids` thì đổ vào field `recommendedIds`".

```java
@JsonIgnoreProperties(ignoreUnknown = true)
```

= "JSON có thêm trường nào lạ thì bỏ qua, đừng báo lỗi". Bên Python thêm trường mới (ví dụ `scores`) thì Java vẫn chạy bình thường.

---

### A15. Regex nâng cao: đọc lời bài hát LRC

#### A15.1. Định dạng LRC

```text
[ti:Hẹn Hò]                        ← dòng thẻ thông tin (tên bài) → bỏ qua
[00:12.50]Anh đứng đây từ chiều    ← mốc 0 phút 12,50 giây
[00:16.30]Mưa rơi ướt vai
[01:02]Điệp khúc                   ← không có phần lẻ giây cũng được
```

#### A15.2. Mổ xẻ regex của dòng có mốc thời gian

```java
Pattern.compile("^\\[(\\d{1,3}):(\\d{2})(?:[.:](\\d{1,3}))?\\](.*)$")
```

Trong chuỗi Java, `\\` = 1 dấu `\`. Bỏ bớt cho dễ đọc:

```text
^\[(\d{1,3}):(\d{2})(?:[.:](\d{1,3}))?\](.*)$

^              đầu dòng
\[             dấu [ thật (phải có \ vì [ là ký tự đặc biệt của regex)
(\d{1,3})      NHÓM 1: phút, 1–3 chữ số
:              dấu :
(\d{2})        NHÓM 2: giây, đúng 2 chữ số
(?:            mở 1 nhóm KHÔNG đánh số (chỉ để gom lại)
  [.:]         1 dấu chấm hoặc dấu hai chấm
  (\d{1,3})    NHÓM 3: phần lẻ giây, 1–3 chữ số
)?             cả cụm phần lẻ là TÙY CHỌN (có hoặc không)
\]             dấu ] thật
(.*)           NHÓM 4: phần chữ còn lại (có thể rỗng)
$              cuối dòng
```

Với dòng `[00:12.50]Anh đứng đây từ chiều`: nhóm 1 = `00`, nhóm 2 = `12`, nhóm 3 = `50`, nhóm 4 = `Anh đứng đây từ chiều`.

#### A15.3. `Pattern` và `Matcher` trong Java

```java
Matcher matcher = TIMED_LINE.matcher(row);       // đem regex áp vào 1 dòng
if (matcher.matches()) {                         // cả dòng có khớp không?
    int minutes = Integer.parseInt(matcher.group(1));   // lấy nội dung nhóm 1, đổi chữ thành số
    // ...
}
```

`Pattern.compile(...)` khá tốn công, nên dự án biên dịch 1 lần thành hằng số `static final` và dùng lại mãi.

---

### A16. Builder, generic và `Function`

#### A16.1. Builder — tạo object nhiều trường cho dễ đọc

`SongResponse` có 13 trường. Dùng constructor 13 tham số thì rất dễ truyền nhầm thứ tự (`docs/user.md` C7.3 có nói rủi ro này). Dự án dùng **Builder**:

```java
SongResponse.builder()
        .id(song.getId())
        .title(song.getTitle())
        .audioUrl(song.getAudioUrl())
        // ...
        .build();
```

Mỗi dòng ghi rõ tên trường đang gán → không thể nhầm. Builder là 1 class con nằm bên trong `SongResponse` (static nested class), giữ tạm các giá trị; `build()` mới tạo ra `SongResponse` thật. Mỗi method của Builder trả về chính nó (`return this;`) nên viết nối được `.a().b().c()`.

Dự án tự viết tay Builder (không dùng thư viện Lombok), để người mới thấy rõ cơ chế (C8).

#### A16.2. Generic `<T>` — 1 class dùng cho nhiều kiểu

```java
public class PageResponse<T> {
    private List<T> content;
    // ...
}
```

`T` là "kiểu sẽ được điền sau". `PageResponse<SongResponse>` cho người nghe, `PageResponse<SongManageResponse>` cho Admin, cùng 1 class. Giống cái hộp dán nhãn "hộp đựng ___", tới lúc dùng mới ghi vào chỗ trống.

#### A16.3. `Function<Song, T>` — truyền "cách làm" vào như 1 tham số

```java
public static <T> PageResponse<T> toPageResponse(Page<Song> page, Function<Song, T> converter)
```

`converter` là 1 hàm: nhận `Song`, trả `T`. Gọi:

```java
SongMapper.toPageResponse(page, SongMapper::toSongResponse)      // người nghe
SongMapper.toPageResponse(page, SongMapper::toManageResponse)    // Admin
```

1 method phân trang dùng cho cả 2 cách đổi. Bên trong gọi `converter.apply(song)` để chạy hàm được truyền vào.

---

### A17. Thời gian: `LocalDateTime` không có múi giờ

- `LocalDateTime` = ngày + giờ, không kèm múi giờ. `LocalDateTime.now()` lấy giờ của máy chủ.
- Vì vậy server phải đặt múi giờ Việt Nam, nếu không lịch phát hành lệch 7 tiếng (mục 20).
- So sánh: `a.isAfter(b)` (a sau b), `a.isBefore(b)` (a trước b). "Đã tới giờ phát hành" = `!releaseAt.isAfter(now)` = "giờ phát hành không ở sau bây giờ" = đã tới hoặc đã qua.
- Định dạng JSON (chuẩn ISO-8601): `2026-12-24T20:00:00`. Chữ `T` ngăn cách ngày và giờ.

---

### A18. Redis "chỉ ghi nếu chưa có": chống tăng lượt nghe ảo

```java
Boolean firstTime = redisTemplate.opsForValue()
        .setIfAbsent("play:" + songId + ":" + email, "1", PLAY_COOLDOWN);
```

`setIfAbsent` = lệnh Redis `SET key value NX EX 30`:

- `NX` = "chỉ ghi nếu khóa chưa tồn tại". Ghi được → trả `true`; khóa đã có → không ghi, trả `false`.
- `EX 30` = khóa sống 30 giây.

```text
21:00:00  Lan nghe bài 12 → khóa play:12:lan@gmail.com chưa có → ghi được (true)  → +1 lượt nghe
21:00:10  Lan bấm phát lại → khóa còn (sống tới 21:00:30)   → không ghi (false) → không cộng
21:00:45  Lan nghe lại   → khóa đã hết hạn, tự xóa          → ghi được (true)  → +1 lượt nghe
```

Lệnh này nguyên tử: 10 request cùng lúc thì đúng 1 request nhận `true`. Bấm phát lại liên tục (hoặc dùng công cụ spam) không làm tăng lượt nghe ảo.

---

**Hết Phần A.** Đọc tiếp Phần B (mục 2 → 22, nghiệp vụ) hoặc nhảy thẳng sang Phần C (đọc code).

---

## PHẦN B — NGHIỆP VỤ: HỆ THỐNG LÀM GÌ

Phần này mô tả luật nghiệp vụ và luồng xử lý của module Song mà không cần đọc code. Gặp từ lạ → tra Phần A (của tài liệu này hoặc của `docs/user.md`). Muốn xem đoạn code thật tương ứng → Phần C.

---

## 2. MODULE SONG GIẢI QUYẾT BÀI TOÁN GÌ?

### 2.1. Một câu

> Cho phép nghệ sĩ đăng nhạc, **Admin kiểm duyệt**, và mọi người nghe nhạc đã được duyệt.

### 2.2. Câu chuyện minh họa

1. **Mây** là một ca sĩ. Mây đã có tài khoản MySpotify và được Admin cấp vai trò ARTIST (xem module User).
2. Mây đăng bài "Chiều Mưa": chọn file `chieu-mua.mp3`, ảnh bìa, chọn thể loại **Ballad** (bắt buộc), mời bạn **Sóng** hát chung (feat), hẹn phát hành lúc 20:00 ngày 24/12.
3. Bài vào trạng thái chờ duyệt. Chưa ai nghe được. Trong lúc chờ, Mây tải thêm 1 **canvas** (video 8 giây cảnh mưa rơi) và dán lời bài hát có mốc thời gian để lời chạy theo nhạc.
4. **Admin** mở danh sách bài chờ duyệt, nghe thử, thấy ảnh bìa không phù hợp → từ chối với lý do *"Ảnh bìa không phù hợp"*.
5. Mây thấy lý do, đổi ảnh bìa. Bài tự động quay lại chờ duyệt.
6. Admin duyệt. Bài đã được duyệt nhưng vẫn chưa phát hành vì chưa tới 20:00 ngày 24/12.
7. Đúng 20:00 ngày 24/12, bài tự xuất hiện với người nghe. Không ai phải bấm gì.
8. **Lan** (người nghe) tìm "chiều mưa", bấm nghe. Lượt nghe tăng lên 1. Bài được ghi vào lịch sử nghe gần đây của Lan. Phía sau trình phát, canvas cảnh mưa chạy lặp lại; bấm "Lời bài hát" thì lời chạy theo nhạc.
9. Lan tìm "Sóng" cũng ra bài này (vì Sóng được feat). Trang nghệ sĩ của Sóng cũng hiển thị bài này. Lan mở trang **Genres → Ballad** cũng thấy bài này.
10. Hết bài, trình phát tự phát tiếp: tối đa 3 bài khác của Mây (ưu tiên cùng thể loại Ballad), sau đó là bài Ballad của nghệ sĩ khác. Lan thích bài này nên bấm "Thêm vào playlist" (xem `docs/playlist.md`).
11. Một thời gian sau, Mây muốn tạm cất bài → ẩn bài. Bài biến mất với người nghe (và khỏi playlist của Lan), lượt nghe vẫn giữ nguyên. Mây hiện lại thì bài trở lại như cũ, kể cả trong playlist.
12. Có người khiếu nại bản quyền → Admin gỡ bài kèm lý do. Mây sửa lại (hoặc đổi ảnh bìa, đổi canvas) thì bài lại vào hàng chờ duyệt.
13. Mây không muốn giữ bài nữa → xóa bài. File nhạc, ảnh bìa, canvas bị xóa khỏi server.

Toàn bộ module là để làm được 13 bước trên một cách an toàn, đúng quyền và không lỗi khi nhiều người dùng cùng lúc.

### 2.3. Ba vai trò

| Vai | Làm được gì trong module Song |
|---|---|
| ARTIST (nghệ sĩ) | Đăng bài (chọn thể loại), xem bài của mình, sửa tên, đổi danh sách feat, đổi ảnh bìa, đổi/gỡ canvas, thêm/sửa/xóa lời bài hát, đổi lịch phát hành, ẩn/hiện, xóa, tìm nghệ sĩ khác để feat |
| ADMIN (quản trị) | Xem mọi bài, lọc theo trạng thái, duyệt, từ chối, gỡ bài đã duyệt |
| Người nghe (mọi tài khoản đã đăng nhập) | Xem danh sách bài (lọc theo thể loại), xem danh sách thể loại, tìm kiếm, xem chi tiết, nghe nhạc, xem canvas, xem lời bài hát, xem trang nghệ sĩ, xem lịch sử nghe gần đây, nhận gợi ý bài hát |

ARTIST và ADMIN cũng là người nghe: họ dùng được mọi chức năng nghe nhạc.

### 2.4. Bảy quy tắc nghiệp vụ cốt lõi

Nếu chỉ nhớ được 7 điều, hãy nhớ 7 điều này:

1. **Không có gì được phát công khai nếu Admin chưa duyệt.**
2. **Người nghe chỉ thấy bài "đã phát hành"**: đã duyệt + đã tới giờ phát hành + nghệ sĩ chính còn hoạt động. Quy tắc này áp dụng ở mọi nơi: danh sách, tìm kiếm, thể loại, lời bài hát, gợi ý, lịch sử nghe, playlist.
3. **Artist chỉ đụng được vào bài của chính mình.** Bài của người khác thì coi như không tồn tại.
4. **Bị từ chối hoặc bị gỡ thì luôn có lý do**, và Artist sửa lại (tên/feat, ảnh bìa, canvas) là bài tự động được gửi duyệt lại.
5. **Lượt nghe không thể bị "cày"**: cùng 1 tài khoản nghe cùng 1 bài chỉ được tính 1 lượt mỗi 30 giây.
6. **Mỗi bài có đúng 1 thể loại**, chọn lúc đăng và không đổi được sau đó.
7. **Chức năng phụ hỏng không được làm hỏng chức năng chính**: MongoDB lỗi thì vẫn nghe nhạc được (chỉ mất lịch sử); service AI Python lỗi thì vẫn có gợi ý (lấy bài phổ biến thay thế).

---

## 3. TỪ ĐIỂN THUẬT NGỮ

Đọc lướt bảng này trước. Gặp từ lạ ở phần sau thì quay lại tra.

### 3.1. Thuật ngữ chung về web và API

| Thuật ngữ | Giải thích dễ hiểu |
|---|---|
| Backend | Chương trình chạy trên server, nhận yêu cầu, xử lý, đọc/ghi dữ liệu. Dự án này là backend |
| Frontend | Giao diện người dùng thấy (web/app), gọi backend để lấy dữ liệu |
| API | "Cửa" mà frontend gọi vào backend. VD: `GET /api/songs` |
| Endpoint | 1 API cụ thể = method + đường dẫn. VD: `POST /api/songs/15/play` |
| HTTP method | Loại hành động: `GET` (đọc), `POST` (tạo / ghi nhận), `PUT` (sửa), `DELETE` (xóa) |
| Request / Response | Yêu cầu frontend gửi đi / kết quả backend trả về |
| JSON | Định dạng dữ liệu dạng chữ, VD `{ "title": "Chiều Mưa" }` |
| Body | Phần dữ liệu gửi kèm request (JSON hoặc form-data) |
| Path variable | Giá trị nằm trong đường dẫn. `/api/songs/15` → `songId = 15` |
| Query parameter | Giá trị sau dấu `?`. `/api/songs?page=0&size=20` |
| multipart/form-data | Kiểu body dùng khi gửi file. JSON không chứa được file nhị phân |
| HTTP status code | Con số cho biết kết quả: 200 thành công, 400 dữ liệu sai, 401 chưa đăng nhập, 403 không đủ quyền, 404 không tìm thấy, 409 xung đột, 429 gửi quá nhiều, 500 lỗi server |

### 3.2. Thuật ngữ về đăng nhập và quyền

| Thuật ngữ | Giải thích |
|---|---|
| JWT / Token | Chuỗi dài (bắt đầu bằng `eyJ...`) nhận được khi đăng nhập. Gửi kèm mọi request để server biết bạn là ai |
| Header Authorization | Nơi đặt token: `Authorization: Bearer eyJ...` |
| Role | Vai trò: `USER`, `ARTIST`, `ADMIN` |
| Authentication (xác thực) | Kiểm tra "bạn là ai" → sai thì 401 |
| Authorization (phân quyền) | Kiểm tra "bạn được làm gì" → không đủ quyền thì 403 |
| Session đơn (single session) | Mỗi tài khoản chỉ đăng nhập 1 nơi. Đăng nhập nơi mới → token cũ hết hiệu lực |
| Rate limit | Giới hạn số request trong 1 khoảng thời gian, chống spam |

### 3.3. Thuật ngữ Spring Boot / Java

| Thuật ngữ | Giải thích |
|---|---|
| Controller | Lớp nhận request HTTP, gọi Service, trả JSON. Không chứa logic nghiệp vụ |
| Service | Lớp chứa logic nghiệp vụ: kiểm tra điều kiện, đổi trạng thái... |
| Repository | Lớp đọc/ghi database. Spring tự sinh code SQL từ tên method |
| Entity | Class Java ánh xạ tới 1 bảng MySQL. `Song` ↔ bảng `songs` |
| Document | Giống entity nhưng cho MongoDB. `ListeningHistory` ↔ collection `listening_history` |
| DTO (Data Transfer Object) | Class chỉ dùng để đóng gói dữ liệu gửi/nhận qua API. Tách riêng khỏi entity để không lộ dữ liệu nội bộ |
| Request DTO | Dữ liệu frontend gửi lên (VD `UploadSongRequest`) |
| Response DTO | Dữ liệu backend trả về (VD `SongResponse`) |
| Mapper | Code chuyển entity → DTO (VD `SongMapper`) |
| Enum | Kiểu dữ liệu chỉ có vài giá trị cố định. `SongStatus` chỉ có `PENDING, APPROVED, REJECTED, HIDDEN, DELETED` |
| Annotation | Ký hiệu bắt đầu bằng `@` gắn lên code để Spring tự xử lý. VD `@NotBlank` = không được rỗng |
| Validation | Kiểm tra dữ liệu đầu vào hợp lệ (độ dài, bắt buộc...) |
| Dependency Injection | Spring tự tạo đối tượng và "tiêm" vào nơi cần, ta không tự `new` |
| Exception | Lỗi được "ném" ra khi có vấn đề. Service ném `IllegalArgumentException` → trả 400 |
| `@Async` | Chạy 1 hàm ở luồng (thread) riêng, người gọi không phải chờ hàm đó chạy xong. Dùng để ghi lịch sử nghe |
| `RestClient` | Công cụ của Spring để backend gọi sang 1 server khác qua HTTP. Dùng để gọi service AI Python |
| Fallback | "Phương án dự phòng": cách làm thay thế khi cách chính bị lỗi |

### 3.4. Thuật ngữ dữ liệu

| Thuật ngữ | Giải thích |
|---|---|
| MySQL | Database dạng bảng, lưu dữ liệu chính (user, bài hát) |
| MongoDB | Database dạng document (giống JSON), dùng lưu lịch sử nghe |
| MongoDB Atlas | Dịch vụ MongoDB trên cloud, dự án dùng gói miễn phí |
| Redis | Database trong bộ nhớ, rất nhanh, dùng cho dữ liệu tạm: phiên đăng nhập, chống spam lượt nghe, rate limit |
| Index | "Mục lục" của bảng giúp tìm nhanh |
| TTL (Time To Live) | Thời gian sống. Hết TTL, dữ liệu tự bị xóa |
| Soft delete (xóa mềm) | Không xóa dòng khỏi database, chỉ đánh dấu `status = DELETED` |
| Pagination (phân trang) | Chia danh sách dài thành nhiều trang |
| Optimistic locking | Cơ chế phát hiện 2 người cùng sửa 1 dòng dữ liệu cùng lúc (cột `version`) |

### 3.5. Thuật ngữ nghiệp vụ của module

| Thuật ngữ | Giải thích |
|---|---|
| Artist chính | Người đăng bài, chủ sở hữu bài (`artist`) |
| Feat / Artist feat | Nghệ sĩ khác được ghi tên hát cùng (`featuredArtists`). Tối đa 5 người |
| Duyệt (approve) | Admin cho phép bài được phát hành |
| Từ chối (reject) | Admin không cho bài đang chờ duyệt được phát hành |
| Gỡ (remove) | Admin hạ bài đã duyệt xuống |
| Lịch phát hành (`releaseAt`) | Thời điểm bài bắt đầu được công khai |
| Đã phát hành (`released`) | Bài đã duyệt và đã tới giờ phát hành |
| Lượt nghe (`playCount`) | Số lần bài được nghe (đã lọc spam) |
| Thể loại (`genre`) | Dòng nhạc của bài (Pop, Ballad, Rap...). Mỗi bài đúng 1 thể loại (mục 13) |
| Canvas | Video MP4 ngắn 7–10 giây, không tiếng, chạy lặp phía sau trình phát (mục 14) |
| Lời thường | Lời bài hát chỉ có chữ, không có mốc thời gian |
| Lời có mốc thời gian (synced / LRC) | Mỗi dòng có `[phút:giây.xx]` ở đầu → frontend tô sáng đúng dòng đang hát (mục 15) |
| Gợi ý phát tiếp | Danh sách bài tự phát khi hết bài đang nghe (mục 16.2) |
| Service AI Python | 1 server riêng viết bằng Python (do bạn trong nhóm làm), backend gọi sang để lấy gợi ý theo thể loại (mục 16.4) |
| Quyền vào web (`accessStatus`) | `ACCEPT` / `REFUSE`. Tài khoản mới đăng ký mặc định `REFUSE`, chủ dự án đổi sang `ACCEPT` thì mới đăng nhập được (xem `docs/user.md`) |

---

## 4. DANH SÁCH USE CASE VÀ API

Các chức năng có mã UC là những use case đã có từ bản thiết kế ban đầu. Các chức năng thêm sau (thể loại, canvas, lời bài hát, gợi ý) chưa được đánh mã, ghi `—`.

| Mã | Tên | Ai | API |
|---|---|---|---|
| UC20 | Xem danh sách bài hát (lọc theo thể loại nếu muốn) | Người nghe | `GET /api/songs` (`?genreId=`) |
| UC21 | Tìm kiếm bài hát | Người nghe | `GET /api/songs/search` |
| UC22 | Xem chi tiết bài hát | Người nghe | `GET /api/songs/{songId}` |
| UC23 | Nghe nhạc | Người nghe | Không có API riêng — dùng `audioUrl` |
| UC24 | Ghi nhận lượt nghe | Người nghe | `POST /api/songs/{songId}/play` |
| UC25 | Xem trang nghệ sĩ | Người nghe | `GET /api/songs/artists/{artistId}` |
| UC26 | Đăng bài hát | ARTIST | `POST /api/artist/songs` |
| UC27 | Đặt lịch phát hành lúc đăng bài | ARTIST | Trường `releaseAt` của `POST /api/artist/songs` |
| UC28 | Xem bài hát của tôi | ARTIST | `GET /api/artist/songs` |
| UC29 | Sửa tên và danh sách feat | ARTIST | `PUT /api/artist/songs/{songId}` |
| UC30 | Đổi ảnh bìa | ARTIST | `PUT /api/artist/songs/{songId}/cover` |
| UC31 | Đổi lịch phát hành | ARTIST | `PUT /api/artist/songs/{songId}/release` |
| UC32 | Ẩn / hiện bài hát | ARTIST | `PUT /api/artist/songs/{songId}/hide` và `/show` |
| UC33 | Xóa bài hát | ARTIST | `DELETE /api/artist/songs/{songId}` |
| UC34 | Xem danh sách bài (quản trị) | ADMIN | `GET /api/admin/songs` |
| UC35 | Duyệt / từ chối bài | ADMIN | `PUT /api/admin/songs/{songId}/approve` và `/reject` |
| UC36 | Gỡ bài đã duyệt | ADMIN | `PUT /api/admin/songs/{songId}/remove` |
| UC37 | Tìm nghệ sĩ để feat | ARTIST | `GET /api/artist/search-artists` |
| — | Lịch sử nghe gần đây | Người nghe | `GET /api/users/me/history` |
| — | Xem danh sách thể loại | Người nghe | `GET /api/genres` |
| — | Đổi canvas | ARTIST | `PUT /api/artist/songs/{songId}/canvas` |
| — | Gỡ canvas | ARTIST | `DELETE /api/artist/songs/{songId}/canvas` |
| — | Xem lời bài hát (người nghe) | Người nghe | `GET /api/songs/{songId}/lyrics` |
| — | Xem lời bài hát của mình | ARTIST | `GET /api/artist/songs/{songId}/lyrics` |
| — | Thêm / sửa lời bài hát | ARTIST | `PUT /api/artist/songs/{songId}/lyrics` |
| — | Xóa lời bài hát | ARTIST | `DELETE /api/artist/songs/{songId}/lyrics` |
| — | Gợi ý phát tiếp | Người nghe | `GET /api/songs/{songId}/recommendations` |
| — | Bài khác của cùng nghệ sĩ | Người nghe | `GET /api/songs/{songId}/recommendations/artist` |
| — | Gợi ý theo thể loại (AI) | Người nghe | `GET /api/recommendations/genres` |

Tổng cộng 29 API (bảng đầy đủ ở mục 27.1; mỗi API 1 thẻ chi tiết ở Phần E).

### 4.1. Đối chiếu với sơ đồ Use Case và ERD của nhóm

Sơ đồ Use Case module Song của nhóm có 4 tác nhân và 17 use case, đánh số UC20 → UC36.

| Tác nhân trong sơ đồ | Trong code là |
|---|---|
| Guest (chưa đăng nhập) | Không gọi được API nào của module Song (xem chỗ khác biệt số 1 ở dưới). Chỉ mở được file nhạc, ảnh, video nếu có sẵn đường dẫn |
| User (đã đăng nhập) | Mọi tài khoản đã đăng nhập (`USER`, `ARTIST`, `ADMIN`) |
| Artist | Tài khoản có `role = ARTIST`, gọi được nhóm `/api/artist/**` |
| Admin | Tài khoản có `role = ADMIN`, gọi được nhóm `/api/admin/songs/**` |

Mỗi use case ứng với API nào (thẻ E1 → E29 ở Phần E):

| Use case | API | Thẻ |
|---|---|---|
| UC20 Xem danh sách bài hát | `GET /api/songs` | E1 |
| UC21 Tìm kiếm bài hát | `GET /api/songs/search` | E2 |
| UC22 Xem chi tiết bài hát | `GET /api/songs/{songId}` | E3 |
| UC23 Phát bài hát | Không có API: trình phát mở thẳng file `audioUrl` | E0.8 |
| UC24 Tăng lượt nghe | `POST /api/songs/{songId}/play` | E4 |
| UC25 Xem bài hát của một Artist | `GET /api/songs/artists/{artistId}` | E5 |
| UC26 Tải lên bài hát | `POST /api/artist/songs` | E12 |
| UC27 Đặt lịch phát hành | Trường `releaseAt` của `POST /api/artist/songs` | E12 |
| UC28 Xem danh sách bài hát của tôi | `GET /api/artist/songs` | E13 |
| UC29 Cập nhật thông tin bài hát | `PUT /api/artist/songs/{songId}` | E15 |
| UC30 Cập nhật ảnh bìa | `PUT /api/artist/songs/{songId}/cover` | E16 |
| UC31 Đổi lịch phát hành | `PUT /api/artist/songs/{songId}/release` | E17 |
| UC32 Ẩn / Hiện bài hát | `PUT /api/artist/songs/{songId}/hide`, `PUT /api/artist/songs/{songId}/show` | E18, E19 |
| UC33 Xóa bài hát | `DELETE /api/artist/songs/{songId}` | E20 |
| UC34 Xem toàn bộ bài hát | `GET /api/admin/songs` | E26 |
| UC35 Duyệt bài hát | `PUT /api/admin/songs/{songId}/approve`, `PUT /api/admin/songs/{songId}/reject` | E27, E28 |
| UC36 Gỡ bài hát vi phạm | `PUT /api/admin/songs/{songId}/remove` | E29 |

12 API còn lại chưa có trong sơ đồ (thêm sau): tìm nghệ sĩ để thêm góp giọng (tài liệu này tự đặt mã UC37), thể loại, nghe gần đây, canvas, lời bài hát, gợi ý.

**Các chỗ sơ đồ của nhóm khác code hiện tại.** Khi trình bày hoặc viết báo cáo, lấy code làm chuẩn:

| # | Sơ đồ ghi | Code hiện tại | Nên sửa sơ đồ |
|---|---|---|---|
| 1 | Guest (chưa đăng nhập) xem danh sách, tìm kiếm, xem chi tiết, phát bài, xem trang nghệ sĩ (UC20 → UC23, UC25) | Mọi API của module Song đều bắt đăng nhập. Chưa đăng nhập thì nhận 401. Chỉ file nhạc, ảnh, video là mở được không cần đăng nhập | Nối các use case đó với User thay vì Guest |
| 2 | UC20: "Sắp xếp: mới phát hành / nghe nhiều nhất" | Danh sách chỉ có 1 cách sắp xếp: mới phát hành trước. Không có tham số chọn cách sắp xếp | Bỏ "nghe nhiều nhất", hoặc thêm API sau |
| 3 | UC26: chỉ nhận file MP3 tối đa 20MB, không có thể loại, không có người góp giọng | Nhận MP3 (tối đa 20MB) và WAV (tối đa 100MB). Bắt buộc chọn thể loại. Có thể thêm tối đa 5 nghệ sĩ góp giọng | Thêm WAV, thể loại, người góp giọng vào ghi chú UC26 |
| 4 | UC29: "Sửa xong → PENDING, chờ duyệt lại" | Chỉ bài đang bị từ chối (`REJECTED`) mới quay về `PENDING` khi sửa. Bài đã duyệt sửa tên, đổi ảnh bìa xong vẫn phát hành bình thường (mục 25.1, dòng 3) | Sửa ghi chú UC29 cho đúng, hoặc đổi code nếu nhóm muốn duyệt lại |
| 5 | UC31: "Chỉ bài PENDING hoặc APPROVED chưa tới giờ phát hành" | Bài `REJECTED` và bài `HIDDEN` chưa tới giờ cũng đổi lịch được. Chỉ chặn bài đã phát hành | Sửa ghi chú UC31 |
| 6 | ERD bảng `songs` không có `genre_id`, `canvas_url`, `version`; không có bảng `genres`, `song_featured_artists`, `song_lyrics`; ghi "`duration_seconds`: backend đọc từ file MP3" | Có đủ các cột và bảng đó (mục 7). Thời lượng đọc từ cả file MP3 và WAV | Vẽ lại ERD theo mục 7.3 |

Phần còn lại của sơ đồ (3 điều kiện "đã phát hành", trạng thái `PENDING` khi đăng, duyệt thì gán giờ phát hành nếu chưa có, gỡ bài thành `REJECTED` kèm lý do, ẩn / hiện không cần duyệt, xóa mềm) khớp với code.

---

## 5. KIẾN TRÚC VÀ VỊ TRÍ CÁC FILE

### 5.1. Kiến trúc 3 tầng

1 request đi từ trên xuống dưới qua các tầng:

| Thứ tự | Tầng | Làm gì |
|---|---|---|
| 1 | Frontend (web / app / Postman) | Gửi request HTTP (JSON hoặc form-data), kèm token |
| 2 | Tầng bảo mật (Security Filter Chain) | Đọc token (JWT) → kiểm tra phiên (Redis) → giới hạn tần suất (Redis) → phân quyền |
| 3 | Controller | Nhận request, kiểm tra hình thức dữ liệu (`@Valid`), gọi Service, đổi kết quả sang DTO, trả JSON |
| 4 | Service | Logic nghiệp vụ: kiểm tra trạng thái, quyền sở hữu, đổi trạng thái, lưu file, ghi lịch sử... |
| 5 | Repository | Đọc / ghi dữ liệu |
| 6 | Nơi lưu | MySQL (`songs`, `users`...), MongoDB (`listening_history`), Redis (dữ liệu tạm), ổ đĩa (file nhạc, ảnh, video) |

**Vì sao tách tầng?**

- Mỗi tầng 1 việc → dễ đọc, dễ sửa, dễ test.
- Logic nghiệp vụ chỉ nằm ở Service. Muốn biết "khi nào được ẩn bài" chỉ cần mở `ArtistSongService.hideSong`, không phải tìm khắp nơi.
- Controller mỏng: không có `if/else` nghiệp vụ.

### 5.2. Danh sách file của module

Thư mục gốc: `src/main/java/com/winhmm/myspotify/`

| Thư mục | File | Làm gì |
|---|---|---|
| (gốc) | `MyspotifyApplication.java` | Có `@EnableAsync` (bật ghi lịch sử nghe chạy nền) |
| `client/` | `RecommendClient.java` | Gọi sang service AI Python bằng `RestClient` |
| `controller/` | `SongController.java` | API người nghe (UC20 → UC25) |
| | `ArtistSongController.java` | API nghệ sĩ (UC26 → UC33, UC37, canvas) |
| | `AdminSongController.java` | API quản trị (UC34 → UC36) |
| | `ListeningHistoryController.java` | API lịch sử nghe |
| | `GenreController.java` | API danh sách thể loại |
| | `LyricsController.java` | API lời bài hát, cả người nghe lẫn nghệ sĩ |
| | `RecommendationController.java` | API gợi ý bài hát |
| `service/` | `SongService.java` | Nghiệp vụ người nghe, ghi lượt nghe, danh sách thể loại |
| | `ArtistSongService.java` | Nghiệp vụ nghệ sĩ (kể cả canvas) |
| | `AdminSongService.java` | Nghiệp vụ quản trị |
| | `FileStorageService.java` | Lưu / kiểm tra / xóa file nhạc, ảnh, video |
| | `ListeningHistoryService.java` | Ghi (`@Async`) và đọc lịch sử nghe (MongoDB) |
| | `LyricsService.java` | Kiểm tra, chuẩn hóa, lưu, đọc lời bài hát |
| | `RecommendationService.java` | Thuật toán gợi ý, gọi AI, phương án dự phòng |
| `repository/` | `SongRepository.java` | Truy vấn bảng `songs` (MySQL) |
| | `GenreRepository.java` | Truy vấn bảng `genres` |
| | `SongLyricsRepository.java` | Truy vấn bảng `song_lyrics` |
| | `ListeningHistoryRepository.java` | Truy vấn collection `listening_history` (MongoDB) |
| `entity/` | `Song.java` | Bảng `songs` (có `genre`, `canvasUrl`) |
| | `Genre.java` | Bảng `genres` |
| | `SongLyrics.java` | Bảng `song_lyrics` |
| `document/` | `ListeningHistory.java` | Collection `listening_history` |
| `enums/` | `SongStatus.java` | `PENDING`, `APPROVED`, `REJECTED`, `HIDDEN`, `DELETED` |
| `mapper/` | `SongMapper.java` | `Song` → `SongResponse` / `SongManageResponse` / `PageResponse`, `Genre` → `GenreResponse` |
| `dto/song/` | `UploadSongRequest.java` | Dữ liệu đăng bài (form-data, có `genreId`) |
| | `UpdateSongRequest.java` | Sửa tên và người feat (JSON) |
| | `UpdateReleaseRequest.java` | Đổi lịch (JSON) |
| | `RejectSongRequest.java` | Lý do từ chối / gỡ (JSON) |
| | `SongResponse.java` | Bài hát cho người nghe (rút gọn) |
| | `SongManageResponse.java` | Bài hát cho nghệ sĩ / Admin (đầy đủ) |
| | `ArtistSummary.java` | `{ id, artistName }` của 1 nghệ sĩ |
| | `ArtistSongsResponse.java` | Trang nghệ sĩ: thông tin và danh sách bài |
| | `ListeningHistoryResponse.java` | `{ song, playedAt }` |
| | `GenreResponse.java` | `{ id, name }` của 1 thể loại |
| | `PageResponse.java` | Khung phân trang chung |
| `dto/lyrics/` | `LyricsRequest.java` | `{ content }` gửi lên khi lưu lời |
| | `LyricsResponse.java` | `{ songId, synced, content, lines, updatedAt }` |
| | `LyricLine.java` | `{ timeMs, text }` của 1 dòng lời |
| `dto/recommend/` | `RecommendApiResponse.java` | Đọc kết quả service AI Python trả về |

Các file dùng chung với module khác nhưng module Song phụ thuộc:

| File | Vai trò với module Song |
|---|---|
| `config/SecurityConfig.java` | Quy định API nào cần đăng nhập, bật `@PreAuthorize` |
| `config/WebMvcConfig.java` | Cho phép truy cập file qua đường dẫn `/uploads/**` |
| `security/JwtAuthenticationFilter.java` | Đọc token, kiểm tra phiên |
| `security/RateLimitFilter.java` | Giới hạn số request |
| `exception/GlobalExceptionHandler.java` | Chuyển mọi lỗi thành JSON thống nhất |
| `entity/User.java` | Artist chính và Artist feat đều là `User` |
| `repository/UserRepository.java` | Tìm nghệ sĩ để feat |
| `service/UserService.java` | Lấy user từ email trong token |
| `security/CustomUserDetailsService.java` | Chặn tài khoản không ACTIVE hoặc chưa được cho phép vào web (`accessStatus`) |

Module phụ thuộc vào module Song (dùng lại bài hát, không làm module Song thay đổi):

| File | Dùng gì của module Song |
|---|---|
| `service/PlaylistService.java`, `repository/PlaylistSongRepository.java` | `SongRepository.PUBLISHED_CONDITION`, `findPublishedById`, `findPublishedByIds`, `SongMapper.toSongResponse` (xem `docs/playlist.md`) |

### 5.3. Ai gọi ai

| Class | Gọi tới |
|---|---|
| `SongController` | `SongService` |
| `SongService` | `SongRepository`, `UserRepository`, `GenreRepository` (MySQL), Redis (chống đếm trùng lượt nghe), `ListeningHistoryService` (`@Async`) |
| `GenreController` | `SongService.getGenres` → `GenreRepository` |
| `ArtistSongController` | `ArtistSongService`, `UserService` (lấy id từ email) |
| `ArtistSongService` | `SongRepository`, `UserRepository`, `GenreRepository`, `FileStorageService` (ổ đĩa) |
| `AdminSongController` | `AdminSongService` |
| `AdminSongService` | `SongRepository` |
| `LyricsController` | `LyricsService`, `UserService` |
| `LyricsService` | `SongLyricsRepository`, `SongRepository`, `UserRepository`, `SongService.getPublishedSong` |
| `RecommendationController` | `RecommendationService` |
| `RecommendationService` | `SongRepository`, `RecommendClient` (gọi service AI Python qua HTTP) |
| `ListeningHistoryController` | `ListeningHistoryService`, `UserService` |
| `ListeningHistoryService` | `ListeningHistoryRepository` (MongoDB), `SongRepository` (MySQL) |

Mọi Controller / Service trả bài hát đều qua `SongMapper` (đổi entity sang DTO trước khi trả về).

---

## 6. HÀNH TRÌNH CỦA 1 REQUEST

Lấy ví dụ: Artist gửi `PUT /api/artist/songs/15/hide` để ẩn bài 15.

1. **Tomcat** (cổng 8080) nhận request.
2. **CORS**: cho phép frontend ở domain khác gọi vào (dự án mở cho mọi origin).
3. **`JwtAuthenticationFilter`**:
   - Lấy token trong header `Authorization: Bearer ...`.
   - Kiểm tra chữ ký và hạn của token (24 giờ).
   - Đọc email và `sessionId` trong token.
   - Hỏi Redis: `sessionId` này có phải phiên mới nhất của email không? Không phải thì ghi nhận lỗi `Your session has ended...`, về sau trả 401.
   - Đọc user từ MySQL, kiểm tra tài khoản còn hoạt động (`ACTIVE`) và được phép vào web (`accessStatus = ACCEPT`). Không đạt thì về sau trả 401.
   - Hợp lệ: ghi nhận "người đang gọi là `mây@gmail.com`, role `ARTIST`".
4. **`RateLimitFilter`**: đếm số request của tài khoản này trong 60 giây (Redis). Quá 100 thì trả 429 ngay, dừng tại đây.
5. **`SecurityConfig`**: `/api/artist/**` không nằm trong danh sách công khai, nên bắt buộc đăng nhập. Chưa đăng nhập thì trả 401.
6. **`@PreAuthorize("hasRole('ARTIST')")`** trên `ArtistSongController`: không phải `ARTIST` thì trả 403.
7. **`ArtistSongController.hideSong(...)`**: lấy id của Artist từ email trong token, gọi `artistSongService.hideSong(artistId, 15)`.
8. **`ArtistSongService.hideSong`**:
   - Kiểm tra Artist còn hoạt động.
   - Tìm bài 15 của chính Artist này (không phải của ai khác). Không thấy / đã xóa thì ném lỗi `Song does not exist`.
   - Kiểm tra bài đang `APPROVED`. Không phải thì ném lỗi `Only approved songs can be hidden`.
   - Đổi `status` thành `HIDDEN`.
   - `songRepository.save(song)`: chạy `UPDATE songs ...` (`version` tăng 1).
9. **Controller** nhận `Song` đã lưu, gọi `SongMapper.toManageResponse(song)` ra `SongManageResponse`.
10. **Spring** tự đổi DTO thành JSON, trả 200.

**Nếu có lỗi ở bước 8:** Service ném `IllegalArgumentException("...")` → `GlobalExceptionHandler` bắt → trả 400 `{ "message": "..." }`. Controller không cần `try/catch`.

---

## 7. DỮ LIỆU: MYSQL, MONGODB VÀ Ổ ĐĨA

Module Song lưu dữ liệu ở 4 nơi, mỗi nơi 1 mục đích:

| Nơi | Lưu gì | Vì sao chọn nơi này |
|---|---|---|
| MySQL | Thông tin bài hát, quan hệ feat, thể loại, lời bài hát | Dữ liệu chính, cần quan hệ chặt chẽ, truy vấn phức tạp |
| MongoDB | Từng lượt nghe (lịch sử) | Dữ liệu nhiều, chỉ ghi thêm, cấu trúc đơn giản, tự xóa sau 90 ngày |
| Redis | Khóa chống spam lượt nghe 30 giây | Dữ liệu tạm, tự hết hạn, cần cực nhanh |
| Ổ đĩa server | File `.mp3`, `.wav`, ảnh bìa, video canvas `.mp4` | File lớn, không nên nhét vào database |

### 7.1. Bảng `songs` (MySQL)

| Cột | Kiểu | Bắt buộc | Ý nghĩa |
|---|---|---|---|
| `id` | BIGINT, tự tăng | Có | Mã bài hát |
| `artist_id` | BIGINT → `users.id` | Có | Artist chính (chủ bài) |
| `genre_id` | BIGINT → `genres.id` | Không (trong database) | Thể loại. Bài đăng mới bắt buộc có; bài cũ đăng trước khi có tính năng có thể `NULL` |
| `title` | VARCHAR(150) | Có | Tên bài |
| `audio_url` | VARCHAR(255) | Có | Đường dẫn file nhạc, VD `/uploads/songs/audio/3f2a....mp3` |
| `cover_url` | VARCHAR(255) | Không | Đường dẫn ảnh bìa, có thể `NULL` |
| `canvas_url` | VARCHAR(255) | Không | Đường dẫn video canvas, VD `/uploads/songs/canvas/5d1e....mp4`, có thể `NULL` |
| `duration_seconds` | INT | Có | Thời lượng (giây), server tự đo từ file |
| `play_count` | BIGINT | Có | Lượt nghe, mặc định 0 |
| `status` | ENUM | Có | `PENDING` / `APPROVED` / `REJECTED` / `HIDDEN` / `DELETED` |
| `release_at` | DATETIME | Không | Lịch phát hành. `NULL` = phát hành ngay khi được duyệt |
| `reject_reason` | VARCHAR(255) | Không | Lý do từ chối / gỡ |
| `created_at` | DATETIME | Có | Thời điểm đăng, không bao giờ đổi |
| `updated_at` | DATETIME | Có | Lần sửa gần nhất, tự cập nhật |
| `version` | BIGINT | Có | Số phiên bản, tự tăng mỗi lần sửa (xem mục 19) |

**Index (mục lục) để tìm nhanh:**

| Tên index | Cột | Phục vụ truy vấn |
|---|---|---|
| `idx_songs_status_release` | `status, release_at` | "Lấy bài APPROVED đã tới giờ phát hành" (người nghe) |
| `idx_songs_artist_status` | `artist_id, status` | "Lấy bài của Artist X" |

**Hai điểm đặc biệt trong entity `Song`:**

1. `play_count` được khai báo `updatable = false`. Nghĩa là khi gọi `songRepository.save(song)` (VD lúc Artist sửa tên), Hibernate không ghi đè cột này. Lượt nghe chỉ được tăng bằng 1 câu lệnh riêng `UPDATE songs SET play_count = play_count + 1`. Lý do: tránh trường hợp Artist sửa tên đúng lúc có người nghe, lượt nghe bị ghi đè bằng số cũ (xem mục 19).

2. `status` là kiểu **ENUM của MySQL** (Hibernate tự tạo). Nếu sau này thêm giá trị mới vào `SongStatus` trong Java, phải chạy tay câu lệnh `ALTER TABLE` trên cả máy local lẫn VPS:
   ```sql
   ALTER TABLE songs MODIFY COLUMN status
       ENUM('APPROVED','DELETED','HIDDEN','PENDING','REJECTED', 'GIÁ_TRỊ_MỚI') NOT NULL;
   ```
   Thiếu bước này, lưu bài với trạng thái mới sẽ lỗi `Data truncated for column 'status'`.
   Cẩn thận: câu lệnh phải liệt kê đủ mọi giá trị cũ, thiếu giá trị nào là mất giá trị đó.

### 7.2. Bảng `song_featured_artists` (MySQL)

Bảng trung gian cho quan hệ nhiều-nhiều: 1 bài có nhiều người feat, 1 nghệ sĩ được feat trong nhiều bài.

| Cột | Ý nghĩa |
|---|---|
| `song_id` → `songs.id` | Bài hát |
| `artist_id` → `users.id` | Nghệ sĩ được feat |

Ví dụ: bài 15 feat nghệ sĩ 12 và 13 → 2 dòng `(15, 12)` và `(15, 13)`.

### 7.2a. Bảng `genres` (MySQL)

Mỗi dòng = 1 thể loại nhạc.

| Cột | Kiểu | Bắt buộc | Ý nghĩa |
|---|---|---|---|
| `id` | BIGINT, tự tăng | Có | Mã thể loại |
| `name` | VARCHAR(50), UNIQUE | Có | Tên thể loại, không trùng |

- Có sẵn 25 thể loại, được thêm 1 lần bằng câu `INSERT` chạy tay trong MySQL (không có API thêm/sửa/xóa thể loại).
- Thêm thể loại mới sau này: chỉ cần chạy thêm 1 câu, không phải sửa code:
  ```sql
  INSERT INTO genres (name) VALUES ('Lofi');
  ```
- Vì sao dùng bảng mà không dùng enum như `SongStatus`? Danh sách thể loại có thể thêm bớt theo thời gian, code không cần biết từng giá trị. Dùng enum thì thêm 1 thể loại = sửa code, build lại, chạy `ALTER TABLE`.
- `id` của thể loại không theo thứ tự và có thể khác nhau giữa máy local và VPS → frontend không được viết cứng id.

### 7.2b. Bảng `song_lyrics` (MySQL)

Mỗi dòng = lời của 1 bài hát.

| Cột | Kiểu | Bắt buộc | Ý nghĩa |
|---|---|---|---|
| `id` | BIGINT, tự tăng | Có | Mã dòng |
| `song_id` | BIGINT → `songs.id`, UNIQUE | Có | Bài hát. UNIQUE → mỗi bài tối đa 1 bản lời |
| `content` | TEXT | Có | Nội dung lời đã chuẩn hóa (mục 15.4) |
| `updated_at` | DATETIME | Có | Lần lưu gần nhất (tự gán mỗi lần lưu) |

Vì sao tách bảng riêng mà không thêm cột `lyrics` vào `songs`?

- Lời bài hát dài (tới 10.000 ký tự). Mỗi lần lấy danh sách bài (rất thường xuyên) không cần tải lời theo.
- Quan hệ 1 - 1 (`@OneToOne`): 1 bài có 0 hoặc 1 bản lời.

### 7.3. Quan hệ giữa các bảng

Bảng `songs` là trung tâm của module. Các quan hệ:

| Từ bảng | Tới bảng | Qua cột | Kiểu quan hệ | Nghĩa |
|---|---|---|---|---|
| `songs` | `users` | `songs.artist_id` | Nhiều – một | Mỗi bài có đúng 1 nghệ sĩ hát chính, 1 nghệ sĩ có nhiều bài |
| `songs` | `genres` | `songs.genre_id` | Nhiều – một | Mỗi bài có 1 thể loại, 1 thể loại có nhiều bài |
| `song_featured_artists` | `songs`, `users` | `song_id`, `artist_id` | Nhiều – nhiều (bảng trung gian) | 1 bài feat nhiều nghệ sĩ, 1 nghệ sĩ được feat trong nhiều bài |
| `song_lyrics` | `songs` | `song_lyrics.song_id` (duy nhất) | Một – một (có thể không có) | Mỗi bài có tối đa 1 bản lời |
| `playlist_songs` | `songs` | `song_id` | Nhiều – một | Bài nằm trong playlist (module Playlist) |

MongoDB nằm riêng, không có khóa ngoại:

| Collection | Trường | Trỏ tới (chỉ là con số, database không kiểm tra) |
|---|---|---|
| `listening_history` | `userId` | `users.id` |
| | `songId` | `songs.id` |
| | `playedAt` | Thời điểm nghe |

### 7.4. Collection `listening_history` (MongoDB)

Mỗi lượt nghe được tính = 1 document:

```json
{
  "_id": "6710b2f9c1e4a52d8f3a9b01",
  "userId": 6,
  "songId": 15,
  "playedAt": "2026-10-15T10:40:12.000Z"
}
```

| Index | Định nghĩa | Mục đích |
|---|---|---|
| `idx_user_played_at` | `{ userId: 1, playedAt: -1 }` | Lấy nhanh các lượt nghe mới nhất của 1 người |
| `idx_played_at_ttl` | `playedAt`, hết hạn sau 90 ngày | MongoDB tự xóa lượt nghe cũ hơn 90 ngày |

Database: `myspotify_db` ở máy local, `myspotify_prod` trên VPS (tách riêng để dữ liệu test không lẫn dữ liệu thật). Index được Spring tự tạo khi khởi động (`spring.data.mongodb.auto-index-creation=true`).

> MongoDB lưu thời gian theo UTC nên nhìn trong Atlas sẽ thấy lệch 7 tiếng so với giờ Việt Nam. Khi đọc ra qua API, Spring tự đổi lại đúng giờ server. **Không phải lỗi.**

### 7.5. Redis

| Key | Giá trị | Sống bao lâu | Dùng để |
|---|---|---|---|
| `play:{songId}:{email}` | `"1"` | 30 giây | Đánh dấu "người này vừa nghe bài này", chặn tính lượt trùng |
| `rate:user:{email}` | Số đếm | 60 giây | Rate limit (dùng chung toàn hệ thống) |

### 7.6. Ổ đĩa

Mọi file nằm trong thư mục cấu hình `app.upload-dir`:

| Thư mục | Chứa | Ví dụ tên file |
|---|---|---|
| `<app.upload-dir>/songs/audio/` | File nhạc | `3f2a9c1e-7b4d-4e8a-9c21-5d6f7e8a9b0c.mp3`, `8c1d2e3f-....wav` |
| `<app.upload-dir>/songs/covers/` | Ảnh bìa | `9b1c4d7f-....jpg`, `a2b3c4d5-....webp` |
| `<app.upload-dir>/songs/canvas/` | Video canvas | `5d1e7a2b-....mp4` |

(Ảnh bìa playlist nằm ở `<app.upload-dir>/playlists/`, ảnh đại diện người dùng ở `<app.upload-dir>/avatars/` — của module khác.)

- Local: `app.upload-dir=uploads` (thư mục `uploads` trong project).
- VPS: `app.upload-dir=/home/myspotify/uploads`.
- Tên file luôn là **UUID ngẫu nhiên** + đuôi, không dùng tên gốc người dùng đặt.
- Database chỉ lưu đường dẫn (`/uploads/songs/audio/...`), không lưu nội dung file.

### 7.7. Liên kết với module Playlist

Bảng `playlist_songs` (module Playlist) có cột `song_id` là khóa ngoại trỏ tới `songs.id`. Hệ quả cho module Song:

| Tình huống | Ảnh hưởng tới playlist |
|---|---|
| Bài bị ẩn, bị gỡ, nghệ sĩ bị khóa | Bài tự biến mất khỏi mọi playlist (playlist chỉ hiện bài đang phát hành). Dòng trong `playlist_songs` vẫn giữ |
| Bài được hiện lại / mở khóa nghệ sĩ | Bài tự hiện lại đúng vị trí cũ trong playlist |
| Artist xóa bài (xóa mềm, `status = DELETED`) | Bài biến mất khỏi playlist; dòng `playlist_songs` vẫn còn (vẫn chiếm 1 chỗ trong giới hạn 200 bài/playlist) |
| Xóa hẳn 1 bài bằng SQL (`DELETE FROM songs`) | Phải xóa các dòng `playlist_songs` (và `song_lyrics`, `song_featured_artists`) của bài đó trước, nếu không MySQL báo lỗi khóa ngoại |

Câu SQL dọn trước khi xóa hẳn bài 15 (chỉ dùng khi thật sự cần):

```sql
DELETE FROM playlist_songs WHERE song_id = 15;
DELETE FROM song_lyrics WHERE song_id = 15;
DELETE FROM song_featured_artists WHERE song_id = 15;
DELETE FROM songs WHERE id = 15;
```

---

## 8. TRẠNG THÁI VÀ VÒNG ĐỜI BÀI HÁT

Đây là phần quan trọng nhất để hiểu module.

### 8.1. Năm trạng thái

| status | Nghĩa | Ai đưa bài vào trạng thái này |
|---|---|---|
| `PENDING` | Chờ Admin duyệt | Artist đăng bài; hoặc Artist sửa bài đang REJECTED |
| `APPROVED` | Đã duyệt | Admin duyệt; hoặc Artist hiện lại bài HIDDEN |
| `REJECTED` | Bị từ chối / bị gỡ, kèm lý do | Admin từ chối bài PENDING; hoặc Admin gỡ bài APPROVED / HIDDEN |
| `HIDDEN` | Artist tự ẩn | Artist ẩn bài APPROVED |
| `DELETED` | Đã xóa (xóa mềm) | Artist xóa bài |

### 8.2. Chuyển trạng thái

| Đang ở | Sự kiện | Ai làm | Chuyển sang |
|---|---|---|---|
| (chưa có) | Đăng bài | Artist | `PENDING` |
| `PENDING` | Duyệt | Admin | `APPROVED` |
| `PENDING` | Từ chối (bắt buộc lý do) | Admin | `REJECTED` |
| `REJECTED` | Sửa tên / người feat, đổi ảnh bìa hoặc đổi canvas | Artist | `PENDING` (tự gửi duyệt lại) |
| `APPROVED` | Ẩn | Artist | `HIDDEN` |
| `HIDDEN` | Hiện | Artist | `APPROVED` |
| `APPROVED` | Gỡ (bắt buộc lý do) | Admin | `REJECTED` |
| `HIDDEN` | Gỡ (bắt buộc lý do) | Admin | `REJECTED` |
| Bất kỳ, trừ `DELETED` | Xóa | Artist | `DELETED` |

- `APPROVED` và `HIDDEN` không bao giờ quay thẳng về `PENDING`: phải qua `REJECTED` (Admin gỡ) rồi Artist sửa bài.
- `DELETED` là điểm cuối, không quay lại được.

### 8.3. Bảng "ở trạng thái X thì được làm gì"

Được = được phép · Không = bị chặn (kèm message) · — = không áp dụng

| Hành động | PENDING | APPROVED (chưa tới lịch) | APPROVED (đã phát hành) | REJECTED | HIDDEN | DELETED |
|---|---|---|---|---|---|---|
| Artist sửa tên/feat | Được giữ PENDING | Được giữ APPROVED | Được giữ APPROVED | Được → PENDING | Được giữ HIDDEN | Không Song does not exist |
| Artist đổi ảnh | Được | Được | Được | Được → PENDING | Được | Không |
| Artist đổi canvas | Được | Được | Được | Được → PENDING | Được | Không |
| Artist gỡ canvas | Được | Được | Được | Được (vẫn REJECTED) | Được | Không |
| Artist thêm/sửa/xóa lời | Được | Được | Được | Được (vẫn REJECTED) | Được | Không |
| Artist đổi thể loại | Không (không có API) | Không | Không | Không | Không | Không |
| Artist đổi lịch | Được | Được | Không Cannot change the schedule of a released song | Được (vẫn REJECTED) | Không nếu đã từng phát hành | Không |
| Artist ẩn | Không Only approved songs can be hidden | Được → HIDDEN | Được → HIDDEN | Không | Không | Không |
| Artist hiện | Không Only hidden songs can be shown again | Không | Không | Không | Được → APPROVED | Không |
| Artist xóa | Được → DELETED | Được | Được | Được | Được | Không |
| Admin duyệt | Được → APPROVED | Không Only pending songs can be approved | Không | Không | Không | Không Song does not exist |
| Admin từ chối | Được → REJECTED | Không Only pending songs can be rejected | Không | Không | Không | Không |
| Admin gỡ | Không Only approved songs can be removed | Được → REJECTED | Được → REJECTED | Không | Được → REJECTED | Không |
| Người nghe thấy (kể cả lời, canvas, gợi ý, playlist) | Không | Không | Được | Không | Không | Không |

Ghi chú: đổi canvas, sửa lời bài hát ở bài đang APPROVED không cần duyệt lại (giống sửa tên, đổi ảnh — xem mục 25.1 dòng 3).

### 8.4. "Đã phát hành" — 3 điều kiện

Người nghe chỉ thấy bài khi **đủ cả 3** (hằng số `PUBLISHED_CONDITION` trong `SongRepository`):

1. status = `APPROVED`
2. `releaseAt` <= giờ hiện tại của server
3. Artist chính có `accountStatus = ACTIVE` và `role = ARTIST`

Điều kiện 3 có nghĩa: Admin khóa 1 nghệ sĩ → toàn bộ bài của nghệ sĩ đó biến mất ngay lập tức với người nghe. **Mở khóa** → bài xuất hiện lại, lượt nghe giữ nguyên. Không phải sửa từng bài.

Vì sao không có "công việc chạy ngầm" bật bài lên đúng giờ? Vì không cần: mỗi lần người nghe gọi API, server so `releaseAt` với giờ lúc đó. Tới giờ thì tự nhiên bài thỏa điều kiện 2.

### 8.5. Trường `released` trong API của Artist/Admin

Được tính trong `SongMapper.toManageResponse`:

```text
released = (status == APPROVED) && (releaseAt != null) && (releaseAt <= bây giờ)
```

Không lưu trong database, mỗi lần trả về lại tính mới.

Lưu ý: `released` không xét điều kiện 3 (Artist bị khóa). Bài của Artist bị khóa vẫn có thể `released = true` trong API quản trị nhưng người nghe không thấy.

| status | released | Ý nghĩa hiển thị |
|---|---|---|
| PENDING | false | Chờ duyệt |
| APPROVED | false | Đã lên lịch |
| APPROVED | true | Đã phát hành |
| REJECTED | false | Bị từ chối (xem `rejectReason`) |
| HIDDEN | false | Đã ẩn |

### 8.6. Vì sao "gỡ bài" lại dùng REJECTED mà không dùng DELETED?

- **DELETED** là Artist tự xóa, file bị xóa khỏi ổ đĩa, không khôi phục được.
- Admin gỡ thường vì vi phạm có thể sửa được (sai ảnh, khiếu nại...). Dùng **REJECTED + lý do** để Artist biết lý do và sửa lại, bài giữ nguyên file và lượt nghe.
- Nhờ vậy chỉ cần 1 cơ chế "bị từ chối → sửa → tự gửi duyệt lại" cho cả 2 trường hợp từ chối và gỡ.

### 8.7. Vì sao xóa là "xóa mềm"?

`DELETE /api/artist/songs/{id}` không xóa dòng trong bảng `songs`, chỉ đặt `status = DELETED` (nhưng có xóa file nhạc, ảnh bìa, canvas trên ổ đĩa). Lý do:

- Admin vẫn tra cứu được (`?status=DELETED`) khi có khiếu nại.
- Lịch sử nghe trong MongoDB vẫn trỏ tới `songId` cũ mà không lỗi (bài DELETED tự bị lọc khỏi kết quả).
- Không phải xử lý dây chuyền xóa các bảng `song_featured_artists`, `song_lyrics`, `playlist_songs` (đều có khóa ngoại trỏ tới bài).

---

## 9. LUỒNG NGHIỆP VỤ CỦA ARTIST

Mọi API ở phần này:

- Đường dẫn bắt đầu bằng `/api/artist`.
- Bắt buộc token của tài khoản **ARTIST** (`@PreAuthorize("hasRole('ARTIST')")`). USER, ADMIN gọi → 403.
- Controller: `ArtistSongController`. Service: `ArtistSongService`.
- Id của Artist luôn lấy từ token, không bao giờ lấy từ URL hay body → không giả mạo được thành Artist khác.

### 9.0. Hai kiểm tra chung ở đầu mọi thao tác

**a) Artist còn hoạt động** (`getArtist`): role phải là ARTIST và tài khoản ACTIVE.
Không đạt → 400 `"Only active artists can manage songs"`.
(Thực tế tài khoản bị khóa đã bị chặn từ bước JWT, đây là lớp phòng thủ thứ 2.)

**b) Bài phải là của mình** (`getMySong`): tìm bài bằng cả 2 điều kiện `id = songId AND artist_id = id của tôi` (`findByIdAndArtistId`).

- Bài không tồn tại → 400 `"Song does not exist"`
- Bài của người khác → cũng 400 `"Song does not exist"`
- Bài đã DELETED → cũng 400 `"Song does not exist"`

Vì sao không trả "Bạn không có quyền" khi bài của người khác? Vì như vậy kẻ xấu sẽ biết "bài id 15 có tồn tại", rồi dò từng id để đoán dữ liệu. Trả chung 1 message → không lộ gì.

### 9.1. UC26 — Đăng bài hát

**API:** `POST /api/artist/songs` · **Body:** `multipart/form-data`

| Key | Bắt buộc | Kiểm tra ở DTO (`UploadSongRequest`) | Kiểm tra ở Service |
|---|---|---|---|
| `title` | Có | `@NotBlank`, tối đa 150 ký tự | Cắt dấu cách 2 đầu (`trim`) |
| `genreId` | Có | `@NotNull`, phải là số | Thể loại phải tồn tại trong bảng `genres` (mục 13) |
| `audio` | Có | `@NotNull` | Đuôi `.mp3`/`.wav`, dung lượng, file nhạc thật, đo thời lượng |
| `cover` | Không | — | JPG/PNG/WEBP, ≤ 2MB, ảnh thật |
| `featuredArtistIds` | Không | Tối đa 5 phần tử | Bỏ trùng, bỏ ô trống, không tự feat, phải là Artist đang hoạt động |
| `releaseAt` | Không | Đúng định dạng `yyyy-MM-ddTHH:mm:ss` | Phải ở tương lai |

**Các bước xử lý** (`ArtistSongService.uploadSong`) — thứ tự rất quan trọng:

1. Kiểm tra Artist còn hoạt động.
2. Kiểm tra `releaseAt` ở tương lai (nếu có).
3. Kiểm tra danh sách feat hợp lệ.
4. Kiểm tra thể loại: `genreId` có trong bảng `genres`.

   4 bước trên chỉ đọc database, chưa lưu file nào. Sai ở đây thì báo lỗi ngay, không tốn công lưu file rồi phải xóa.
5. Lưu file nhạc xuống ổ đĩa (đã kiểm tra đuôi và dung lượng).
6. Trong khối `try`:
   - Đo thời lượng file nhạc (file hỏng / giả thì lỗi).
   - Nếu có ảnh bìa: kiểm tra và lưu ảnh.
   - Tạo `Song`: `status = PENDING`, `playCount = 0`, `genre = ...`.
   - Lưu vào MySQL.
7. Khối `catch` (bất kỳ lỗi nào ở bước 6): xóa file nhạc và ảnh vừa lưu, rồi báo lỗi.
8. Trả về `SongManageResponse`.

Canvas và lời bài hát không gửi lúc đăng bài. Đăng xong, Artist thêm bằng API riêng (mục 14, 15).

**Vì sao cần `try/catch` dọn file?** Nếu file nhạc đã lưu mà ảnh bìa bị lỗi (VD ảnh GIF), không dọn thì file nhạc nằm "mồ côi" trên ổ đĩa mãi mãi, không bài nào trỏ tới, chiếm dung lượng VPS.

**Quy tắc feat chi tiết** (`loadFeaturedArtists`):

```text
Đầu vào: [12, 12, null, 13]
 1. Bỏ trùng            → {12, 13, null}
 2. Bỏ null             → {12, 13}
 3. Quá 5 người?        → lỗi "Maximum 5 featured artists"
 4. Có chính mình?      → lỗi "You cannot feature yourself"
 5. Tìm trong database:
      người nào không phải ARTIST hoặc bị khóa → lỗi "Featured artist is not available: <id>"
 6. Tìm thấy ít hơn số id gửi lên → lỗi "Some featured artists do not exist"
Kết quả: tập 2 nghệ sĩ 12, 13
```

**Kết quả thành công:**

```json
{
  "id": 15, "title": "Chiều Mưa",
  "audioUrl": "/uploads/songs/audio/3f2a9c1e-....mp3",
  "coverUrl": "/uploads/songs/covers/9b1c4d7f-....jpg",
  "canvasUrl": null,
  "durationSeconds": 215, "playCount": 0,
  "status": "PENDING", "released": false,
  "releaseAt": "2026-12-24T20:00:00", "rejectReason": null,
  "artistId": 5, "artistName": "Mây Chiều",
  "featuredArtists": [ { "id": 12, "artistName": "Sóng Nhỏ" } ],
  "genreId": 5, "genreName": "Ballad",
  "createdAt": "2026-10-15T16:30:00", "updatedAt": "2026-10-15T16:30:00"
}
```

Đầy đủ các trường của `SongManageResponse`: `id`, `title`, `audioUrl`, `coverUrl`, `canvasUrl`, `durationSeconds`, `playCount`, `status`, `released`, `releaseAt`, `rejectReason`, `artistId`, `artistName`, `featuredArtists`, `genreId`, `genreName`, `createdAt`, `updatedAt`.

**Lỗi có thể gặp:**

| Tình huống | Kết quả |
|---|---|
| Thiếu / rỗng title | 400 `Title is required` |
| Title > 150 ký tự | 400 `Title must not exceed 150 characters` |
| Thiếu `genreId` (hoặc sai tên key, VD `genre_id`) | 400 `Genre is required` |
| `genreId` không phải số | 400 `Invalid value for genreId` |
| `genreId` không tồn tại | 400 `Genre does not exist` |
| Thiếu file nhạc | 400 `Audio file is required` |
| Đuôi không phải mp3/wav | 400 `Only MP3 or WAV files are allowed` |
| MP3 > 20MB / WAV > 100MB | 400 `MP3 file must not exceed 20MB` / `WAV file must not exceed 100MB` |
| File vượt giới hạn upload tổng (100MB/file, 110MB/request) | 413 `File is too large` |
| File giả (txt đổi đuôi) / hỏng | 400 `Invalid or corrupted audio file` |
| Ảnh sai định dạng | 400 `Only JPG, PNG or WEBP images are allowed` |
| Ảnh > 2MB | 400 `Image must not exceed 2MB` |
| Ảnh giả | 400 `Invalid or corrupted image file` |
| releaseAt sai định dạng | 400 `Invalid value for releaseAt` |
| releaseAt ở quá khứ | 400 `Release time must be in the future` |
| Feat sai | 400 (xem quy tắc feat ở trên) |

### 9.2. UC28 — Bài hát của tôi

**API:** `GET /api/artist/songs`

- Trả về **mảng** (không phân trang) mọi bài mình là Artist chính, trừ DELETED.
- Sắp xếp: đăng mới nhất ở đầu (`createdAt` giảm dần).
- Mỗi phần tử là `SongManageResponse` đầy đủ: có `status`, `released`, `rejectReason`, `canvasUrl`, `genreId`, `genreName`.
- Bài mình **được feat** (của người khác) không nằm ở đây — xem ở trang nghệ sĩ (UC25).

Truy vấn: `findByArtistIdAndStatusNotOrderByCreatedAtDesc(artistId, DELETED)`.

### 9.3. UC37 — Tìm nghệ sĩ để feat

**API:** `GET /api/artist/search-artists?keyword=Sóng`

Dùng khi Artist gõ tên trong ô "Mời hát cùng" để lấy `id` đưa vào `featuredArtistIds`.

Quy tắc:

- `keyword` rỗng / toàn dấu cách → trả `[]` luôn (không truy vấn database).
- Tìm `artistName` chứa keyword, không phân biệt hoa thường.
- Chỉ nghệ sĩ role ARTIST + đang ACTIVE.
- **Loại chính mình** ra khỏi kết quả.
- Tối đa 10 kết quả.

Kết quả: `[ { "id": 12, "artistName": "Sóng Nhỏ" } ]`

### 9.4. UC29 — Sửa tên và danh sách feat

**API:** `PUT /api/artist/songs/{songId}` · **Body JSON:**

```json
{ "title": "Chiều Mưa (Acoustic)", "featuredArtistIds": [12] }
```

Các bước:

1. Kiểm tra Artist hoạt động
2. Tìm bài của chính mình (`getMySong`)
3. Đặt title mới (đã trim)
4. Đặt danh sách feat mới (cùng quy tắc như lúc đăng bài)
5. Nếu bài đang `REJECTED` → chuyển `PENDING` + xóa `rejectReason` (`resubmitIfRejected`)
6. Lưu

> **Cẩn thận:** `featuredArtistIds` thay thế hoàn toàn danh sách cũ. Không gửi trường này hoặc gửi `[]` = bỏ hết feat. Frontend muốn giữ feat cũ phải gửi lại đủ id cũ.

**Sửa bài đang APPROVED (đã phát hành)** → vẫn APPROVED, không cần duyệt lại, người nghe thấy tên mới ngay. (Đây là quyết định thiết kế hiện tại, xem mục 25.)

**Không đổi được thể loại.** `UpdateSongRequest` không có trường `genreId`; gửi kèm thì server bỏ qua. Lý do: thể loại ảnh hưởng tới trang Genres và thuật toán gợi ý; cho đổi tùy ý dễ bị lợi dụng để "chen" bài vào thể loại đang hot. Muốn đổi thể loại → xóa bài và đăng lại.

### 9.5. UC30 — Đổi ảnh bìa

**API:** `PUT /api/artist/songs/{songId}/cover` · **Body:** form-data, key `cover`

Các bước:

1. Kiểm tra Artist, tìm bài của mình.
2. Ghi nhớ đường dẫn ảnh cũ.
3. Lưu ảnh mới xuống ổ đĩa (kiểm tra định dạng, dung lượng, ảnh thật).
4. Trong khối `try`:
   - Đặt `coverUrl` = ảnh mới.
   - Nếu đang `REJECTED` thì chuyển `PENDING` (gửi duyệt lại).
   - Lưu database.
   - Lưu xong mới xóa ảnh cũ khỏi ổ đĩa.
5. Khối `catch`: xóa ảnh mới vừa lưu, giữ nguyên ảnh cũ.

Vì sao lưu database xong mới xóa ảnh cũ? Nếu xóa ảnh cũ trước mà lưu database thất bại → bài trỏ tới ảnh cũ đã mất → ảnh bìa bị vỡ. Làm theo thứ tự này thì lỗi ở bất kỳ bước nào, bài vẫn luôn có 1 ảnh hợp lệ.

### 9.6. UC31 — Đổi lịch phát hành

**API:** `PUT /api/artist/songs/{songId}/release` · **Body JSON:**

```json
{ "releaseAt": "2026-12-24T20:00:00" }      ← đặt / đổi lịch
{ "releaseAt": null }                       ← bỏ lịch
```

Các bước (`updateReleaseSchedule`):

1. Kiểm tra Artist, tìm bài của mình.
2. Bài đã phát hành thì báo lỗi `Cannot change the schedule of a released song`. "Đã phát hành" ở đây là: `APPROVED` hoặc `HIDDEN`, và `releaseAt` đã qua.
3. `releaseAt` (nếu có) phải ở tương lai.
4. Đặt giờ phát hành:
   - Gửi `releaseAt = null` và bài đã từng được duyệt (`APPROVED` / `HIDDEN`): `releaseAt` = bây giờ (phát hành ngay lập tức).
   - Các trường hợp khác: `releaseAt` = giá trị gửi lên (có thể `null`).
5. Lưu.

Bảng tình huống:

| Bài đang | Gửi | Kết quả |
|---|---|---|
| PENDING | ngày tương lai | Lưu lịch. Duyệt xong chờ tới giờ |
| PENDING | `null` | `releaseAt = null`. Duyệt xong phát hành ngay |
| APPROVED chưa tới lịch | ngày tương lai khác | Đổi lịch |
| APPROVED chưa tới lịch | `null` | Phát hành ngay bây giờ |
| APPROVED đã phát hành | bất kỳ | 400 `Cannot change the schedule of a released song` |
| HIDDEN đã từng phát hành | bất kỳ | 400 (như trên) |
| REJECTED | ngày tương lai | Đổi lịch, vẫn REJECTED (đổi lịch không gửi duyệt lại) |

**Vì sao không cho đổi lịch bài đã phát hành?** Bài đã công khai, đã có người nghe. Cho đổi sang tương lai = bài đột nhiên biến mất với mọi người, gây khó hiểu. Muốn tạm cất bài thì dùng ẩn bài.

Lưu ý định dạng: endpoint này nhận **JSON** nên ngày sai định dạng trả `"Invalid request data"` (khác với form-data ở UC26 trả `"Invalid value for releaseAt"`).

### 9.7. UC32 — Ẩn và hiện bài

**Ẩn:** `PUT /api/artist/songs/{songId}/hide` (không body)

- Chỉ bài **APPROVED** (kể cả chưa tới lịch) → HIDDEN.
- Khác → 400 `Only approved songs can be hidden`.
- Bài ẩn biến mất khỏi: danh sách, tìm kiếm, chi tiết, trang nghệ sĩ, lịch sử nghe. Không ghi được lượt nghe mới.
- **Lượt nghe giữ nguyên.**

**Hiện:** `PUT /api/artist/songs/{songId}/show` (không body)

- Chỉ bài **HIDDEN** → APPROVED.
- Khác → 400 `Only hidden songs can be shown again`.
- Bài bị Admin gỡ (REJECTED) không dùng "hiện" để lấy lại được — phải sửa bài để gửi duyệt lại.

**Ẩn khác xóa thế nào?**

| | Ẩn | Xóa |
|---|---|---|
| Khôi phục được | Có (hiện lại) | Không |
| File nhạc, ảnh | Giữ nguyên | Bị xóa khỏi ổ đĩa |
| Lượt nghe | Giữ | Mất cùng bài |
| Artist còn thấy trong "Bài hát của tôi" | Có | Không |

### 9.8. UC33 — Xóa bài

**API:** `DELETE /api/artist/songs/{songId}`
**Kết quả:** `{ "message": "Song has been deleted" }`

Các bước:

1. Kiểm tra Artist, tìm bài của mình (bài đã `DELETED` → `Song does not exist`)
2. status = `DELETED`, lưu database
3. Xóa file nhạc, ảnh bìa và video canvas khỏi ổ đĩa

Được xóa ở **mọi trạng thái** (trừ đã DELETED). Không có bước xác nhận ở backend — frontend nên hỏi lại "Bạn chắc chắn muốn xóa?" trước khi gọi.

Thứ tự lưu database trước, xóa file sau để: nếu lưu database lỗi thì file vẫn còn, bài vẫn dùng được bình thường.

Những thứ không bị xóa theo (vì bài chỉ bị xóa mềm):

- Dòng lời bài hát trong `song_lyrics` (không ai đọc được nữa vì bài đã DELETED).
- Các dòng trong `playlist_songs` (bài tự biến mất khỏi playlist).
- Lịch sử nghe trong MongoDB (tự bị lọc lúc đọc, tự xóa sau 90 ngày).

### 9.9. Đổi / gỡ canvas

**API:** `PUT /api/artist/songs/{songId}/canvas` (form-data, key `canvas`) và `DELETE /api/artist/songs/{songId}/canvas`.
Chi tiết đầy đủ ở mục 14.

### 9.10. Lời bài hát

**API:** `GET` / `PUT` / `DELETE /api/artist/songs/{songId}/lyrics`.
Chi tiết đầy đủ ở mục 15.

---

## 10. LUỒNG NGHIỆP VỤ CỦA ADMIN

Mọi API ở phần này:

- Đường dẫn bắt đầu bằng `/api/admin/songs`.
- Bắt buộc token **ADMIN**. USER / ARTIST gọi → 403.
- Controller: `AdminSongController`. Service: `AdminSongService`.
- Admin không cần là chủ bài. Bài DELETED được coi như không tồn tại với mọi thao tác (trừ xem danh sách lọc DELETED).

### 10.1. UC34 — Danh sách bài

**API:** `GET /api/admin/songs?status=PENDING&page=0&size=20`

| Tham số | Bắt buộc | Mặc định | Ghi chú |
|---|---|---|---|
| `status` | Không | (không lọc) | `PENDING`, `APPROVED`, `REJECTED`, `HIDDEN`, `DELETED` — viết hoa |
| `page` | Không | 0 | Trang đầu là 0 |
| `size` | Không | 20 | Server ép về khoảng 1–50 |

- Không truyền `status` → mọi bài trừ DELETED.
- `status=DELETED` → xem riêng các bài đã bị xóa.
- Sắp xếp: đăng mới nhất ở đầu.
- `status` sai (VD `pending` viết thường, `ABC`) → 400 `Invalid parameter: status`.

Cách dùng thực tế: Admin mở trang "Chờ duyệt" = `?status=PENDING`.

### 10.2. UC35 — Duyệt bài

**API:** `PUT /api/admin/songs/{songId}/approve` (không body)

Các bước (`approveSong`):

1. Tìm bài (không có / `DELETED` → `Song does not exist`)
2. Bài phải đang `PENDING` → không thì `Only pending songs can be approved`
3. Artist chính phải còn `ACTIVE` và là `ARTIST` → không thì `Artist account is not active`
4. Nếu `releaseAt = null` → `releaseAt` = bây giờ (phát hành ngay)
   - Nếu `releaseAt` có giá trị → giữ nguyên (kể cả khi đã qua → phát hành ngay)
5. Xóa `rejectReason` (bài từng bị từ chối giờ được duyệt thì lý do cũ không còn ý nghĩa)
6. status = `APPROVED`, lưu

Vì sao gán `releaseAt = bây giờ` khi Artist không hẹn lịch? Để danh sách người nghe sắp xếp theo `releaseAt` (mới phát hành lên đầu) luôn có giá trị để so sánh, và để biết chính xác bài phát hành lúc nào.

### 10.3. UC35 — Từ chối bài

**API:** `PUT /api/admin/songs/{songId}/reject` · **Body:** `{ "reason": "Ảnh bìa không phù hợp" }`

- Chỉ áp dụng bài **PENDING** → REJECTED, lưu lý do (đã trim).
- Bài không phải PENDING → 400 `Only pending songs can be rejected`.
- `reason` bắt buộc, không toàn dấu cách, tối đa 255 ký tự (`RejectSongRequest`).

**Vì sao bắt buộc lý do?** Không có lý do, Artist không biết sai ở đâu → gửi lại y nguyên → Admin lại từ chối → vòng lặp vô ích.

### 10.4. UC36 — Gỡ bài đã duyệt

**API:** `PUT /api/admin/songs/{songId}/remove` · **Body:** `{ "reason": "Vi phạm bản quyền" }`

- Chỉ áp dụng bài **APPROVED** (đã hoặc chưa tới lịch) hoặc **HIDDEN** → **REJECTED** + lý do.
- Khác → 400 `Only approved songs can be removed`.
- Dùng chung DTO `RejectSongRequest` với từ chối.

**Vì sao gỡ được cả bài HIDDEN?** Artist có thể ẩn bài vi phạm để "né", định sau này hiện lại. Admin phải gỡ được để bài không thể tự hiện lại.

**Reject và Remove khác nhau thế nào?**

| | Reject | Remove |
|---|---|---|
| Áp dụng cho | PENDING (chưa từng công khai) | APPROVED / HIDDEN (đã duyệt) |
| Trạng thái sau | REJECTED | REJECTED |
| Cần lý do | Có | Có |
| Artist sửa lại | Tự gửi duyệt lại | Tự gửi duyệt lại |

Tách thành 2 API để Admin không vô tình gỡ nhầm bài đang công khai khi chỉ định từ chối bài mới.

---

## 11. LUỒNG NGHIỆP VỤ CỦA NGƯỜI NGHE

Mọi API ở phần này:

- Đường dẫn `/api/songs/...`. Controller: `SongController`. Service: `SongService`.
- **Không giới hạn role** nhưng **phải đăng nhập** (không token → 401).
- Chỉ làm việc với bài **đã phát hành** (mục 8.4).
- Trả về `SongResponse` — bản rút gọn, không có `status`, `rejectReason`, `createdAt`, `updatedAt`, `version`.

`SongResponse`:

```json
{
  "id": 15,
  "title": "Chiều Mưa",
  "audioUrl": "/uploads/songs/audio/3f2a9c1e-....mp3",
  "coverUrl": "/uploads/songs/covers/9b1c4d7f-....jpg",
  "canvasUrl": "/uploads/songs/canvas/5d1e7a2b-....mp4",
  "durationSeconds": 215,
  "playCount": 1024,
  "releaseAt": "2026-12-24T20:00:00",
  "artistId": 5,
  "artistName": "Mây Chiều",
  "featuredArtists": [ { "id": 12, "artistName": "Sóng Nhỏ" } ],
  "genreId": 5,
  "genreName": "Ballad"
}
```

| Trường | Kiểu | Có thể null | Ghi chú |
|---|---|---|---|
| `id` | số | Không | |
| `title` | chuỗi | Không | |
| `audioUrl` | chuỗi | Không | Đường dẫn tương đối, ghép Base URL để phát |
| `coverUrl` | chuỗi | Có | Không có ảnh → frontend hiện ảnh mặc định |
| `canvasUrl` | chuỗi | Có | Video canvas, `null` = không có canvas (mục 14) |
| `durationSeconds` | số | Không | Server tự đo từ file |
| `playCount` | số | Không | |
| `releaseAt` | chuỗi | Không | Giờ Việt Nam |
| `artistId`, `artistName` | số, chuỗi | Không | Artist chính |
| `featuredArtists` | mảng `{ id, artistName }` | Không (có thể `[]`) | Người feat còn hoạt động |
| `genreId`, `genreName` | số, chuỗi | Có | Thể loại. Bài cũ đăng trước khi có tính năng có thể `null` |

`featuredArtists` tự động bỏ những người feat đã bị khóa hoặc mất quyền Artist, và được sắp theo `id` tăng dần (`SongMapper.activeFeaturedArtists`).

`SongResponse` này dùng chung ở mọi nơi trả bài hát cho người nghe: danh sách, tìm kiếm, chi tiết, trang nghệ sĩ, lịch sử nghe, gợi ý, playlist → frontend chỉ cần 1 component hiển thị bài.

### 11.1. UC20 — Danh sách bài đã phát hành

**API:** `GET /api/songs?genreId=5&page=0&size=20`

| Tham số | Bắt buộc | Mặc định | Ghi chú |
|---|---|---|---|
| `genreId` | Không | (không lọc) | Chỉ lấy bài thuộc thể loại này. Không gửi = mọi thể loại |
| `page` | Không | 0 | Bắt đầu từ 0 |
| `size` | Không | 20 | Server ép về khoảng 1–50 |

- Sắp xếp: mới phát hành lên đầu (`releaseAt` giảm dần).
- Kết quả dạng `PageResponse` (mục 21).
- `genreId` không tồn tại → 200 với `content: []` (không báo lỗi).
- `genreId=abc` → 400 `Invalid parameter: genreId`.
- Dùng cho trang chủ (không gửi `genreId`) và trang **Genres → 1 thể loại** (có `genreId`, mục 13).

### 11.2. UC21 — Tìm kiếm

**API:** `GET /api/songs/search?keyword=may chieu&page=0&size=20`

Tìm `keyword` (khớp 1 phần, không phân biệt hoa thường) ở 3 nơi:

1. Tên bài
2. Nghệ danh Artist chính
3. Nghệ danh Artist feat (chỉ người feat đang hoạt động)

- Keyword rỗng / không gửi → trả kết quả giống hệt UC20.
- Keyword được trim trước khi tìm.
- 1 bài khớp nhiều điều kiện chỉ xuất hiện 1 lần (truy vấn dùng `DISTINCT`).

Câu truy vấn (rút gọn, JPQL):

```sql
SELECT DISTINCT s FROM Song s LEFT JOIN s.featuredArtists f
WHERE <đã phát hành>
  AND (   LOWER(s.title)             LIKE %keyword%
   OR LOWER(s.artist.artistName) LIKE %keyword%
   OR (LOWER(f.artistName)       LIKE %keyword% AND f đang hoạt động))
```

Dùng `LEFT JOIN` (không phải `JOIN`) để bài không có feat vẫn được tìm theo tên.

### 11.3. UC22 — Chi tiết bài

**API:** `GET /api/songs/{songId}`

Bài không tồn tại / chưa duyệt / chưa tới lịch / bị ẩn / bị gỡ / đã xóa / Artist bị khóa → đều 400 `Song does not exist`. Cố ý gộp chung để không lộ thông tin (mục 9.0, ý b).

### 11.4. UC23 — Nghe nhạc

**Không có API riêng.** Frontend ghép địa chỉ server + `audioUrl` rồi đưa vào thẻ audio:

```html
<audio controls src="http://157.66.100.87:8080/uploads/songs/audio/3f2a9c1e-....mp3"></audio>
```

- File được phục vụ trực tiếp bởi `WebMvcConfig` (`/uploads/**` → thư mục `app.upload-dir`).
- `/uploads/**` **không cần token** (trình duyệt không gắn được header Authorization vào thẻ `<audio>`).
- Hỗ trợ tua nhạc: trình duyệt gửi header `Range`, server trả 206 Partial Content với đúng đoạn được yêu cầu, không phải tải lại cả file.
- Có cache 1 giờ (`setCachePeriod(3600)`).
- `/uploads/**` không bị tính vào rate limit.

> Đánh đổi: ai có đường dẫn file đều tải được file. Vì tên file là UUID ngẫu nhiên nên không đoán được, chấp nhận được với phạm vi dự án.

### 11.5. UC24 — Ghi nhận lượt nghe

**API:** `POST /api/songs/{songId}/play` (không body)
**Kết quả:** luôn `200 { "message": "Play recorded" }` nếu bài đã phát hành.

Frontend gọi 1 lần khi người dùng bắt đầu phát bài.

Các bước (`SongService.play`):

1. Bài phải đang phát hành, không thì trả 400 `Song does not exist`.
2. Hỏi Redis: `SET "play:{songId}:{email}" = "1"` chỉ khi khóa chưa có, sống 30 giây.
   - Đặt được (khóa chưa có): lượt này được tính.
   - Khóa đã có sẵn (người này vừa nghe bài này chưa tới 30 giây trước): bỏ qua.
   - Redis lỗi: vẫn tính (fail-open, xem bên dưới).
3. Nếu được tính:
   - `UPDATE songs SET play_count = play_count + 1 WHERE id = songId`.
   - Giao việc ghi 1 document vào MongoDB `listening_history` cho thread khác (`@Async`, mục 12.3).
4. Trả 200 `Play recorded` (cả khi bị bỏ qua).

**Giải thích từng quyết định:**

| Quyết định | Lý do |
|---|---|
| Key Redis gồm cả `songId` và `email` | Chặn riêng từng người, từng bài. Lan nghe bài A không ảnh hưởng Lan nghe bài B, không ảnh hưởng Minh nghe bài A |
| `SET ... NX` (chỉ đặt khi chưa có) | Kiểm tra + đặt trong 1 lệnh nguyên tử. Nếu tách làm 2 bước "kiểm tra rồi đặt", 2 request đến cùng lúc đều thấy "chưa có" → tính 2 lượt |
| Hết hạn 30 giây | Đủ để chặn spam bấm liên tục, vẫn cho phép nghe lại bài yêu thích |
| `UPDATE ... play_count + 1` thay vì đọc lên, cộng 1, lưu lại | Đọc-cộng-lưu: 2 người nghe cùng lúc, cả 2 đọc được 100, cùng lưu 101 → mất 1 lượt. Câu UPDATE cộng thẳng trong database thì không bao giờ mất |
| Luôn trả 200 kể cả bị bỏ qua | Không cho kẻ gian biết "đang bị chặn", không dò được quy luật 30 giây |
| Redis lỗi vẫn tính | Ưu tiên chức năng chính chạy được. Mất chống spam vài phút ít hại hơn là không ai nghe nhạc được |
| Ghi lịch sử chỉ khi lượt được tính | Bấm play 10 lần trong 30 giây không tạo 10 dòng lịch sử |

### 11.6. UC25 — Trang nghệ sĩ

**API:** `GET /api/songs/artists/{artistId}?page=0&size=20`

Kết quả (`ArtistSongsResponse`):

```json
{
  "artistId": 5,
  "artistName": "Mây Chiều",
  "bio": "Ballad nhẹ nhàng cho buổi chiều.",
  "avatarUrl": "/uploads/avatars/7c2e.jpg",
  "songs": { "content": [ ...SongResponse... ], "page": 0, "size": 20, "totalElements": 12, "totalPages": 1 }
}
```

- `artistId` không phải ARTIST hoặc bị khóa → 400 `Artist does not exist`.
- `songs` gồm bài nghệ sĩ là **Artist chính HOẶC được feat**, chỉ bài đã phát hành, mới phát hành lên đầu.
- Gộp 2 phần trong 1 API để frontend chỉ gọi 1 lần là vẽ được cả trang. Chuyển trang bài hát thì gọi lại với `page` khác (phần thông tin nghệ sĩ trả lại giống hệt).
- Đường dẫn `/api/songs/artists/...` (có chữ s) là của người nghe, khác `/api/artist/...` (không s) là API quản lý của Artist.

### 11.7. Các chức năng nghe nhạc khác

| Chức năng | API | Chi tiết |
|---|---|---|
| Danh sách 25 thể loại (trang Genres, form đăng bài) | `GET /api/genres` | Mục 13 |
| Xem canvas khi phát bài | Không có API riêng — dùng `canvasUrl` trong `SongResponse` | Mục 14 |
| Xem lời bài hát | `GET /api/songs/{songId}/lyrics` | Mục 15 |
| Phát tiếp khi hết bài | `GET /api/songs/{songId}/recommendations` | Mục 16.2 |
| "Thêm từ nghệ sĩ này" | `GET /api/songs/{songId}/recommendations/artist` | Mục 16.3 |
| Gợi ý theo thể loại yêu thích | `GET /api/recommendations/genres` | Mục 16.4 |
| Thêm bài vào playlist | `POST /api/playlists/{playlistId}/songs/{songId}` | `docs/playlist.md` |

---

## 12. LỊCH SỬ NGHE GẦN ĐÂY (MONGODB)

### 12.1. Chức năng

**API:** `GET /api/users/me/history` (không tham số, mọi role, phải đăng nhập)

Trả mảng tối đa 10 bài khác nhau người dùng nghe gần nhất, mới nhất ở đầu:

```json
[
  { "song": { ...SongResponse... }, "playedAt": "2026-10-15T17:40:12" },
  { "song": { ...SongResponse... }, "playedAt": "2026-10-15T17:35:03" }
]
```

`me` trong đường dẫn = người đang đăng nhập (lấy từ token). URL không có userId → không ai xem được lịch sử người khác.

### 12.2. Vì sao dùng MongoDB thay vì MySQL?

| Đặc điểm của lịch sử nghe | Phù hợp MongoDB vì |
|---|---|
| Rất nhiều bản ghi (mỗi lượt nghe 1 dòng) | Ghi thêm nhanh, dễ mở rộng |
| Chỉ ghi thêm, không bao giờ sửa | Không cần ràng buộc chặt chẽ của MySQL |
| Cấu trúc đơn giản (3 trường) | Document gọn |
| Cần tự xóa dữ liệu cũ | TTL index: MongoDB tự xóa, không phải viết code dọn dẹp |
| Không phải dữ liệu sống còn | Mất vài dòng lịch sử không ảnh hưởng nghiệp vụ chính |

Đồng thời là cơ hội để nhóm học thêm 1 loại database phổ biến.

### 12.3. Ghi lịch sử (`ListeningHistoryService.record`)

Được gọi tự động từ `SongService.play` khi lượt nghe được tính. Frontend không cần gọi API nào khác.

```text
@Async                                     ← chạy ở thread riêng
record(userId, songId):
    try {
        lưu { userId, songId, playedAt = bây giờ } vào MongoDB
    } catch (bất kỳ lỗi nào) {
        chỉ ghi log WARN "Could not save listening history (user X, song Y): ..."
        KHÔNG ném lỗi ra ngoài
    }
```

**Ghi bất đồng bộ (`@Async`):**

- Trước đây API `/play` phải chờ MongoDB Atlas (máy chủ ở xa, có khi mất vài trăm mili giây) lưu xong mới trả kết quả.
- Giờ `SongService.play` chỉ "giao việc" ghi lịch sử cho 1 thread khác rồi trả `200 Play recorded` ngay. Thread kia tự ghi MongoDB sau đó.
- Bật bằng `@EnableAsync` trong `MyspotifyApplication.java`. `@Async` chỉ có tác dụng khi hàm được gọi từ **class khác** (ở đây `SongService` gọi sang `ListeningHistoryService`).
- Hệ quả: gọi `/play` rồi gọi ngay lập tức `GET /api/users/me/history` có thể chưa thấy bài vừa nghe (chậm khoảng dưới 1 giây). Frontend nên đợi một chút hoặc tải lại khi mở mục "Nghe gần đây".

**Fail-open:** MongoDB / Atlas có sự cố → nghe nhạc vẫn bình thường, lượt nghe vẫn được tính, chỉ mất dòng lịch sử đó. Lịch sử là chức năng phụ, không được phép làm hỏng chức năng chính.

Hệ quả cho người vận hành: lỗi MongoDB không hiện ra ở Postman (vẫn 200), chỉ thấy trong log server (`app.log`).

### 12.4. Đọc lịch sử (`ListeningHistoryService.getRecentSongs`)

Đây là thuật toán hay nhất module, đọc kỹ ví dụ.

1. MongoDB: lấy 100 lượt nghe mới nhất của user (`findTop100ByUserIdOrderByPlayedAtDesc`).
2. Lọc trùng, giữ thứ tự: duyệt từ mới đến cũ, mỗi `songId` chỉ giữ lần đầu gặp (`LinkedHashMap` + `putIfAbsent` giữ được thứ tự chèn).
3. MySQL: lấy thông tin các bài đó, chỉ những bài còn đang phát hành (`findPublishedByIds`: 1 câu truy vấn cho tất cả, không gọi từng bài).
4. Ghép: duyệt danh sách ở bước 2 theo thứ tự, bài nào có ở bước 3 thì đưa vào kết quả, đủ 10 thì dừng.

**Ví dụ.** Lan nghe theo thứ tự thời gian: A (9:00), B (9:05), A (9:10), C (9:15), D (9:20). Bài C vừa bị Artist ẩn.

```text
Bước 1 — MongoDB trả (mới → cũ):
    D 9:20 | C 9:15 | A 9:10 | B 9:05 | A 9:00

Bước 2 — lọc trùng, giữ lần đầu gặp:
    D → 9:20
    C → 9:15
    A → 9:10      (A 9:00 bị bỏ vì A đã có)
    B → 9:05

Bước 3 — MySQL: bài nào trong {D, C, A, B} còn phát hành?
    → D, A, B   (C đang ẩn nên không có)

Bước 4 — ghép theo thứ tự bước 2, bỏ bài không có ở bước 3:
    [ D 9:20, A 9:10, B 9:05 ]
```

Khi Artist hiện lại C, lần gọi sau kết quả tự thành `[D, C, A, B]` — không mất dữ liệu, vì MongoDB vẫn giữ nguyên lượt nghe, chỉ là lúc đọc bị lọc.

**Vì sao lấy 100 mà không lấy 10?** Vì sau khi lọc trùng và lọc bài không còn phát hành, 10 lượt thô có thể chỉ còn 2–3 bài. Lấy dư 100 để gần như chắc chắn còn đủ 10 bài khác nhau.

**Vì sao lọc ở lúc đọc thay vì xóa khỏi MongoDB khi bài bị ẩn?** Vì ẩn / gỡ / khóa đều có thể đảo ngược. Lọc lúc đọc → hiện lại là có lại ngay, không phải đồng bộ 2 database.

**Đọc lỗi thì sao?** Khác với lúc ghi: MongoDB lỗi khi đọc → trả 500, vì nhiệm vụ chính của API này là đọc lịch sử, đọc không được thì phải báo.

### 12.5. Ghép dữ liệu 2 database (application-side join)

MySQL và MongoDB là 2 hệ thống khác nhau, không JOIN được bằng SQL. Nên server tự ghép trong code Java (bước 3–4 ở trên). MongoDB chỉ lưu con số `songId`; thông tin đầy đủ (tên, ảnh, lượt nghe mới nhất...) luôn lấy từ MySQL → luôn là dữ liệu mới nhất.

### 12.6. Ghi nhớ nhanh cho frontend

1. Mỗi bài chỉ xuất hiện 1 lần, `playedAt` là lần nghe gần nhất.
2. Nghe lại bài cũ → bài đó nhảy lên đầu (sau ít nhất 30 giây kể từ lần nghe trước của chính bài đó).
3. Tối đa 10 bài, có thể ít hơn.
4. Chưa nghe gì → `[]`.
5. Muốn cập nhật sau khi phát bài → gọi lại API.
6. Lịch sử tự xóa sau 90 ngày.

---

## 13. THỂ LOẠI NHẠC (GENRE)

### 13.1. Tổng quan

- Hệ thống có sẵn 25 thể loại: Pop, V-Pop, K-Pop, US-UK, Ballad, Rap, Hip-hop, R&B, Soul, Rock, Metal, Indie, Folk, Country, Blues, Jazz, Acoustic, Bolero, Classical, EDM, Dance, Remix, Lo-fi, Chill, OST.
- Mỗi bài có đúng 1 thể loại, Artist chọn bắt buộc lúc đăng bài, không đổi được sau đó (mục 9.4).
- **Không có** API thêm, sửa, xóa thể loại. Muốn thêm thể loại → chạy `INSERT` trong MySQL (mục 7.2a).
- Thể loại dùng ở 4 nơi: form đăng bài, trang Genres (lọc bài), hiển thị nhãn trên bài hát, thuật toán gợi ý (mục 16).

### 13.2. Lấy danh sách thể loại

**API:** `GET /api/genres` (mọi tài khoản đã đăng nhập, không tham số, không phân trang)

**Response 200:**

```json
[
  { "id": 17, "name": "Acoustic" },
  { "id": 5,  "name": "Ballad" },
  { "id": 15, "name": "Blues" },
  { "id": 24, "name": "Chill" },
  { "id": 25, "name": "OST" }
]
```

- Đã sắp xếp theo tên A → Z (`GenreRepository.findAllByOrderByNameAsc`).
- `id` không theo thứ tự và có thể khác nhau giữa local và VPS → frontend luôn lấy id từ API này, không viết cứng.
- Danh sách gần như không đổi → frontend gọi 1 lần, lưu vào store dùng chung.

Luồng: `GenreController` → `SongService.getGenres()` → `GenreRepository` → `SongMapper.toGenreResponse` → `[{ id, name }]`.

### 13.3. Chọn thể loại khi đăng bài

Form-data `POST /api/artist/songs` có thêm key `genreId` (bắt buộc), chi tiết ở mục 9.1.

| Tình huống | Kết quả |
|---|---|
| Không gửi `genreId` (hoặc viết sai tên key: `genre_id`, `genreID`...) | 400 `Genre is required` |
| `genreId=abc` | 400 `Invalid value for genreId` |
| `genreId=9999` (không tồn tại) | 400 `Genre does not exist` |

Kiểm tra thể loại nằm trước bước lưu file → sai thể loại thì không tốn công lưu file nhạc rồi phải xóa.

### 13.4. Lọc bài theo thể loại

`GET /api/songs?genreId=24&page=0&size=20` (mục 11.1). Câu truy vấn `SongRepository.findPublishedByGenre`:

```sql
SELECT s FROM Song s WHERE s.genre.id = :genreId AND <đã phát hành>
```

- Vẫn áp dụng đủ điều kiện "đã phát hành" (mục 8.4).
- Sắp xếp mới phát hành lên đầu, có phân trang.
- Tìm kiếm (`/api/songs/search`) không lọc theo thể loại.

### 13.5. Thể loại trong dữ liệu trả về

`SongResponse` và `SongManageResponse` có thêm `genreId`, `genreName` (từ `song.getGenre()`).

- Bài **cũ** (đăng trước khi có tính năng thể loại) có thể `genreId = null`, `genreName = null` → frontend ẩn nhãn, không hiện chữ "null".
- Bài cũ có `genre = null` không xuất hiện ở trang Genres và không được ưu tiên "cùng thể loại" trong gợi ý, nhưng vẫn nghe, tìm kiếm bình thường.

Muốn gán thể loại cho bài cũ: chạy SQL trực tiếp, VD `UPDATE songs SET genre_id = 5 WHERE id = 15;`

### 13.6. Hướng dẫn frontend

Hướng dẫn frontend cho thể loại (trước đây ở file riêng `GENRE_FRONTEND.md`) nay nằm trong tài liệu này:

| Việc | Ở đâu |
|---|---|
| Lấy danh sách thể loại | Thẻ E6 |
| Lọc bài theo thể loại ở trang chủ | W6.1, M7 |
| Ô chọn thể loại trong form đăng bài | W6.8 |
| Mục "Dành cho bạn" theo thể loại | W6.12, thẻ E11 |

---

## 14. CANVAS — VIDEO NỀN NGẮN CỦA BÀI HÁT

### 14.1. Tổng quan

Canvas là 1 video MP4 ngắn chạy lặp lại, không tiếng phía sau trình phát khi bài đang phát (giống tính năng Canvas của Spotify).

| Quy định | Giá trị | Kiểm tra ở |
|---|---|---|
| Định dạng | Chỉ MP4 (`Content-Type: video/mp4`) | `FileStorageService.saveVideo` |
| Dung lượng | ≤ 50MB | `saveVideo` |
| File thật | Byte thứ 5–8 phải là chữ `ftyp` (chữ ký của file MP4) | `saveVideo` (`isRealMp4`) |
| Độ dài | Từ 7 đến 10 giây (làm tròn tới 0,1 giây) | `ArtistSongService.checkCanvasDuration` |
| Số lượng | Mỗi bài tối đa 1 canvas (đổi = thay cái cũ) | |
| Nơi lưu | `<upload-dir>/songs/canvas/<UUID>.mp4` | |
| Cột database | `songs.canvas_url` | |

Canvas không gửi lúc đăng bài. Đăng bài xong, Artist thêm canvas bằng API riêng.

### 14.2. Đổi canvas

**API:** `PUT /api/artist/songs/{songId}/canvas` · **Role:** ARTIST · **Body:** form-data, key `canvas` (File)

Các bước (`ArtistSongService.updateCanvas`):

1. Kiểm tra Artist còn hoạt động, tìm bài của mình (bài đã `DELETED` thì `Song does not exist`).
2. Ghi nhớ đường dẫn canvas cũ.
3. Kiểm tra và lưu video mới xuống ổ đĩa (định dạng, dung lượng, chữ ký `ftyp`).
4. Trong khối `try`:
   - Đo độ dài video: phải từ 7 đến 10 giây.
   - Đặt `canvasUrl` = video mới.
   - Nếu bài đang `REJECTED` thì chuyển `PENDING` (gửi duyệt lại).
   - Lưu database.
   - Lưu xong mới xóa video cũ khỏi ổ đĩa.
5. Khối `catch`: xóa video mới vừa lưu, giữ nguyên video cũ.
6. Trả về `SongManageResponse` (`canvasUrl` là video mới).

Vì sao đo độ dài sau khi đã lưu file? Phải có file trên ổ đĩa mới đọc được thông tin bên trong. Đo sai thì khối `catch` xóa ngay file vừa lưu, không để lại rác.

**Cách server đo độ dài video** (không dùng thư viện ngoài): file MP4 được chia thành các "hộp" (box). Server tìm hộp `moov` → bên trong tìm hộp `mvhd` (movie header) → đọc 2 con số `timescale` (số đơn vị mỗi giây) và `duration` (tổng số đơn vị) → `độ dài (ms) = duration × 1000 / timescale`. Không tìm thấy hộp hoặc số không hợp lệ → `Invalid or corrupted video file`.

**Lỗi có thể gặp:**

| Tình huống | Kết quả |
|---|---|
| Thiếu hẳn key `canvas` | 400 `File is required` |
| Có key nhưng không chọn file | 400 `Video file is required` |
| Video > 50MB | 400 `Video must not exceed 50MB` |
| Video > 100MB (vượt giới hạn upload tổng) | 413 `File is too large` |
| Không phải MP4 (MOV, WEBM, AVI...) | 400 `Only MP4 videos are allowed` |
| File giả đổi đuôi `.mp4` / hỏng | 400 `Invalid or corrupted video file` |
| Video ngắn hơn 7 giây hoặc dài hơn 10 giây | 400 `Canvas video must be between 7 and 10 seconds (current: 12.3s)` |
| Bài không phải của mình / không tồn tại / đã xóa | 400 `Song does not exist` |
| Không phải tài khoản ARTIST | 403 |

### 14.3. Gỡ canvas

**API:** `DELETE /api/artist/songs/{songId}/canvas` (không body)

- Đặt `canvasUrl = null`, lưu database, rồi mới xóa file video.
- Trạng thái bài **giữ nguyên** (gỡ canvas không gửi duyệt lại, kể cả bài REJECTED).
- Bài chưa có canvas → 400 `Song has no canvas video`.
- Trả về `SongManageResponse` với `"canvasUrl": null`.

### 14.4. Canvas và trạng thái bài

| Bài đang | Đổi canvas | Gỡ canvas |
|---|---|---|
| PENDING / APPROVED / HIDDEN | Được, giữ trạng thái | Được, giữ trạng thái |
| REJECTED | Được, chuyển PENDING (gửi duyệt lại, xóa `rejectReason`) | Được, vẫn REJECTED |
| DELETED | Không: `Song does not exist` | Không |

Xóa bài → video canvas bị xóa khỏi ổ đĩa cùng file nhạc và ảnh bìa.

### 14.5. Hiển thị canvas (frontend)

Code đầy đủ: W6.6 (web), M5 (mobile). Tóm tắt:

```html
<!-- Có canvas: video lặp, tắt tiếng, tự chạy -->
<video src="http://157.66.100.87:8080/uploads/songs/canvas/5d1e....mp4"
       autoplay muted loop playsinline></video>
```

- `canvasUrl = null` → hiển thị ảnh bìa như bình thường.
- **Bắt buộc `muted`**: trình duyệt chặn video tự chạy có tiếng; hơn nữa nhạc đã phát bằng thẻ `<audio>` riêng.
- `playsinline`: trên iPhone video chạy ngay trong trang, không tự bật toàn màn hình.
- Dừng nhạc → nên dừng luôn video (`video.pause()`) cho đỡ tốn pin.
- File canvas cũng nằm ở `/uploads/**` → không cần token, có cache 1 giờ.

---

## 15. LỜI BÀI HÁT (LYRICS)

### 15.1. Tổng quan

Mỗi bài có 0 hoặc 1 bản lời, do Artist (chủ bài) thêm. Có 2 loại:

| Loại | Ví dụ 1 dòng | `synced` | Frontend hiển thị |
|---|---|---|---|
| Lời thường | `Chiều nay mưa rơi bên hiên` | `false` | Hiện cả bài như văn bản |
| Lời có mốc thời gian (định dạng LRC) | `[00:12.50] Chiều nay mưa rơi bên hiên` | `true` | Tô sáng dòng đang hát, tự cuộn theo nhạc (kiểu karaoke) |

Trong 1 bài, lời phải toàn bộ là lời thường hoặc toàn bộ có mốc thời gian, không được trộn.

### 15.2. Các API

| Method | URL | Ai | Body | Trả về |
|---|---|---|---|---|
| GET | `/api/songs/{songId}/lyrics` | Mọi tài khoản đăng nhập | — | `LyricsResponse` |
| GET | `/api/artist/songs/{songId}/lyrics` | ARTIST (chủ bài) | — | `LyricsResponse` |
| PUT | `/api/artist/songs/{songId}/lyrics` | ARTIST (chủ bài) | JSON `{ "content": "..." }` | `LyricsResponse` |
| DELETE | `/api/artist/songs/{songId}/lyrics` | ARTIST (chủ bài) | — | `{ "message": "Lyrics have been deleted" }` |

Controller: `LyricsController` (không có đường dẫn chung, mỗi hàm tự ghi đủ đường dẫn; 3 API của Artist có `@PreAuthorize("hasRole('ARTIST')")`). Service: `LyricsService`.

### 15.3. Cấu trúc `LyricsResponse`

**Bài có lời có mốc thời gian:**

```json
{
  "songId": 15,
  "synced": true,
  "content": "[00:12.50] Chiều nay mưa rơi bên hiên\n[00:17.20] Nhớ em như nhớ một miền\n[00:22.00]",
  "lines": [
    { "timeMs": 12500, "text": "Chiều nay mưa rơi bên hiên" },
    { "timeMs": 17200, "text": "Nhớ em như nhớ một miền" },
    { "timeMs": 22000, "text": "" }
  ],
  "updatedAt": "2026-11-02T21:15:40"
}
```

**Bài có lời thường:**

```json
{
  "songId": 22,
  "synced": false,
  "content": "Phố đêm lên đèn\nMình anh lang thang",
  "lines": [
    { "timeMs": null, "text": "Phố đêm lên đèn" },
    { "timeMs": null, "text": "Mình anh lang thang" }
  ],
  "updatedAt": "2026-11-02T21:20:11"
}
```

**Bài chưa có lời** (vẫn trả 200, không báo lỗi):

```json
{ "songId": 9, "synced": false, "content": "", "lines": [], "updatedAt": null }
```

| Trường | Ý nghĩa |
|---|---|
| `songId` | Id bài hát |
| `synced` | `true` = lời có mốc thời gian |
| `content` | Toàn bộ lời dạng chữ đã chuẩn hóa (mục 15.5), dùng để điền vào ô soạn lời khi Artist sửa |
| `lines` | Từng dòng đã tách sẵn: `timeMs` (mili giây kể từ đầu bài, `null` nếu lời thường) và `text` (có thể rỗng `""` — dòng nghỉ nhạc) |
| `updatedAt` | Lần lưu gần nhất, `null` nếu chưa có lời |

Frontend kiểm tra "bài có lời không" bằng `lines.length > 0`.

### 15.4. Quy tắc nội dung lời (khi Artist lưu)

`PUT /api/artist/songs/{songId}/lyrics` với body:

```json
{ "content": "[ti:Chiều Mưa]\n[ar:Mây Chiều]\n\n[00:12.5] Chiều nay mưa rơi bên hiên\n[00:17.20] Nhớ em như nhớ một miền\n[00:22.00]" }
```

Server đọc `content` **từng dòng** (tách theo xuống dòng `\n` hoặc `\r\n`), cắt dấu cách 2 đầu mỗi dòng, rồi:

| Loại dòng | Ví dụ | Xử lý |
|---|---|---|
| Dòng trống | `` | Bỏ qua |
| Dòng thẻ thông tin LRC | `[ti:Chiều Mưa]`, `[ar:Mây Chiều]`, `[length:03:35]`, `[by:...]` | Bỏ qua (không lưu) |
| Dòng có mốc thời gian | `[00:12.50] Chiều nay...` | Đọc thời gian + chữ |
| Dòng chữ thường | `Chiều nay mưa rơi bên hiên` | Chỉ có chữ |

**Định dạng mốc thời gian được chấp nhận:** `[phút:giây]`, `[phút:giây.xx]`, `[phút:giây:xx]`, `[phút:giây.xxx]`

- `phút`: 1 đến 3 chữ số. `giây`: đúng 2 chữ số, từ `00` đến `59`.
- Phần lẻ: 1 đến 3 chữ số, server chỉ lấy 2 chữ số đầu (phần trăm giây). VD `.5` = 0,50 giây; `.123` = 0,12 giây.
- Ví dụ: `[03:05.40]` = 3 phút 5,4 giây = `185400` ms.

**Các quy tắc và lỗi** (thứ tự kiểm tra từ trên xuống):

| # | Quy tắc | Lỗi |
|---|---|---|
| 1 | `content` không rỗng, không toàn dấu cách | 400 `Lyrics must not be empty` |
| 2 | `content` tối đa 10.000 ký tự | 400 `Lyrics must not exceed 10000 characters` |
| 3 | Giây trong mốc thời gian phải từ 00 đến 59 | 400 `Line 4: invalid time, seconds must be 00 - 59` |
| 4 | Mốc thời gian không được vượt quá độ dài bài + 1 giây | 400 `Line 4: time is longer than the song` |
| 5 | Mốc thời gian dòng sau phải lớn hơn dòng trước (không bằng, không lùi) | 400 `Line 5: time must be greater than the previous line` |
| 6 | Mỗi dòng (phần chữ) tối đa 200 ký tự | 400 `Line 7: must not exceed 200 characters` |
| 7 | Sau khi bỏ dòng trống và dòng thẻ, phải còn ít nhất 1 dòng | 400 `Lyrics must not be empty` |
| 8 | Tối đa 300 dòng (không tính dòng trống, dòng thẻ) | 400 `Lyrics must not exceed 300 lines` |
| 9 | Hoặc mọi dòng có mốc thời gian, hoặc không dòng nào có | 400 `Only 3/10 lines have a time. Either all lines must have a time or none` |

- Số dòng trong message (`Line 4`) là số thứ tự dòng trong nội dung gửi lên (đếm cả dòng trống, dòng thẻ) → Artist mở ô soạn lời, tìm đúng dòng đó để sửa.
- Mốc thời gian được phép không có chữ (`[00:22.00]`) để đánh dấu đoạn nhạc không lời.

### 15.5. Chuẩn hóa khi lưu

Server không lưu nguyên văn nội dung gửi lên mà lưu bản đã dọn:

- Bỏ dòng trống, dòng thẻ thông tin.
- Cắt dấu cách thừa.
- Viết lại mốc thời gian theo 1 dạng chuẩn `[mm:ss.xx]` (phút 2 chữ số, phần trăm giây 2 chữ số), cách chữ 1 dấu cách.

Ví dụ:
Gửi lên:

```text
[ti:Chiều Mưa]
[ar:Mây Chiều]

[0:12.5]Chiều nay mưa rơi bên hiên
  [00:17:20]   Nhớ em như nhớ một miền
[00:22]
```

Lưu (và trả về trong `content`):

```text
[00:12.50] Chiều nay mưa rơi bên hiên
[00:17.20] Nhớ em như nhớ một miền
[00:22.00]
```

### 15.6. Các bước xử lý

**Lưu lời** (`LyricsService.saveLyrics`):

1. (Controller) `@Valid` kiểm tra content: không rỗng, ≤ 10.000 ký tự
2. Kiểm tra Artist còn hoạt động
3. Tìm bài của mình (không có / của người khác / đã `DELETED` → `Song does not exist`)
4. Đọc và kiểm tra từng dòng theo bảng 15.4 (cần độ dài bài để kiểm tra quy tắc 4)
5. Bài đã có lời → thay nội dung cũ; chưa có → tạo mới (mỗi bài chỉ 1 bản lời)
6. Lưu bản đã chuẩn hóa, `updatedAt` = bây giờ
7. Trả về LyricsResponse
- Lưu lời được ở mọi trạng thái bài (trừ DELETED), kể cả lúc đang chờ duyệt.
- Lưu lời không làm đổi trạng thái bài (không gửi duyệt lại, kể cả bài REJECTED).

**Xem lời (người nghe)** (`getPublishedLyrics`): bài phải **đang phát hành** (không thì 400 `Song does not exist`) → đọc lời → trả về. Chưa có lời → response rỗng (mục 15.3).

**Xem lời (Artist)** (`getMyLyrics`): bài của mình, mọi trạng thái trừ DELETED. Dùng để điền sẵn ô soạn lời khi Artist mở trang sửa.

**Xóa lời** (`deleteLyrics`): bài của mình; chưa có lời → 400 `Song has no lyrics`; thành công → `{ "message": "Lyrics have been deleted" }`.

### 15.7. Hiển thị lời có mốc thời gian (frontend)

Code đầy đủ: W6.4, W6.7 (web), M6 (mobile). Tóm tắt:

```js
// lines: mảng { timeMs, text } từ API; audio: thẻ <audio> đang phát
audio.addEventListener("timeupdate", () => {
  const nowMs = audio.currentTime * 1000;
  // Dòng đang hát = dòng CUỐI CÙNG có timeMs <= thời điểm hiện tại
  let current = -1;
  for (let i = 0; i < lines.length; i++) {
    if (lines[i].timeMs <= nowMs) current = i;
    else break;                       // lines đã xếp tăng dần theo thời gian
  }
  highlightLine(current);             // tô sáng + cuộn dòng đó vào giữa khung
});
```

- `synced === false` → chỉ hiện danh sách `lines[].text`, không tô sáng.
- `lines.length === 0` → ẩn nút "Lời bài hát" hoặc hiện "Bài hát này chưa có lời".
- Bấm vào 1 dòng (khi `synced`) → tua nhạc tới dòng đó: `audio.currentTime = line.timeMs / 1000`.

Ô soạn lời cho Artist: dùng `<textarea>`, gửi `JSON.stringify({ content: textarea.value })` (xuống dòng tự thành `\n`). Lỗi `Line N: ...` → bôi đỏ dòng N trong ô soạn.

---

## 16. GỢI Ý BÀI HÁT (RECOMMENDATION)

### 16.1. Tổng quan

| API | Dùng ở đâu trên giao diện | Cách tính | Gọi AI Python? |
|---|---|---|---|
| `GET /api/songs/{songId}/recommendations` | Tự phát tiếp khi hết bài | Quy tắc cố định trong Java (mục 16.2) | Không |
| `GET /api/songs/{songId}/recommendations/artist` | Mục "Thêm từ nghệ sĩ này" ở trang chi tiết bài | Quy tắc cố định (mục 16.3) | Không |
| `GET /api/recommendations/genres` | Mục "Dành cho bạn" theo thể loại yêu thích | Service AI Python, lỗi thì dùng dự phòng (mục 16.4) | Có |

Chung cho cả 3:

- Mọi tài khoản đã đăng nhập đều gọi được. Controller: `RecommendationController`. Service: `RecommendationService`.
- Trả về **mảng `SongResponse`** (không phân trang), có thể ít hơn `limit`, có thể `[]`.
- Chỉ gợi ý bài **đang phát hành** (mục 8.4).
- `limit` được server ép về khoảng 1–20 (`limit=0` → 1, `limit=100` → 20).
- Bài gốc (`songId`) phải đang phát hành, không thì 400 `Song does not exist`.

Các bước lấy ứng viên đều dùng "bể ứng viên" (candidate pool) gồm tối đa 50 bài nhiều lượt nghe nhất (sắp `playCount` giảm dần, bằng nhau thì `id` giảm dần), rồi mới lọc.

### 16.2. Gợi ý phát tiếp (hàng chờ tự phát)

**API:** `GET /api/songs/{songId}/recommendations?limit=5&excludeIds=15&excludeIds=22`

| Tham số | Bắt buộc | Mặc định | Ghi chú |
|---|---|---|---|
| `songId` (đường dẫn) | Có | | Bài vừa nghe xong |
| `limit` | Không | `5` | 1–20 |
| `excludeIds` | Không | (không có) | Các bài không muốn gợi ý lại (VD các bài vừa phát). Lặp key (`excludeIds=1&excludeIds=2`) hoặc 1 key dạng `1,2` |

**Thuật toán** (`getSimilarSongs`) — đúng yêu cầu "phát tối đa 3 bài cùng nghệ sĩ, rồi sang nghệ sĩ khác cùng thể loại":
Bỏ qua (gọi là "skip"): bài gốc và mọi bài trong `excludeIds`.

1. Cùng nghệ sĩ (tối đa 3 bài):
   - Lấy tối đa 50 bài phổ biến nhất mà nghệ sĩ của bài gốc là Artist chính hoặc được feat.
   - Xếp bài cùng thể loại với bài gốc lên trước, còn lại xếp sau (giữ thứ tự lượt nghe).
   - Lấy tối đa `min(3, limit)` bài chưa bị skip.
   - Sau bước này, mọi bài của nghệ sĩ đó đều bị đưa vào skip (để bước 2, 3 không lấy thêm bài của nghệ sĩ này nữa).
2. Cùng thể loại, nghệ sĩ khác (nếu chưa đủ `limit` và bài gốc có thể loại):
   - Lấy tối đa 50 bài phổ biến nhất cùng thể loại với bài gốc.
   - Bỏ bài bị skip, bỏ bài có Artist chính là nghệ sĩ của bài gốc.
   - Thêm vào cho tới khi đủ `limit`.
3. Bài phổ biến bất kỳ (nếu vẫn chưa đủ `limit`):
   - Lấy tối đa 50 bài phổ biến nhất toàn hệ thống, cùng quy tắc bỏ như bước 2.
   - Thêm vào cho tới khi đủ `limit`.

**Ví dụ.** Lan nghe xong "Chiều Mưa" (Mây Chiều, Ballad), `limit=5`. Mây Chiều có 4 bài khác: 2 Ballad, 2 Pop.

```text
Bước 1 → 2 bài Ballad của Mây + 1 bài Pop phổ biến nhất của Mây       (đủ 3, dừng)
Bước 2 → 2 bài Ballad phổ biến nhất của nghệ sĩ khác                   (đủ 5, dừng)
Kết quả: [Ballad-Mây-1, Ballad-Mây-2, Pop-Mây-1, Ballad-Khác-1, Ballad-Khác-2]
```

Nếu Mây chỉ có đúng 1 bài thì bước 1 trả 0 bài, đi thẳng sang bước 2. Nếu cả thể loại chỉ có vài bài thì bước 3 bù bằng bài phổ biến.

**Vì sao không dùng AI cho phát tiếp?** Quy tắc cố định dễ đoán, đúng yêu cầu nghiệp vụ (3 bài cùng nghệ sĩ rồi sang thể loại), chạy nhanh, không phụ thuộc server Python.

**Frontend dùng thế nào** (tự phát tiếp vô hạn mà không lặp bài):

```js
const played = [];                         // id các bài đã phát trong phiên nghe này
async function onSongEnded(currentSong) {
  played.push(currentSong.id);
  const { data } = await api.get(`/api/songs/${currentSong.id}/recommendations`, {
    params: { limit: 5, excludeIds: played.slice(-50).join(",") },
  });
  if (data.length > 0) playSong(data[0]);  // hoặc đưa cả 5 bài vào hàng chờ
  else stopPlayer();                       // hết bài để gợi ý
}
```

Gửi tối đa khoảng 50 id gần nhất trong `excludeIds` để URL không quá dài.

### 16.3. Bài khác của cùng nghệ sĩ

**API:** `GET /api/songs/{songId}/recommendations/artist?limit=5`

Thuật toán (`getArtistSongs`):

1. Lấy tối đa 50 bài phổ biến nhất của nghệ sĩ bài gốc (Artist chính hoặc được feat), bỏ bài gốc, xếp bài cùng thể loại lên trước, lấy tối đa `limit` bài.
2. Nghệ sĩ không còn bài nào khác (kết quả rỗng): dùng dự phòng.
   - Lấy bài phổ biến nhất cùng thể loại với bài gốc (của bất kỳ nghệ sĩ nào), bỏ bài gốc.
   - Bài gốc không có thể loại: lấy bài phổ biến nhất toàn hệ thống.

Lưu ý frontend: khi rơi vào dự phòng, kết quả là bài của nghệ sĩ khác → kiểm tra `artistId` để đổi tiêu đề mục từ "Thêm từ {nghệ sĩ}" thành "Có thể bạn cũng thích".

### 16.4. Gợi ý theo thể loại (service AI Python)

**API:** `GET /api/recommendations/genres?genreIds=5&genreIds=24&limit=10`

| Tham số | Bắt buộc | Mặc định | Ghi chú |
|---|---|---|---|
| `genreIds` | Có | | Id thể loại (lấy từ `GET /api/genres`). Lặp key hoặc `5,24`. Tối đa 10 thể loại khác nhau |
| `limit` | Không | `10` | 1–20 |

Thuật toán (`getGenreSongs`):

1. Kiểm tra `genreIds`: bỏ ô trống, bỏ trùng.
   - Rỗng: 400 `Genre ids are required`.
   - Hơn 10: 400 `At most 10 genres are allowed`.
2. Gọi service AI Python, xin gấp đôi số bài cần (vì 1 số bài AI trả có thể không còn phát hành):

   ```text
   POST {app.recommend.base-url}/recommend/genres
   Body:        { "genre_ids": [5, 24], "top_n": 20 }
   Python trả:  { "recommended_ids": [31, 15, 8, ...] }   (hoặc khóa "recommendations")
   ```

3. Lọc: chỉ giữ bài đang phát hành, bỏ trùng, giữ đúng thứ tự AI trả, cắt còn `limit` bài.
4. Kết quả rỗng (AI lỗi, quá 3 giây, server Python tắt, hoặc mọi bài AI trả đều không dùng được): dùng dự phòng. Với mỗi thể loại lấy các bài nhiều lượt nghe nhất, gộp lại, sắp theo lượt nghe giảm dần, cắt còn `limit` bài.
- Python lỗi không làm API lỗi: server chỉ ghi log `Recommend service error (genres): ...` rồi dùng dự phòng → người dùng vẫn luôn thấy gợi ý.
- `genreIds=abc` → 400 `Invalid parameter: genreIds`. Id thể loại không tồn tại → chỉ ít kết quả hơn, không báo lỗi.
- Nếu AI trả về một ít bài dùng được (ít hơn `limit`), server trả đúng số đó, không bù thêm bằng dự phòng.

Gợi ý giao diện: lần đầu đăng nhập cho người dùng chọn vài thể loại yêu thích → lưu ở frontend → trang chủ có mục "Dành cho bạn" gọi API này.

### 16.5. Kết nối với service AI Python

| Mục | Giá trị |
|---|---|
| Class gọi sang | `client/RecommendClient.java` (dùng `RestClient` của Spring) |
| Địa chỉ | `app.recommend.base-url` trong file cấu hình, không khai báo thì mặc định `http://127.0.0.1:8000` (service Python chạy cùng máy) |
| Thời gian chờ tối đa | `app.recommend.timeout-ms`, mặc định `3000` (3 giây) cho cả lúc kết nối lẫn lúc đọc kết quả |
| Định dạng gửi | JSON, khóa viết kiểu Python: `genre_ids`, `top_n` |
| Định dạng nhận | JSON có `recommended_ids` hoặc `recommendations` (mảng id bài), khóa lạ bị bỏ qua |

`RecommendClient` còn sẵn 3 hàm gọi `/recommend`, `/recommend/artist`, `/recommend/playlist` của service Python nhưng hiện chưa API nào dùng (để dành cho gợi ý bài cho playlist sau này).

Kiểm tra service Python trên VPS: xem log `app.log` có dòng `Recommend service error` không. Có → service Python đang tắt hoặc sai địa chỉ; gợi ý theo thể loại đang chạy bằng dự phòng.

---

## 17. LƯU TRỮ FILE NHẠC, ẢNH VÀ VIDEO

Toàn bộ nằm trong `FileStorageService`.

### 17.1. File nhạc (`saveAudio`)

| Kiểm tra | Cách làm | Lỗi |
|---|---|---|
| Có file | `file == null` hoặc `isEmpty()` | `Audio file is required` |
| Định dạng | Lấy đuôi file (viết thường): chỉ `.mp3` hoặc `.wav` | `Only MP3 or WAV files are allowed` |
| Dung lượng | MP3 ≤ 20MB, WAV ≤ 100MB (WAV không nén nên to hơn nhiều) | `MP3 file must not exceed 20MB` / `WAV file must not exceed 100MB` |
| File thật | Đọc file để đo thời lượng (`getAudioDuration`); đọc không được hoặc ≤ 0 giây | `Invalid or corrupted audio file` |

Đo thời lượng:

- MP3: thư viện `mp3agic` (`Mp3File.getLengthInSeconds()`).
- WAV: Java có sẵn `AudioSystem` (số khung hình ÷ số khung mỗi giây).

`durationSeconds` do server đo, frontend không gửi → không ai khai gian thời lượng được.

### 17.2. File ảnh (`saveImage`)

| Kiểm tra | Cách làm | Lỗi |
|---|---|---|
| Có file | | `Image file is required` |
| Dung lượng | ≤ 2MB | `Image must not exceed 2MB` |
| Định dạng khai báo | `Content-Type` là `image/jpeg`, `image/png` hoặc `image/webp` | `Only JPG, PNG or WEBP images are allowed` |
| Ảnh thật | Đọc 12 byte đầu ("chữ ký file" / magic bytes) | `Invalid or corrupted image file` |

Chữ ký file:

| Định dạng | Byte đầu |
|---|---|
| JPG | `FF D8 FF` |
| PNG | `89 50 4E 47 0D 0A 1A 0A` |
| WEBP | `RIFF....WEBP` |

**Vì sao phải kiểm tra chữ ký?** `Content-Type` và đuôi file là do trình duyệt / người dùng khai báo, đổi được dễ dàng. Kẻ xấu đổi `virus.html` thành `anh.jpg` → nếu chỉ tin đuôi file, server sẽ lưu và phát tán file độc. Chữ ký nằm trong nội dung file, khó giả hơn nhiều.

Đuôi file lưu trên server được suy ra từ Content-Type, không lấy từ tên gốc.

`saveImage(file, folder)` dùng chung cho nhiều nơi, mỗi nơi 1 thư mục: ảnh bìa bài hát (`songs/covers`), ảnh đại diện (`avatars`), ảnh bìa playlist (`playlists`).

### 17.2a. File video canvas (`saveVideo`)

| Kiểm tra | Cách làm | Lỗi |
|---|---|---|
| Có file | `file == null` hoặc `isEmpty()` | `Video file is required` |
| Dung lượng | ≤ 50MB | `Video must not exceed 50MB` |
| Định dạng khai báo | `Content-Type` phải đúng `video/mp4` | `Only MP4 videos are allowed` |
| Video thật | Đọc 8 byte đầu: byte thứ 5–8 phải là chữ `ftyp` (chữ ký file MP4) | `Invalid or corrupted video file` |
| Độ dài | Đọc hộp `moov` → `mvhd` trong file (`getVideoDurationMs`), xem mục 14.2 | `Invalid or corrupted video file` |

- File luôn lưu đuôi `.mp4`, tên UUID, thư mục `songs/canvas`.
- Kiểm tra "7–10 giây" là quy tắc nghiệp vụ nên nằm ở `ArtistSongService`, không nằm ở `FileStorageService` (class lưu file chỉ lo file có hợp lệ hay không).

### 17.3. Lưu file (`saveFile`)

```text
Tên file   = UUID ngẫu nhiên + đuôi           VD 3f2a9c1e-7b4d-4e8a-9c21-5d6f7e8a9b0c.mp3
Thư mục    = <app.upload-dir>/songs/audio     (tự tạo nếu chưa có)
Trả về URL = /uploads/songs/audio/3f2a9c1e-....mp3   ← lưu vào database
```

Vì sao dùng UUID thay vì tên gốc?

- 2 người cùng upload `bai-hat.mp3` → không ghi đè nhau.
- Tên gốc có thể chứa ký tự lạ (`../../`, dấu, khoảng trắng) gây lỗi hoặc lỗ hổng.
- Không đoán được đường dẫn file của người khác.

### 17.4. Xóa file (`delete`)

- Chỉ xóa đường dẫn bắt đầu bằng `/uploads/` (không xóa nhầm file hệ thống).
- `null` → bỏ qua (bài không có ảnh bìa, không có canvas).
- File không tồn tại hoặc lỗi khi xóa → bỏ qua im lặng. Xóa file là việc dọn dẹp, không được làm thất bại thao tác chính.

### 17.5. Giới hạn upload tổng của server

Trong `application.properties`:

```properties
spring.servlet.multipart.max-file-size=100MB
spring.servlet.multipart.max-request-size=110MB
```

Vượt mức này, Spring chặn trước khi vào code → 413 `File is too large`. Mức 100MB khớp giới hạn WAV; giới hạn chi tiết từng loại (MP3 20MB, video canvas 50MB, ảnh 2MB) do `FileStorageService` kiểm tra sau.

Bảng tổng hợp giới hạn file:

| Loại | Định dạng | Tối đa | Thư mục |
|---|---|---|---|
| Nhạc | MP3 | 20MB | `songs/audio` |
| Nhạc | WAV | 100MB | `songs/audio` |
| Ảnh bìa bài hát | JPG, PNG, WEBP | 2MB | `songs/covers` |
| Canvas | MP4, 7–10 giây | 50MB | `songs/canvas` |

---

## 18. BẢO MẬT VÀ PHÂN QUYỀN

### 18.1. Ma trận quyền

| API | Chưa đăng nhập | USER | ARTIST | ADMIN |
|---|---|---|---|---|
| `/api/songs/**` (nghe nhạc, lời bài hát, gợi ý theo bài) | 401 | Được | Được | Được |
| `/api/genres` | 401 | Được | Được | Được |
| `/api/recommendations/genres` | 401 | Được | Được | Được |
| `/api/users/me/history` | 401 | Được | Được | Được |
| `/api/artist/**` (kể cả canvas, lời bài hát của Artist) | 401 | 403 | Được | 403 |
| `/api/admin/songs/**` | 401 | 403 | 403 | Được |
| `/uploads/**` (file nhạc, ảnh, video) | Được | Được | Được | Được |

ADMIN không đăng bài được. Muốn đăng bài phải dùng tài khoản ARTIST riêng.

"Đăng nhập" ở đây nghĩa là có token hợp lệ và tài khoản đang `ACTIVE` và `accessStatus = ACCEPT` (được chủ dự án cho phép vào web). Thiếu 1 trong 3 → 401.

### 18.2. Các lớp bảo vệ

| Lớp | Chặn cái gì | Ở đâu |
|---|---|---|
| Token JWT | Người lạ không đăng nhập | `JwtAuthenticationFilter` |
| Phiên đơn (Redis) | Token cũ sau khi đăng nhập nơi khác, sau khi đăng xuất | `SessionService` |
| Tài khoản bị khóa | Tài khoản bị Admin khóa | `JwtAuthenticationFilter` (`isEnabled`) |
| Quyền vào web | Tài khoản chưa được chủ dự án cho phép (`accessStatus = REFUSE`): không đăng nhập được (400 `Account has not been approved yet`), đang đăng nhập mà bị đổi sang REFUSE thì request sau bị 401 | `AuthService.login`, `CustomUserDetailsService` |
| Rate limit | Spam request: 100 request / 60 giây / tài khoản (API đăng nhập: 10 / 60 giây / IP) | `RateLimitFilter` |
| Role | Sai vai trò | `@PreAuthorize` trên Controller |
| Quyền sở hữu | Artist đụng vào bài người khác | `findByIdAndArtistId` trong `ArtistSongService` |
| Ẩn thông tin | Dò bài chưa công khai | Mọi lỗi "không thấy bài" đều là `Song does not exist` |
| DTO tách biệt | Lộ dữ liệu nội bộ | Người nghe nhận `SongResponse` (không có status, lý do...) |
| Id lấy từ token | Giả mạo người khác | Không API nào nhận `artistId` / `userId` của người gọi qua body hay URL |
| Kiểm tra file | Upload file độc | Đuôi, dung lượng, chữ ký, đọc thử file |
| Tên file UUID | Ghi đè, đoán đường dẫn, path traversal | `FileStorageService.saveFile` |
| Truy vấn tham số hóa | SQL injection | Spring Data JPA dùng PreparedStatement, giá trị người dùng không bao giờ ghép thẳng vào câu SQL |

### 18.3. Ví dụ tấn công và cách hệ thống chặn

| Kẻ xấu thử | Kết quả |
|---|---|
| Artist B gọi `DELETE /api/artist/songs/15` (bài của A) | 400 `Song does not exist`. Bài A không sao |
| USER gọi `PUT /api/admin/songs/15/approve` | 403 |
| Sửa role trong token thành ADMIN | Chữ ký token không khớp → 401 |
| Bấm play 1000 lần để tăng lượt nghe | Chỉ được tính 1 lượt mỗi 30 giây; sau 100 request/phút bị 429 |
| Đổi `virus.exe` thành `song.mp3` để upload | Không đọc được như file nhạc → 400 |
| Tìm kiếm `' OR 1=1 --` | Được coi là chuỗi bình thường, chỉ tìm bài có chứa đúng chuỗi đó |
| Thử id liên tục `/api/songs/1`, `/2`, `/3`... để tìm bài chờ duyệt | Mọi bài không công khai đều trả cùng 1 message |
| Xem lời của bài chưa phát hành qua `/api/songs/{id}/lyrics` | 400 `Song does not exist` |
| Lấy gợi ý từ bài chưa phát hành để dò bài khác | 400 `Song does not exist`; kết quả gợi ý cũng chỉ chứa bài đã phát hành |
| Đổi `video.avi` thành `canvas.mp4` để upload | Không có chữ ký `ftyp` hoặc đọc không ra độ dài → 400 |
| Gửi lời bài hát chứa `<script>...</script>` | Lưu như chữ bình thường; frontend phải hiển thị bằng text (không dùng `innerHTML`) |
| Artist B sửa lời bài của Artist A | 400 `Song does not exist` |

---

## 19. XỬ LÝ ĐỒNG THỜI (NHIỀU NGƯỜI THAO TÁC CÙNG LÚC)

Server phục vụ nhiều người song song. 2 request có thể chạm vào cùng 1 bài hát cùng lúc.

### 19.1. Optimistic locking — cột `version`

Entity `Song` có:

```java
@Version
private long version;
```

Cách hoạt động:
Bài 15 đang có `version = 3`. Admin và Artist cùng mở bài 15 (cả 2 đều thấy `version = 3`):

| Thứ tự | Ai | Bấm | Câu SQL Hibernate chạy | Kết quả |
|---|---|---|---|---|
| 1 | Admin | Duyệt | `UPDATE songs SET status='APPROVED', version=4 WHERE id=15 AND version=3` | 1 dòng được sửa. `version` giờ là 4 |
| 2 | Artist | Xóa | `UPDATE songs SET status='DELETED', version=4 WHERE id=15 AND version=3` | 0 dòng được sửa (vì `version` đã là 4). Hibernate ném `ObjectOptimisticLockingFailureException` |

Người đến sau không ghi đè mù quáng lên thay đổi của người đến trước. Họ nhận lỗi và phải tải lại dữ liệu mới. Có test tự động `SongOptimisticLockTest` kiểm tra cơ chế này.

**Đã xử lý:** `GlobalExceptionHandler` có handler riêng cho `OptimisticLockingFailureException` (lớp cha của `ObjectOptimisticLockingFailureException`), trả:

```text
409 { "message": "This data was changed by someone else, please reload and try again" }
```

Frontend nhận 409 → báo "Bài vừa được người khác thay đổi, vui lòng tải lại" và tải lại dữ liệu.

### 19.2. Lượt nghe không dùng version

Nếu lượt nghe cũng đi qua `version`, thì cứ có người nghe là `version` tăng → Artist đang sửa tên sẽ liên tục bị lỗi xung đột vô lý. Vì vậy:

- `play_count` khai báo `updatable = false` → các lần `save()` thông thường không đụng tới nó.
- Tăng lượt nghe bằng câu `UPDATE ... SET play_count = play_count + 1` riêng → nguyên tử, không lỗi khi nhiều người nghe cùng lúc, không làm tăng `version`.

### 19.3. Tóm tắt

| Tình huống | Cơ chế | Kết quả |
|---|---|---|
| 1000 người cùng nghe 1 bài | `UPDATE play_count + 1` trong database | Đủ 1000 lượt, không mất |
| 1 người bấm play 2 lần cùng lúc | Redis `SET NX` nguyên tử | Chỉ 1 lượt |
| Admin duyệt đúng lúc Artist xóa | `@Version` | 1 người thành công, người kia nhận 409 |
| Artist đổi canvas đúng lúc Admin gỡ bài | `@Version` | 1 người thành công, người kia nhận 409 |
| Artist sửa tên đúng lúc có người nghe | `play_count` `updatable = false` | Cả 2 thành công, lượt nghe không bị ghi đè |
| Ghi lịch sử nghe chậm (MongoDB ở xa) | `@Async` | API `/play` không phải chờ |
| Artist lưu lời bài hát ở 2 tab cùng lúc | Bảng `song_lyrics` có UNIQUE `song_id` | Mỗi bài vẫn chỉ 1 bản lời; lần lưu sau ghi đè lần trước (hoặc 409 `Data already exists` nếu cả 2 cùng tạo mới đúng 1 lúc) |

---

## 20. THỜI GIAN VÀ MÚI GIỜ

- Code dùng `LocalDateTime.now()` = giờ của máy chủ, không kèm múi giờ.
- Vì vậy server bắt buộc chạy múi giờ `Asia/Ho_Chi_Minh` (VPS đã cài: `timedatectl set-timezone Asia/Ho_Chi_Minh`).
- Nếu server chạy UTC: bài hẹn 20:00 sẽ phát hành lúc 03:00 sáng hôm sau giờ Việt Nam (lệch 7 tiếng), `playedAt` cũng lệch.
- Định dạng trong JSON: `2026-12-24T20:00:00` (năm-tháng-ngày, chữ `T`, giờ:phút:giây). Không có `Z`, không có `+07:00`. Có thể có phần lẻ giây, VD `2026-10-12T00:26:13.14861` (bài duyệt không hẹn giờ, lấy đúng thời điểm duyệt).
- Frontend gửi `releaseAt` cũng theo giờ Việt Nam, đúng định dạng trên.

Các mốc thời gian tự động:

| Trường | Đặt khi nào |
|---|---|
| `createdAt` | Lần lưu đầu tiên (`@PrePersist`), không bao giờ đổi |
| `updatedAt` | Mỗi lần sửa (`@PreUpdate`) |
| `releaseAt` | Artist đặt; hoặc tự gán "bây giờ" khi duyệt bài không có lịch, khi bỏ lịch bài đã duyệt |
| `playedAt` | Lúc lượt nghe được tính |
| `updatedAt` của lời bài hát | Mỗi lần lưu lời (`@PrePersist` + `@PreUpdate` trong `SongLyrics`) |

---

## 21. PHÂN TRANG

Các API danh sách lớn (`/api/songs`, `/api/songs/search`, `/api/songs/artists/{id}`, `/api/admin/songs`) trả về `PageResponse`:

```json
{
  "content": [ ... các phần tử của trang hiện tại ... ],
  "page": 0,
  "size": 20,
  "totalElements": 135,
  "totalPages": 7
}
```

| Trường | Ý nghĩa |
|---|---|
| `content` | Dữ liệu của trang này |
| `page` | Trang hiện tại, bắt đầu từ 0 |
| `size` | Số phần tử mỗi trang (sau khi server đã điều chỉnh) |
| `totalElements` | Tổng số phần tử của tất cả các trang |
| `totalPages` | Tổng số trang |

Server tự điều chỉnh tham số để tránh lạm dụng:

- `page < 0` → 0
- `size < 1` → 1
- `size > 50` → 50 (chặn kiểu xin `size=1000000` làm sập server)

Frontend:

- Trang cuối: `page == totalPages - 1`.
- Hiển thị cho người dùng thì cộng 1 (`page = 0` → "Trang 1").
- `PageResponse` là class riêng của dự án (không trả thẳng `Page` của Spring) để JSON gọn, ổn định, không lộ chi tiết nội bộ của Spring.

Các API sau **không phân trang** (trả mảng), vì số lượng nhỏ hoặc đã có giới hạn:

| API | Giới hạn |
|---|---|
| `GET /api/artist/songs` | Mọi bài của Artist (trừ DELETED) |
| `GET /api/users/me/history` | Tối đa 10 bài |
| `GET /api/genres` | 25 thể loại |
| `GET /api/artist/search-artists` | Tối đa 10 nghệ sĩ |
| 3 API gợi ý (mục 16) | Theo `limit`, tối đa 20 bài |

---

## 22. XỬ LÝ LỖI

### 22.1. Nguyên tắc

- Service phát hiện vi phạm nghiệp vụ → `throw new IllegalArgumentException("message")`.
- `GlobalExceptionHandler` (`@RestControllerAdvice`) bắt mọi lỗi ở 1 chỗ và trả JSON thống nhất `{ "message": "..." }`.
- Controller và Service không phải tự `try/catch` để trả lỗi.
- Message viết tiếng Anh, ngắn gọn, cố định để frontend có thể so sánh và dịch sang tiếng Việt.

### 22.2. Bảng loại lỗi → mã HTTP

| Loại lỗi (exception) | Mã | Message | Khi nào |
|---|---|---|---|
| `IllegalArgumentException` | 400 | Theo nội dung lỗi | Vi phạm nghiệp vụ (phần lớn lỗi trong module) |
| `MethodArgumentNotValidException` | 400 | Message trong annotation DTO, hoặc `Invalid value for <trường>` | Sai validation (`@NotBlank`, `@Size`...) hoặc sai kiểu dữ liệu ở form-data |
| `HttpMessageNotReadableException` | 400 | `Invalid request data` | JSON sai cú pháp, sai kiểu, thiếu body |
| `MissingServletRequestPartException` | 400 | `File is required` | Thiếu hẳn key file trong form-data |
| `MethodArgumentTypeMismatchException` | 400 | `Invalid parameter: <tên>` | `/api/songs/abc`, `?status=pending`, `?page=abc` |
| Chưa đăng nhập / token sai / hết hạn | 401 | `Unauthorized, please login` | |
| Bị đăng nhập nơi khác / đã đăng xuất / bị khóa / vừa đổi mật khẩu | 401 | `Your session has ended. Your account may have been logged in on another device` | |
| `AccessDeniedException` | 403 | `You do not have permission to access this resource` | Sai role |
| `DataIntegrityViolationException` | 409 | `Data already exists` | Vi phạm ràng buộc database (UNIQUE...) |
| `OptimisticLockingFailureException` | 409 | `This data was changed by someone else, please reload and try again` | 2 người cùng sửa 1 bài (mục 19.1) |
| `MaxUploadSizeExceededException` | 413 | `File is too large` | Vượt giới hạn upload tổng |
| Rate limit | 429 | `Too many requests. Please try again in X seconds` | Kèm header `Retry-After` |
| Lỗi khác của Spring (405, 415...) | Theo Spring | Theo Spring | Sai method, sai Content-Type... |
| Mọi lỗi không lường trước | 500 | `Internal server error` | Bug — ghi log đầy đủ để sửa |

### 22.3. Hai lớp kiểm tra dữ liệu

| Lớp | Ở đâu | Kiểm tra gì | Ví dụ |
|---|---|---|---|
| 1 | DTO (`@Valid` ở Controller) | Hình thức, không cần database | Có gửi không? Dài quá không? Quá 5 người không? Đúng định dạng ngày không? |
| 2 | Service | Nghiệp vụ, cần đọc database / file / giờ hiện tại | File có phải nhạc thật? Nghệ sĩ feat có tồn tại? Lịch có ở tương lai? Bài có đang `PENDING`? Bài có phải của mình? Thể loại có tồn tại? Canvas có đủ 7–10 giây? Mốc thời gian lời bài hát có tăng dần, có vượt độ dài bài? |

---

## PHẦN E — TỪ ĐIỂN API: 29 THẺ, MỖI API 1 THẺ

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
| Người nghe | E1 → E11 | Mọi tài khoản đã đăng nhập |
| Nghệ sĩ | E12 → E25 | Chỉ tài khoản `ARTIST` |
| Quản trị viên | E26 → E29 | Chỉ tài khoản `ADMIN` |

### E0. Những điều chung cho cả 29 API

#### E0.1. Địa chỉ server và token

| Môi trường | Base URL |
|---|---|
| Máy chủ thật (VPS) | `http://157.66.100.87:8080` |
| Backend chạy trên máy của bạn | `http://localhost:8080` |
| App chạy trên máy ảo hoặc điện thoại thật | Xem M2 của `docs/user.md` |

**Cả 29 API đều cần đăng nhập.** Request nào cũng phải có header:

```http
Authorization: Bearer <token>
```

Token lấy từ API đăng nhập của module User (`POST /api/auth/login`, xem `docs/user.md` E3). Chưa đăng nhập thì không xem được cả danh sách bài hát.

Riêng file nhạc, ảnh, video không cần token (E0.8).

> **Cẩn thận:** Máy chủ hiện chạy `http`, chưa có `https`. Web chạy trên Vercel (`https`) sẽ bị trình duyệt chặn khi gọi API và khi tải file nhạc, ảnh, video từ máy chủ này. Cách xử lý: W1.3. App mobile bản cài thật: M3 của `docs/user.md`.

#### E0.2. Ba kiểu gửi dữ liệu lên

| Kiểu | Dùng ở | Cách gửi |
|---|---|---|
| Không có body | Mọi API `GET`, và vài API `PUT`, `DELETE` | Chỉ cần đường dẫn và token |
| Tham số query (sau dấu `?`) | Danh sách, tìm kiếm, gợi ý | Ví dụ `/api/songs?page=0&size=20`. Với axios truyền qua `params`, axios tự ghép và tự mã hóa |
| JSON | Sửa bài, đổi lịch, lời bài hát, từ chối, gỡ bài | Header `Content-Type: application/json`, body là JSON |
| form-data | Đăng bài, đổi ảnh bìa, đổi canvas | Dùng `FormData`, không tự đặt `Content-Type` (để thư viện tự điền) |

Tham số là danh sách (ví dụ `excludeIds`, `genreIds`) gửi bằng cách lặp tên: `excludeIds=12&excludeIds=15`. Viết `excludeIds=12,15` cũng được.

Với axios, tham số là mảng mặc định bị viết thành `excludeIds[]=12`, server không hiểu. Cách sửa: W3.1.

#### E0.3. Dữ liệu trả về

Khi thành công (mã 200), server trả 1 trong các kiểu:

| Kiểu | Gặp ở |
|---|---|
| Câu thông báo `{ "message": "..." }` | E4, E20, E25 |
| 1 bài hát cho người nghe (`SongResponse`) | E3. Các trường: bảng ở E1 |
| 1 bài hát đầy đủ cho nghệ sĩ và Admin (`SongManageResponse`) | E12, E15 → E19, E21, E22, E27 → E29. Các trường thêm: bảng ở E12 |
| 1 trang bài hát (`PageResponse`, E0.7) | E1, E2, E26 |
| Trang nghệ sĩ (`ArtistSongsResponse`): thông tin nghệ sĩ và 1 trang bài hát trong trường `songs` | E5 |
| Mảng | E6, E7, E9 → E11, E13, E14 |
| Lời bài hát (`LyricsResponse`) | E8, E23, E24 |

Khi thất bại (mọi mã khác 200), server luôn trả đúng 1 dạng:

```json
{ "message": "..." }
```

Về câu `message`:

- Message là tiếng Anh, cố định từng chữ. Frontend so sánh đúng chuỗi để chọn câu tiếng Việt hiển thị. Câu tiếng Việt gợi ý: bảng W5.3.
- Vài message có phần thay đổi (số dòng, số giây, id): `Line N: ...`, `Only X/Y lines ...`, `Canvas video ... (current: Xs)`, `Featured artist is not available: <id>`, `Invalid parameter: <tên>`, `Invalid value for <tên trường>`, `Too many requests ...`. So khớp bằng biểu thức chính quy (W5.1).
- Trường không có giá trị vẫn có mặt trong JSON với giá trị `null` (ví dụ `"coverUrl": null`). Frontend phải xử lý `null`.

#### E0.4. Ý nghĩa các mã trạng thái (status code)

| Mã | Nghĩa | Frontend làm gì |
|---|---|---|
| 200 | Thành công | Xử lý dữ liệu trả về |
| 400 | Dữ liệu sai mẫu, hoặc vi phạm luật nghiệp vụ | Hiện câu tiếng Việt tương ứng message |
| 401 | Chưa đăng nhập, hoặc token hết hiệu lực | Xóa token, về trang đăng nhập |
| 403 | Đăng nhập rồi nhưng không đủ quyền (ví dụ người nghe gọi API của nghệ sĩ) | Báo không có quyền, ẩn chức năng |
| 409 | Dữ liệu vừa bị người khác sửa cùng lúc | Tải lại dữ liệu rồi cho làm lại |
| 413 | File quá lớn | Báo chọn file nhỏ hơn |
| 415 | Gửi sai kiểu dữ liệu (ví dụ JSON vào API cần form-data) | Lỗi code frontend |
| 429 | Gửi quá nhiều request | Đọc header `Retry-After` (số giây), khóa nút đúng chừng đó giây |
| 500 | Lỗi máy chủ | Báo "hệ thống gặp sự cố", báo backend |
| Không có mã nào | Lỗi mạng: mất mạng, sai địa chỉ, máy chủ tắt, bị chặn `http` | Báo "Không kết nối được máy chủ" |

#### E0.5. Lỗi chung, API nào cũng có thể gặp

Các lỗi dưới đây không lặp lại trong từng thẻ. Mỗi thẻ chỉ liệt kê lỗi riêng của API đó.

| Mã | `message` | Gặp ở | Khi nào | Giao diện nên làm |
|---|---|---|---|---|
| 400 | `Invalid request data` | API gửi JSON | JSON sai cú pháp, thiếu body, sai kiểu dữ liệu, ngày giờ sai dạng | Lỗi code frontend: kiểm tra lại JSON gửi đi |
| 401 | `Unauthorized, please login` | Mọi API | Không gửi token, token sai hoặc hết hạn (24 giờ), hoặc tài khoản bị chủ dự án thu hồi quyền vào web | Xóa token, về trang đăng nhập |
| 401 | `Your session has ended. Your account may have been logged in on another device` | Mọi API | Phiên đã bị thay hoặc xóa: đăng nhập ở nơi khác, đã đăng xuất, bị Admin khóa, vừa đổi mật khẩu / email | Xóa token, báo cho người dùng, về trang đăng nhập |
| 403 | `You do not have permission to access this resource` | API nghệ sĩ (E12 → E25), API Admin (E26 → E29) | Sai role: người nghe gọi API nghệ sĩ, nghệ sĩ gọi API Admin... | Gọi lại hồ sơ (role có thể vừa đổi), ẩn chức năng |
| 429 | `Too many requests. Please try again in N seconds` | Mọi API | Quá 100 request / 60 giây trên 1 tài khoản, tính chung mọi module | Đọc header `Retry-After`, khóa nút đúng số giây |
| 500 | `Internal server error` | Mọi API | Lỗi phía máy chủ (bug, MySQL / Redis / MongoDB không chạy) | Báo "hệ thống gặp sự cố", báo backend kèm thời điểm và API bị lỗi |

#### E0.6. Ngày giờ

- Mọi ngày giờ (`releaseAt`, `createdAt`, `playedAt`...) là giờ Việt Nam, dạng `2026-12-24T20:00:00`: năm-tháng-ngày, chữ `T`, giờ:phút:giây.
- Không có `Z`, không có `+07:00`. Có thể có phần lẻ giây, ví dụ `2026-12-20T09:15:02.481375`.
- Hiển thị: dùng thẳng, không cộng trừ 7 tiếng.
- Gửi lên (`releaseAt`): cũng giờ Việt Nam, đúng dạng trên. Không dùng `toISOString()` của JavaScript (đổi sang giờ quốc tế, lệch 7 tiếng). Cách tạo chuỗi đúng: W6.8.
- `durationSeconds` là số giây: `214` hiển thị thành `3:34`.

#### E0.7. Phân trang

E1, E2, E26 trả về 1 "trang" (`PageResponse`). E5 cũng vậy, nhưng trang bài hát nằm trong trường `songs`:

```json
{
  "content": [],
  "page": 0,
  "size": 20,
  "totalElements": 135,
  "totalPages": 7
}
```

| Trường | Ý nghĩa |
|---|---|
| `content` | Các phần tử của trang này |
| `page` | Trang hiện tại, bắt đầu từ 0 |
| `size` | Số phần tử mỗi trang (sau khi server đã điều chỉnh) |
| `totalElements` | Tổng số phần tử của mọi trang |
| `totalPages` | Tổng số trang. Trang cuối là `totalPages - 1` |

Server tự điều chỉnh: `page` âm thành 0; `size` nhỏ hơn 1 thành 1, lớn hơn 50 thành 50.

#### E0.8. File nhạc, ảnh, video (không phải API)

`audioUrl`, `coverUrl`, `canvasUrl`, `avatarUrl` là đường dẫn tương đối, dạng `/uploads/songs/audio/<tên ngẫu nhiên>.mp3`. Mở file bằng cách ghép base URL:

```js
const src = BASE_URL + song.audioUrl;   // http://157.66.100.87:8080/uploads/songs/audio/7b1e....mp3
```

| Điều cần biết | Chi tiết |
|---|---|
| Cần token không | Không. Ai có đường dẫn cũng mở được |
| Giới hạn tần suất | Không tính |
| Tua nhạc | Được: server trả từng đoạn file (mã 206) khi trình phát xin, nên tua tới đâu tải tới đó (mục A12) |
| Bị chặn khi | Web chạy `https` (W1.3). App bản cài thật chưa cho phép `http` (`docs/user.md` M3) |
| Đổi file | Mỗi lần đổi ảnh bìa / canvas là 1 tên file mới, nên không sợ hiện lại file cũ còn nhớ trong bộ nhớ đệm |

Nghe 1 bài = gán `BASE_URL + audioUrl` cho trình phát và gọi E4 để tính lượt nghe. Hai việc này tách rời nhau.

#### E0.9. Cách đọc 1 thẻ API

| Phần của thẻ | Cho biết |
|---|---|
| Tiêu đề và dòng ngay dưới | Số thẻ, tên chức năng, method và đường dẫn |
| Bảng thông tin | Ứng với use case nào trong sơ đồ của nhóm, ai gọi được, chỗ đọc thêm |
| Gửi lên | Tham số trên đường dẫn, tham số query, body JSON hoặc form-data, kèm luật từng trường |
| Thành công | Ví dụ JSON trả về, ý nghĩa từng trường |
| Lỗi riêng | Lỗi của riêng API này: mã, message, khi nào gặp, giao diện nên làm gì. Lỗi chung xem E0.5 |
| Server làm gì | Các bước xử lý bên trong và dữ liệu nào bị thay đổi |
| Thử nhanh | Lệnh `curl` để gọi thử |
| Lưu ý cho frontend | Những chỗ dễ làm sai |

Về lệnh `curl`:

- Chạy được trong Git Bash (Windows) và Terminal (macOS, Linux).
- Ai không quen dòng lệnh thì dùng Postman với đúng method, đường dẫn, header, body như trong thẻ (N6, `postman_test/song.md`).
- Chạy trước 1 dòng `TOKEN=<dán token vào đây>`. Token của người nghe gọi được E1 → E11, của nghệ sĩ gọi thêm được E12 → E25, của Admin gọi E1 → E11 và E26 → E29.

---

### E1. Danh sách bài hát đang phát hành

`GET /api/songs`

| Mục | Thông tin |
|---|---|
| Use case | UC20 Xem danh sách bài hát |
| Ai gọi được | Mọi tài khoản đã đăng nhập (`USER`, `ARTIST`, `ADMIN`) |
| Token | Cần: header `Authorization: Bearer <token>` |
| Giới hạn | 100 request / 60 giây / tài khoản |
| Đọc thêm | Nghiệp vụ: mục 11.1, 13.4, 21. Code: `SongController.getSongs` → `SongService.getPublishedSongs` (C11, C18) |

#### Gửi lên

Tham số sau dấu `?` (query):

| Tham số | Bắt buộc | Mặc định | Luật |
|---|---|---|---|
| `genreId` | Không | (không lọc) | Mã thể loại (E6). Có thì chỉ lấy bài thuộc thể loại đó |
| `page` | Không | `0` | Số trang, bắt đầu từ 0. Số âm được coi là 0 |
| `size` | Không | `20` | Số bài mỗi trang, từ 1 đến 50. Nhỏ hơn 1 thì thành 1, lớn hơn 50 thì thành 50 |

Ví dụ: `/api/songs?genreId=5&page=0&size=20`

#### Thành công

Mã 200, trả về:

```json
{
  "content": [
    {
      "id": 40,
      "title": "Chiều Mưa",
      "audioUrl": "/uploads/songs/audio/7b1e4f2a-9c3d-4e5f-8a6b-1c2d3e4f5a6b.mp3",
      "coverUrl": "/uploads/songs/covers/a90f3c2d-1b4e-4f6a-9c8d-7e6f5a4b3c11.jpg",
      "canvasUrl": null,
      "durationSeconds": 214,
      "playCount": 1520,
      "releaseAt": "2026-12-24T20:00:00",
      "artistId": 3,
      "artistName": "Mây Chiều",
      "featuredArtists": [
        {
          "id": 9,
          "artistName": "Gió Sớm"
        }
      ],
      "genreId": 5,
      "genreName": "Ballad"
    }
  ],
  "page": 0,
  "size": 20,
  "totalElements": 135,
  "totalPages": 7
}
```

Kết quả là 1 "trang" (`PageResponse`, E0.7). Mỗi phần tử trong `content` là 1 bài (`SongResponse`):

| Trường | Kiểu | Ý nghĩa |
|---|---|---|
| `id` | số | Mã bài hát. Dùng để gọi các API khác (`{songId}`) |
| `title` | chuỗi | Tên bài |
| `audioUrl` | chuỗi | Đường dẫn file nhạc, dạng `/uploads/songs/audio/<tên ngẫu nhiên>.mp3` (hoặc `.wav`). Phát bằng `BASE_URL + audioUrl`, không cần token (E0.8) |
| `coverUrl` | chuỗi hoặc `null` | Ảnh bìa. `null` thì hiện ảnh mặc định |
| `canvasUrl` | chuỗi hoặc `null` | Video nền 7–10 giây. `null` thì hiện ảnh bìa |
| `durationSeconds` | số | Độ dài bài, tính bằng giây. `214` nghĩa là 3:34 |
| `playCount` | số | Tổng lượt nghe |
| `releaseAt` | chuỗi | Thời điểm phát hành, giờ Việt Nam, dạng `2026-12-24T20:00:00` (E0.6) |
| `artistId` | số | Mã nghệ sĩ hát chính. Mở trang nghệ sĩ bằng E5 |
| `artistName` | chuỗi | Nghệ danh của nghệ sĩ hát chính |
| `featuredArtists` | mảng | Nghệ sĩ góp giọng (feat), mỗi phần tử `{ id, artistName }`. Chỉ gồm người còn hoạt động. Có thể là `[]` |
| `genreId` | số hoặc `null` | Mã thể loại. `null` với bài đăng từ trước khi có thể loại |
| `genreName` | chuỗi hoặc `null` | Tên thể loại. `null` thì ẩn nhãn thể loại |

#### Lỗi riêng

| Mã | `message` | Khi nào | Giao diện nên làm |
|---|---|---|---|
| 400 | `Invalid parameter: genreId` | `genreId` không phải số |  |
| 400 | `Invalid parameter: page` | `page` không phải số |  |
| 400 | `Invalid parameter: size` | `size` không phải số |  |

Lỗi chung của mọi API (401, 429, 500): xem E0.5.

#### Server làm gì

1. Chỉ lấy bài đang phát hành: đã được duyệt, đã tới giờ phát hành, nghệ sĩ hát chính còn hoạt động (mục 8.4).
2. Có `genreId` thì lọc thêm theo thể loại.
3. Sắp xếp bài phát hành mới nhất lên đầu (theo `releaseAt` giảm dần), rồi cắt đúng trang cần lấy.

Dữ liệu thay đổi: không có.

#### Thử nhanh

Chạy trước 1 dòng `TOKEN=<token của bạn>`, rồi:

```bash
curl -X GET "http://157.66.100.87:8080/api/songs?genreId=5&page=0&size=20" \
  -H "Authorization: Bearer $TOKEN"
```

#### Lưu ý cho frontend

- `genreId` không tồn tại thì không báo lỗi, chỉ trả trang rỗng (`content: []`).
- Trang cuối: `page == totalPages - 1`. Hiện cho người dùng thì cộng 1 (`page = 0` là "Trang 1").
- Không có lựa chọn sắp xếp khác (ví dụ "nghe nhiều nhất"): luôn là mới phát hành trước.
- Danh sách dài thì làm kiểu cuộn tới đâu tải tới đó: W6.1 (web), M7 (mobile).

---

### E2. Tìm kiếm bài hát

`GET /api/songs/search`

| Mục | Thông tin |
|---|---|
| Use case | UC21 Tìm kiếm bài hát |
| Ai gọi được | Mọi tài khoản đã đăng nhập (`USER`, `ARTIST`, `ADMIN`) |
| Token | Cần: header `Authorization: Bearer <token>` |
| Giới hạn | 100 request / 60 giây / tài khoản |
| Đọc thêm | Nghiệp vụ: mục 11.2. Code: `SongController.searchSongs` → `SongService.searchSongs` (C11, C18) |

#### Gửi lên

Tham số sau dấu `?` (query):

| Tham số | Bắt buộc | Mặc định | Luật |
|---|---|---|---|
| `keyword` | Không | `""` | Từ khóa. Khớp 1 phần, không phân biệt hoa thường. Bỏ dấu cách 2 đầu trước khi tìm |
| `page` | Không | `0` | Như E1 |
| `size` | Không | `20` | Như E1 |

Ví dụ: `/api/songs/search?keyword=may%20chieu&page=0&size=20`

#### Thành công

Mã 200, trả về:

```json
{
  "content": [
    {
      "id": 40,
      "title": "Chiều Mưa",
      "audioUrl": "/uploads/songs/audio/7b1e4f2a-9c3d-4e5f-8a6b-1c2d3e4f5a6b.mp3",
      "coverUrl": "/uploads/songs/covers/a90f3c2d-1b4e-4f6a-9c8d-7e6f5a4b3c11.jpg",
      "canvasUrl": null,
      "durationSeconds": 214,
      "playCount": 1520,
      "releaseAt": "2026-12-24T20:00:00",
      "artistId": 3,
      "artistName": "Mây Chiều",
      "featuredArtists": [
        {
          "id": 9,
          "artistName": "Gió Sớm"
        }
      ],
      "genreId": 5,
      "genreName": "Ballad"
    }
  ],
  "page": 0,
  "size": 20,
  "totalElements": 3,
  "totalPages": 1
}
```

Giống hệt E1: 1 trang bài hát.

#### Lỗi riêng

| Mã | `message` | Khi nào | Giao diện nên làm |
|---|---|---|---|
| 400 | `Invalid parameter: page` | `page` không phải số |  |
| 400 | `Invalid parameter: size` | `size` không phải số |  |

Lỗi chung của mọi API (401, 429, 500): xem E0.5.

#### Server làm gì

1. Từ khóa rỗng (hoặc không gửi): trả kết quả giống hệt E1 không lọc.
2. Tìm từ khóa ở 3 nơi: tên bài, nghệ danh nghệ sĩ hát chính, nghệ danh nghệ sĩ góp giọng (chỉ người còn hoạt động).
3. Chỉ lấy bài đang phát hành. 1 bài khớp nhiều chỗ vẫn chỉ xuất hiện 1 lần.
4. Sắp xếp và cắt trang như E1.

Dữ liệu thay đổi: không có.

#### Thử nhanh

Chạy trước 1 dòng `TOKEN=<token của bạn>`, rồi:

```bash
curl -X GET "http://157.66.100.87:8080/api/songs/search?keyword=may%20chieu&page=0&size=20" \
  -H "Authorization: Bearer $TOKEN"
```

#### Lưu ý cho frontend

- Có dấu cách hoặc chữ tiếng Việt trong từ khóa thì phải mã hóa đường dẫn: axios tự làm nếu truyền qua `params`; tự ghép chuỗi thì dùng `encodeURIComponent(keyword)`.
- Chờ người dùng ngừng gõ khoảng 300ms rồi mới gọi (debounce), tránh gửi 1 request cho mỗi phím bấm và chạm giới hạn 100 request / phút.
- Tìm không dấu (gõ `may chieu`) có ra bài có dấu (`Mây Chiều`) hay không là do cách database được tạo. Hãy thử trên máy chủ thật trước khi hứa với người dùng.

---

### E3. Chi tiết 1 bài hát

`GET /api/songs/{songId}`

| Mục | Thông tin |
|---|---|
| Use case | UC22 Xem chi tiết bài hát |
| Ai gọi được | Mọi tài khoản đã đăng nhập (`USER`, `ARTIST`, `ADMIN`) |
| Token | Cần: header `Authorization: Bearer <token>` |
| Giới hạn | 100 request / 60 giây / tài khoản |
| Đọc thêm | Nghiệp vụ: mục 11.3. Code: `SongController.getSong` → `SongService.getPublishedSong` (C11, C18) |

#### Gửi lên

Trên đường dẫn: `{songId}` là số (mã bài hoặc mã nghệ sĩ). Ví dụ `/api/songs/40`.

#### Thành công

Mã 200, trả về:

```json
{
  "id": 40,
  "title": "Chiều Mưa",
  "audioUrl": "/uploads/songs/audio/7b1e4f2a-9c3d-4e5f-8a6b-1c2d3e4f5a6b.mp3",
  "coverUrl": "/uploads/songs/covers/a90f3c2d-1b4e-4f6a-9c8d-7e6f5a4b3c11.jpg",
  "canvasUrl": null,
  "durationSeconds": 214,
  "playCount": 1520,
  "releaseAt": "2026-12-24T20:00:00",
  "artistId": 3,
  "artistName": "Mây Chiều",
  "featuredArtists": [
    {
      "id": 9,
      "artistName": "Gió Sớm"
    }
  ],
  "genreId": 5,
  "genreName": "Ballad"
}
```

1 bài (`SongResponse`), ý nghĩa từng trường xem E1.

#### Lỗi riêng

| Mã | `message` | Khi nào | Giao diện nên làm |
|---|---|---|---|
| 400 | `Song does not exist` | Không có bài với id đó, hoặc bài chưa / không còn phát hành: đang chờ duyệt, bị từ chối, bị ẩn, đã xóa, chưa tới giờ phát hành, hoặc nghệ sĩ bị khóa | Quay về danh sách, tải lại dữ liệu |
| 400 | `Invalid parameter: songId` | `{songId}` trên đường dẫn không phải số (ví dụ gõ nhầm `undefined`) |  |

Lỗi chung của mọi API (401, 429, 500): xem E0.5.

#### Server làm gì

1. Tìm bài theo id, chỉ trong các bài đang phát hành (mục 8.4).

Dữ liệu thay đổi: không có.

#### Thử nhanh

Chạy trước 1 dòng `TOKEN=<token của bạn>`, rồi:

```bash
curl -X GET "http://157.66.100.87:8080/api/songs/40" \
  -H "Authorization: Bearer $TOKEN"
```

#### Lưu ý cho frontend

- Bài vừa bị nghệ sĩ ẩn, bị Admin gỡ hoặc nghệ sĩ vừa bị khóa thì API này báo `Song does not exist`. Giao diện nên hiện "Bài hát không còn khả dụng" rồi quay về danh sách.
- Mở 1 bài từ đường dẫn chia sẻ (ví dụ `/song/40`) thì gọi API này để lấy dữ liệu.

---

### E4. Ghi nhận lượt nghe

`POST /api/songs/{songId}/play`

| Mục | Thông tin |
|---|---|
| Use case | UC24 Tăng lượt nghe (đi kèm UC23 Phát bài hát) |
| Ai gọi được | Mọi tài khoản đã đăng nhập (`USER`, `ARTIST`, `ADMIN`) |
| Token | Cần: header `Authorization: Bearer <token>` |
| Giới hạn | 100 request / 60 giây / tài khoản |
| Đọc thêm | Nghiệp vụ: mục 11.4, 11.5, 12. Code: `SongController.play` → `SongService.play` (C11, C12) |

#### Gửi lên

Trên đường dẫn: `{songId}` là số (mã bài hoặc mã nghệ sĩ). Ví dụ `/api/songs/40/play`.

Không có body.

#### Thành công

Mã 200, trả về:

```json
{
  "message": "Play recorded"
}
```

Luôn trả câu này khi bài hợp lệ, kể cả khi lượt nghe không được tính (vì người này vừa nghe bài đó chưa tới 30 giây trước).

#### Lỗi riêng

| Mã | `message` | Khi nào | Giao diện nên làm |
|---|---|---|---|
| 400 | `Song does not exist` | Không có bài với id đó, hoặc bài chưa / không còn phát hành: đang chờ duyệt, bị từ chối, bị ẩn, đã xóa, chưa tới giờ phát hành, hoặc nghệ sĩ bị khóa | Quay về danh sách, tải lại dữ liệu |
| 400 | `Invalid parameter: songId` | `{songId}` trên đường dẫn không phải số (ví dụ gõ nhầm `undefined`) |  |

Lỗi chung của mọi API (401, 429, 500): xem E0.5.

#### Server làm gì

1. Kiểm tra bài đang phát hành.
2. Hỏi Redis: người này đã nghe bài này trong 30 giây vừa qua chưa? (khóa `play:{songId}:{email}`, sống 30 giây). Chưa thì lượt này được tính.
3. Được tính: cộng 1 vào `play_count` của bài, và ghi 1 dòng lịch sử nghe vào MongoDB. Việc ghi lịch sử chạy nền, không bắt người dùng chờ.
4. Redis lỗi: vẫn tính lượt nghe (ưu tiên không làm hỏng việc nghe nhạc).

Dữ liệu thay đổi:

- MySQL: `songs.play_count` + 1 (nếu được tính).
- MongoDB: thêm 1 document vào `listening_history` (nếu được tính).
- Redis: tạo khóa `play:{songId}:{email}` sống 30 giây.

#### Thử nhanh

Chạy trước 1 dòng `TOKEN=<token của bạn>`, rồi:

```bash
curl -X POST "http://157.66.100.87:8080/api/songs/40/play" \
  -H "Authorization: Bearer $TOKEN"
```

#### Lưu ý cho frontend

- API này không trả file nhạc. Phát nhạc bằng cách gán `BASE_URL + audioUrl` cho trình phát (E0.8). Đây là 2 việc tách rời.
- Gọi 1 lần khi bài bắt đầu phát. Không gọi lại khi tạm dừng rồi phát tiếp, khi tua.
- Lỗi của API này không được làm dừng nhạc: chỉ cần bỏ qua (hoặc ghi log).
- Không cần tự chống đếm trùng: server đã lo (30 giây).
- Muốn cập nhật mục "Nghe gần đây" (E7) ngay sau đó thì đợi khoảng 1 giây, vì lịch sử được ghi chạy nền.

---

### E5. Trang nghệ sĩ

`GET /api/songs/artists/{artistId}`

| Mục | Thông tin |
|---|---|
| Use case | UC25 Xem bài hát của một Artist |
| Ai gọi được | Mọi tài khoản đã đăng nhập (`USER`, `ARTIST`, `ADMIN`) |
| Token | Cần: header `Authorization: Bearer <token>` |
| Giới hạn | 100 request / 60 giây / tài khoản |
| Đọc thêm | Nghiệp vụ: mục 11.6. Code: `SongController.getArtistPage` → `SongService.getArtist`, `getArtistSongs` (C11, C18) |

#### Gửi lên

Trên đường dẫn: `{artistId}` là số (mã bài hoặc mã nghệ sĩ). Ví dụ `/api/songs/artists/3`.

Tham số sau dấu `?` (query):

| Tham số | Bắt buộc | Mặc định | Luật |
|---|---|---|---|
| `page` | Không | `0` | Như E1 |
| `size` | Không | `20` | Như E1 |

Ví dụ: `/api/songs/artists/3?page=0&size=20`

#### Thành công

Mã 200, trả về:

```json
{
  "artistId": 3,
  "artistName": "Mây Chiều",
  "bio": "Ca sĩ, nhạc sĩ đến từ Đà Lạt",
  "avatarUrl": "/uploads/avatars/5f3e2d1c-0b9a-4c8d-9e7f-6a5b4c3d2e1f.jpg",
  "songs": {
    "content": [
      {
        "id": 40,
        "title": "Chiều Mưa",
        "audioUrl": "/uploads/songs/audio/7b1e4f2a-9c3d-4e5f-8a6b-1c2d3e4f5a6b.mp3",
        "coverUrl": "/uploads/songs/covers/a90f3c2d-1b4e-4f6a-9c8d-7e6f5a4b3c11.jpg",
        "canvasUrl": null,
        "durationSeconds": 214,
        "playCount": 1520,
        "releaseAt": "2026-12-24T20:00:00",
        "artistId": 3,
        "artistName": "Mây Chiều",
        "featuredArtists": [
          {
            "id": 9,
            "artistName": "Gió Sớm"
          }
        ],
        "genreId": 5,
        "genreName": "Ballad"
      }
    ],
    "page": 0,
    "size": 20,
    "totalElements": 8,
    "totalPages": 1
  }
}
```

| Trường | Kiểu | Ý nghĩa |
|---|---|---|
| `artistId` | số | Mã nghệ sĩ |
| `artistName` | chuỗi | Nghệ danh |
| `bio` | chuỗi hoặc `null` | Giới thiệu nghệ sĩ |
| `avatarUrl` | chuỗi hoặc `null` | Ảnh đại diện, hiện bằng `BASE_URL + avatarUrl` |
| `songs` | trang | 1 trang bài hát (như E1) gồm bài người này hát chính hoặc góp giọng, đang phát hành, mới nhất trước |

#### Lỗi riêng

| Mã | `message` | Khi nào | Giao diện nên làm |
|---|---|---|---|
| 400 | `Artist does not exist` | Không có tài khoản với id đó, hoặc người đó không phải nghệ sĩ, hoặc đang bị khóa / vô hiệu hóa / đã xóa | Quay về trang trước |
| 400 | `Invalid parameter: artistId` | `{artistId}` trên đường dẫn không phải số (ví dụ gõ nhầm `undefined`) |  |
| 400 | `Invalid parameter: page` | `page` không phải số |  |
| 400 | `Invalid parameter: size` | `size` không phải số |  |

Lỗi chung của mọi API (401, 429, 500): xem E0.5.

#### Server làm gì

1. Tìm tài khoản theo id, phải là nghệ sĩ đang hoạt động.
2. Lấy các bài đang phát hành mà người này hát chính hoặc được góp giọng, sắp xếp và cắt trang như E1.

Dữ liệu thay đổi: không có.

#### Thử nhanh

Chạy trước 1 dòng `TOKEN=<token của bạn>`, rồi:

```bash
curl -X GET "http://157.66.100.87:8080/api/songs/artists/3?page=0&size=20" \
  -H "Authorization: Bearer $TOKEN"
```

#### Lưu ý cho frontend

- Mở trang này khi người dùng bấm vào nghệ danh trong 1 bài: dùng `artistId` (hát chính) hoặc `featuredArtists[i].id` (góp giọng).
- Khi lật sang trang 2, 3... chỉ phần `songs` thay đổi, phần thông tin nghệ sĩ giữ nguyên.

---

### E6. Danh sách thể loại

`GET /api/genres`

| Mục | Thông tin |
|---|---|
| Use case | Không có trong sơ đồ (thêm sau) |
| Ai gọi được | Mọi tài khoản đã đăng nhập (`USER`, `ARTIST`, `ADMIN`) |
| Token | Cần: header `Authorization: Bearer <token>` |
| Giới hạn | 100 request / 60 giây / tài khoản |
| Đọc thêm | Nghiệp vụ: mục 13. Code: `GenreController.getGenres` → `SongService.getGenres` (C18) |

#### Gửi lên

Không gửi gì thêm, chỉ cần token.

#### Thành công

Mã 200, trả về:

```json
[
  {
    "id": 1,
    "name": "Acoustic"
  },
  {
    "id": 5,
    "name": "Ballad"
  },
  {
    "id": 24,
    "name": "Chill"
  }
]
```

Mảng thể loại `{ id, name }`, sắp xếp theo tên A → Z. Database mẫu có 25 thể loại (mục 24.2a); ví dụ trên chỉ hiện 3.

#### Lỗi riêng

API này không có lỗi riêng.

Lỗi chung của mọi API (401, 429, 500): xem E0.5.

#### Server làm gì

1. Đọc toàn bộ bảng `genres`, sắp xếp theo tên.

Dữ liệu thay đổi: không có.

#### Thử nhanh

Chạy trước 1 dòng `TOKEN=<token của bạn>`, rồi:

```bash
curl -X GET "http://157.66.100.87:8080/api/genres" \
  -H "Authorization: Bearer $TOKEN"
```

#### Lưu ý cho frontend

- **Không** viết cứng id thể loại trong code (ví dụ `Chill = 24`): id có thể khác giữa máy chủ thật và máy của bạn. Luôn lấy từ API này.
- Danh sách gần như không đổi: gọi 1 lần lúc mở app rồi giữ lại dùng cho cả ô chọn thể loại khi đăng bài, bộ lọc E1 và mục gợi ý E11.

---

### E7. Nghe gần đây của tôi

`GET /api/users/me/history`

| Mục | Thông tin |
|---|---|
| Use case | Không có trong sơ đồ (thêm sau) |
| Ai gọi được | Mọi tài khoản đã đăng nhập (`USER`, `ARTIST`, `ADMIN`) |
| Token | Cần: header `Authorization: Bearer <token>` |
| Giới hạn | 100 request / 60 giây / tài khoản |
| Đọc thêm | Nghiệp vụ: mục 12. Code: `ListeningHistoryController.getMyHistory` → `ListeningHistoryService.getRecentSongs` (C12, C21) |

#### Gửi lên

Không gửi gì thêm, chỉ cần token.

#### Thành công

Mã 200, trả về:

```json
[
  {
    "song": {
      "id": 40,
      "title": "Chiều Mưa",
      "audioUrl": "/uploads/songs/audio/7b1e4f2a-9c3d-4e5f-8a6b-1c2d3e4f5a6b.mp3",
      "coverUrl": "/uploads/songs/covers/a90f3c2d-1b4e-4f6a-9c8d-7e6f5a4b3c11.jpg",
      "canvasUrl": null,
      "durationSeconds": 214,
      "playCount": 1520,
      "releaseAt": "2026-12-24T20:00:00",
      "artistId": 3,
      "artistName": "Mây Chiều",
      "featuredArtists": [
        {
          "id": 9,
          "artistName": "Gió Sớm"
        }
      ],
      "genreId": 5,
      "genreName": "Ballad"
    },
    "playedAt": "2026-12-24T20:05:13.204118"
  }
]
```

Mảng tối đa 10 phần tử, bài nghe gần nhất đứng đầu. Chưa nghe bài nào thì là `[]`.

| Trường | Kiểu | Ý nghĩa |
|---|---|---|
| `song` | bài hát | 1 bài (`SongResponse`, như E1) |
| `playedAt` | chuỗi | Lần gần nhất người dùng nghe bài này (giờ Việt Nam) |

#### Lỗi riêng

| Mã | `message` | Khi nào | Giao diện nên làm |
|---|---|---|---|
| 500 | `Internal server error` | MongoDB (nơi cất lịch sử) đang không chạy | Báo backend kèm thời điểm và API bị lỗi |

Lỗi chung của mọi API (401, 429, 500): xem E0.5.

#### Server làm gì

1. Lấy 100 lượt nghe mới nhất của người dùng trong MongoDB.
2. Mỗi bài chỉ giữ lần nghe gần nhất (1 bài nghe 5 lần vẫn chỉ hiện 1 lần).
3. Bỏ bài không còn phát hành (bị ẩn, bị gỡ, nghệ sĩ bị khóa...). Bài hiện lại thì cũng tự xuất hiện lại trong lịch sử.
4. Giữ đúng thứ tự, lấy tối đa 10 bài.

Dữ liệu thay đổi: không có.

#### Thử nhanh

Chạy trước 1 dòng `TOKEN=<token của bạn>`, rồi:

```bash
curl -X GET "http://157.66.100.87:8080/api/users/me/history" \
  -H "Authorization: Bearer $TOKEN"
```

#### Lưu ý cho frontend

- Lịch sử chỉ được ghi qua E4. Không có API xóa lịch sử.
- Dữ liệu lịch sử được giữ 90 ngày (mục 12).
- Hiện "15 phút trước": lấy giờ máy hiện tại trừ `playedAt`. Không cộng trừ 7 tiếng (E0.6).

---

### E8. Lời bài hát (người nghe)

`GET /api/songs/{songId}/lyrics`

| Mục | Thông tin |
|---|---|
| Use case | Không có trong sơ đồ (thêm sau) |
| Ai gọi được | Mọi tài khoản đã đăng nhập (`USER`, `ARTIST`, `ADMIN`) |
| Token | Cần: header `Authorization: Bearer <token>` |
| Giới hạn | 100 request / 60 giây / tài khoản |
| Đọc thêm | Nghiệp vụ: mục 15. Code: `LyricsController.getLyrics` → `LyricsService.getPublishedLyrics` (C15, C21) |

#### Gửi lên

Trên đường dẫn: `{songId}` là số (mã bài hoặc mã nghệ sĩ). Ví dụ `/api/songs/40/lyrics`.

#### Thành công

Mã 200, trả về:

```json
{
  "songId": 40,
  "synced": true,
  "content": "[00:12.50] Chiều nay mưa rơi bên hiên\n[00:17.20] Nhớ em như nhớ một miền\n[00:22.00]",
  "lines": [
    {
      "timeMs": 12500,
      "text": "Chiều nay mưa rơi bên hiên"
    },
    {
      "timeMs": 17200,
      "text": "Nhớ em như nhớ một miền"
    },
    {
      "timeMs": 22000,
      "text": ""
    }
  ],
  "updatedAt": "2026-12-20T10:02:41.117204"
}
```

Bài chưa có lời vẫn trả 200: `{ "songId": 40, "synced": false, "content": "", "lines": [], "updatedAt": null }`.

| Trường | Kiểu | Ý nghĩa |
|---|---|---|
| `songId` | số | Mã bài hát |
| `synced` | true / false | `true`: mỗi dòng có mốc thời gian, chạy theo nhạc được. `false`: lời thường, hoặc chưa có lời |
| `content` | chuỗi | Toàn bộ lời đã được chuẩn hóa, các dòng cách nhau bởi ký tự xuống dòng `\n`. Chưa có lời thì là `""` |
| `lines` | mảng | Từng dòng: `{ timeMs, text }`. `timeMs` là mốc tính bằng mili giây từ đầu bài (`12500` = giây thứ 12,5), hoặc `null` với lời thường. `text` có thể rỗng (đoạn nhạc không lời). Chưa có lời thì là `[]` |
| `updatedAt` | chuỗi hoặc `null` | Lần lưu lời gần nhất. `null` khi chưa có lời |

#### Lỗi riêng

| Mã | `message` | Khi nào | Giao diện nên làm |
|---|---|---|---|
| 400 | `Song does not exist` | Không có bài với id đó, hoặc bài chưa / không còn phát hành: đang chờ duyệt, bị từ chối, bị ẩn, đã xóa, chưa tới giờ phát hành, hoặc nghệ sĩ bị khóa | Quay về danh sách, tải lại dữ liệu |
| 400 | `Invalid parameter: songId` | `{songId}` trên đường dẫn không phải số (ví dụ gõ nhầm `undefined`) |  |

Lỗi chung của mọi API (401, 429, 500): xem E0.5.

#### Server làm gì

1. Kiểm tra bài đang phát hành.
2. Đọc bản lời của bài (mỗi bài tối đa 1 bản), tách thành từng dòng.

Dữ liệu thay đổi: không có.

#### Thử nhanh

Chạy trước 1 dòng `TOKEN=<token của bạn>`, rồi:

```bash
curl -X GET "http://157.66.100.87:8080/api/songs/40/lyrics" \
  -H "Authorization: Bearer $TOKEN"
```

#### Lưu ý cho frontend

- `lines: []` nghĩa là chưa có lời: hiện "Chưa có lời bài hát", không coi là lỗi.
- `synced: true` thì làm lời chạy theo nhạc: dòng đang hát là dòng cuối cùng có `timeMs` ≤ thời điểm đang phát (W6.4, M6).
- Hiện lời bằng chữ thường (React tự làm), không dùng `innerHTML` / `dangerouslySetInnerHTML`: lời do nghệ sĩ gõ, có thể chứa mã độc.

---

### E9. Gợi ý phát tiếp

`GET /api/songs/{songId}/recommendations`

| Mục | Thông tin |
|---|---|
| Use case | Không có trong sơ đồ (thêm sau) |
| Ai gọi được | Mọi tài khoản đã đăng nhập (`USER`, `ARTIST`, `ADMIN`) |
| Token | Cần: header `Authorization: Bearer <token>` |
| Giới hạn | 100 request / 60 giây / tài khoản |
| Đọc thêm | Nghiệp vụ: mục 16.2. Code: `RecommendationController.getSimilarSongs` → `RecommendationService.getSimilarSongs` (C17, C21) |

#### Gửi lên

Trên đường dẫn: `{songId}` là số (mã bài hoặc mã nghệ sĩ). Ví dụ `/api/songs/40/recommendations`.

Tham số sau dấu `?` (query):

| Tham số | Bắt buộc | Mặc định | Luật |
|---|---|---|---|
| `limit` | Không | `5` | Số bài muốn lấy, từ 1 đến 20 (ngoài khoảng thì bị kéo về 1 hoặc 20) |
| `excludeIds` | Không | (không có) | Các bài không muốn gợi ý lại (ví dụ các bài vừa phát). Lặp tên tham số: `excludeIds=12&excludeIds=15`, hoặc ngăn bằng dấu phẩy: `excludeIds=12,15` |

Ví dụ: `/api/songs/40/recommendations?limit=5&excludeIds=12&excludeIds=15`

#### Thành công

Mã 200, trả về:

```json
[
  {
    "id": 40,
    "title": "Chiều Mưa",
    "audioUrl": "/uploads/songs/audio/7b1e4f2a-9c3d-4e5f-8a6b-1c2d3e4f5a6b.mp3",
    "coverUrl": "/uploads/songs/covers/a90f3c2d-1b4e-4f6a-9c8d-7e6f5a4b3c11.jpg",
    "canvasUrl": null,
    "durationSeconds": 214,
    "playCount": 1520,
    "releaseAt": "2026-12-24T20:00:00",
    "artistId": 3,
    "artistName": "Mây Chiều",
    "featuredArtists": [
      {
        "id": 9,
        "artistName": "Gió Sớm"
      }
    ],
    "genreId": 5,
    "genreName": "Ballad"
  }
]
```

Mảng bài hát (`SongResponse`, như E1), có thể ít hơn `limit`, kể cả `[]`. Không có bài gốc và các bài trong `excludeIds`.

#### Lỗi riêng

| Mã | `message` | Khi nào | Giao diện nên làm |
|---|---|---|---|
| 400 | `Song does not exist` | Không có bài với id đó, hoặc bài chưa / không còn phát hành: đang chờ duyệt, bị từ chối, bị ẩn, đã xóa, chưa tới giờ phát hành, hoặc nghệ sĩ bị khóa | Quay về danh sách, tải lại dữ liệu |
| 400 | `Invalid parameter: songId` | `{songId}` trên đường dẫn không phải số (ví dụ gõ nhầm `undefined`) |  |
| 400 | `Invalid parameter: limit` | `limit` không phải số |  |
| 400 | `Invalid parameter: excludeIds` | Có phần tử trong `excludeIds` không phải số |  |

Lỗi chung của mọi API (401, 429, 500): xem E0.5.

#### Server làm gì

1. Bước 1: tối đa 3 bài của **cùng nghệ sĩ** (hát chính hoặc góp giọng), bài cùng thể loại với bài gốc được ưu tiên, bài nhiều lượt nghe trước.
2. Bước 2: còn thiếu thì lấy bài nhiều lượt nghe cùng thể loại của nghệ sĩ khác.
3. Bước 3: vẫn thiếu thì lấy bài nhiều lượt nghe nhất toàn hệ thống (trừ nghệ sĩ của bài gốc).
4. Không gọi sang service AI Python (khác E11).

Dữ liệu thay đổi: không có.

#### Thử nhanh

Chạy trước 1 dòng `TOKEN=<token của bạn>`, rồi:

```bash
curl -X GET "http://157.66.100.87:8080/api/songs/40/recommendations?limit=5&excludeIds=12&excludeIds=15" \
  -H "Authorization: Bearer $TOKEN"
```

#### Lưu ý cho frontend

- Dùng khi bài đang phát sắp hết, để chọn bài tự phát tiếp (hàng chờ).
- Luôn gửi `excludeIds` là các bài đã phát gần đây, nếu không sẽ phát đi phát lại vài bài.
- `excludeIds` dài quá (vài trăm id) làm đường dẫn rất dài: chỉ gửi khoảng 20–30 bài gần nhất.

---

### E10. Bài khác của cùng nghệ sĩ

`GET /api/songs/{songId}/recommendations/artist`

| Mục | Thông tin |
|---|---|
| Use case | Không có trong sơ đồ (thêm sau) |
| Ai gọi được | Mọi tài khoản đã đăng nhập (`USER`, `ARTIST`, `ADMIN`) |
| Token | Cần: header `Authorization: Bearer <token>` |
| Giới hạn | 100 request / 60 giây / tài khoản |
| Đọc thêm | Nghiệp vụ: mục 16.3. Code: `RecommendationController.getArtistSongs` → `RecommendationService.getArtistSongs` (C17, C21) |

#### Gửi lên

Trên đường dẫn: `{songId}` là số (mã bài hoặc mã nghệ sĩ). Ví dụ `/api/songs/40/recommendations/artist`.

Tham số sau dấu `?` (query):

| Tham số | Bắt buộc | Mặc định | Luật |
|---|---|---|---|
| `limit` | Không | `5` | Từ 1 đến 20, như E9 |

Ví dụ: `/api/songs/40/recommendations/artist?limit=5`

#### Thành công

Mã 200, trả về:

```json
[
  {
    "id": 40,
    "title": "Chiều Mưa",
    "audioUrl": "/uploads/songs/audio/7b1e4f2a-9c3d-4e5f-8a6b-1c2d3e4f5a6b.mp3",
    "coverUrl": "/uploads/songs/covers/a90f3c2d-1b4e-4f6a-9c8d-7e6f5a4b3c11.jpg",
    "canvasUrl": null,
    "durationSeconds": 214,
    "playCount": 1520,
    "releaseAt": "2026-12-24T20:00:00",
    "artistId": 3,
    "artistName": "Mây Chiều",
    "featuredArtists": [
      {
        "id": 9,
        "artistName": "Gió Sớm"
      }
    ],
    "genreId": 5,
    "genreName": "Ballad"
  }
]
```

Mảng bài hát (`SongResponse`), không có bài gốc.

#### Lỗi riêng

| Mã | `message` | Khi nào | Giao diện nên làm |
|---|---|---|---|
| 400 | `Song does not exist` | Không có bài với id đó, hoặc bài chưa / không còn phát hành: đang chờ duyệt, bị từ chối, bị ẩn, đã xóa, chưa tới giờ phát hành, hoặc nghệ sĩ bị khóa | Quay về danh sách, tải lại dữ liệu |
| 400 | `Invalid parameter: songId` | `{songId}` trên đường dẫn không phải số (ví dụ gõ nhầm `undefined`) |  |
| 400 | `Invalid parameter: limit` | `limit` không phải số |  |

Lỗi chung của mọi API (401, 429, 500): xem E0.5.

#### Server làm gì

1. Lấy các bài đang phát hành của nghệ sĩ bài gốc (hát chính hoặc góp giọng), bài cùng thể loại trước, nhiều lượt nghe trước.
2. Nghệ sĩ không còn bài nào khác: dự phòng bằng bài nhiều lượt nghe nhất cùng thể loại với bài gốc, của bất kỳ nghệ sĩ nào.

Dữ liệu thay đổi: không có.

#### Thử nhanh

Chạy trước 1 dòng `TOKEN=<token của bạn>`, rồi:

```bash
curl -X GET "http://157.66.100.87:8080/api/songs/40/recommendations/artist?limit=5" \
  -H "Authorization: Bearer $TOKEN"
```

#### Lưu ý cho frontend

- Rơi vào dự phòng thì kết quả là bài của nghệ sĩ khác: so `artistId` của kết quả với bài gốc để đổi tiêu đề mục, ví dụ từ "Thêm từ Mây Chiều" thành "Có thể bạn cũng thích".

---

### E11. Gợi ý theo thể loại yêu thích

`GET /api/recommendations/genres`

| Mục | Thông tin |
|---|---|
| Use case | Không có trong sơ đồ (thêm sau) |
| Ai gọi được | Mọi tài khoản đã đăng nhập (`USER`, `ARTIST`, `ADMIN`) |
| Token | Cần: header `Authorization: Bearer <token>` |
| Giới hạn | 100 request / 60 giây / tài khoản |
| Đọc thêm | Nghiệp vụ: mục 16.4, 16.5. Code: `RecommendationController.getGenreSongs` → `RecommendationService.getGenreSongs` → `RecommendClient` (C16, C17, C21) |

#### Gửi lên

Tham số sau dấu `?` (query):

| Tham số | Bắt buộc | Mặc định | Luật |
|---|---|---|---|
| `genreIds` | Có | (không có) | 1 đến 10 mã thể loại (E6). Lặp tên tham số `genreIds=5&genreIds=24`, hoặc `genreIds=5,24` |
| `limit` | Không | `10` | Từ 1 đến 20 |

Ví dụ: `/api/recommendations/genres?genreIds=5&genreIds=24&limit=10`

#### Thành công

Mã 200, trả về:

```json
[
  {
    "id": 40,
    "title": "Chiều Mưa",
    "audioUrl": "/uploads/songs/audio/7b1e4f2a-9c3d-4e5f-8a6b-1c2d3e4f5a6b.mp3",
    "coverUrl": "/uploads/songs/covers/a90f3c2d-1b4e-4f6a-9c8d-7e6f5a4b3c11.jpg",
    "canvasUrl": null,
    "durationSeconds": 214,
    "playCount": 1520,
    "releaseAt": "2026-12-24T20:00:00",
    "artistId": 3,
    "artistName": "Mây Chiều",
    "featuredArtists": [
      {
        "id": 9,
        "artistName": "Gió Sớm"
      }
    ],
    "genreId": 5,
    "genreName": "Ballad"
  }
]
```

Mảng bài hát (`SongResponse`). Thường đủ `limit` bài, trừ khi các thể loại đó có ít bài.

#### Lỗi riêng

| Mã | `message` | Khi nào | Giao diện nên làm |
|---|---|---|---|
| 400 | `Genre ids are required` | Không gửi `genreIds`, hoặc toàn ô trống | Bắt chọn thể loại trước khi gọi |
| 400 | `At most 10 genres are allowed` | Gửi quá 10 thể loại khác nhau | Không cho chọn quá 10 |
| 400 | `Invalid parameter: genreIds` | Có phần tử không phải số |  |
| 400 | `Invalid parameter: limit` | `limit` không phải số |  |

Lỗi chung của mọi API (401, 429, 500): xem E0.5.

#### Server làm gì

1. Bỏ ô trống, bỏ trùng trong `genreIds`, kiểm tra 1 đến 10 thể loại.
2. Hỏi service AI viết bằng Python (chạy riêng, cổng 8000), xin gấp đôi số bài cần. Chờ tối đa 3 giây.
3. Chỉ giữ bài đang phát hành, giữ thứ tự AI trả, cắt còn `limit` bài.
4. AI lỗi, quá 3 giây, hoặc không trả được bài nào: dự phòng bằng các bài nhiều lượt nghe nhất của các thể loại đó.

Dữ liệu thay đổi: không có.

#### Thử nhanh

Chạy trước 1 dòng `TOKEN=<token của bạn>`, rồi:

```bash
curl -X GET "http://157.66.100.87:8080/api/recommendations/genres?genreIds=5&genreIds=24&limit=10" \
  -H "Authorization: Bearer $TOKEN"
```

#### Lưu ý cho frontend

- Service AI lỗi không làm API này lỗi: người dùng vẫn luôn thấy gợi ý (lấy theo lượt nghe).
- Dùng cho mục "Dành cho bạn" ở trang chủ. Thể loại yêu thích do frontend tự cho người dùng chọn rồi tự lưu: backend không lưu sở thích.
- API có thể chậm hơn các API khác tới khoảng 3 giây (lúc service AI không trả lời): hiện khung chờ (skeleton) cho mục này.

---

### E12. Đăng bài hát mới

`POST /api/artist/songs`

| Mục | Thông tin |
|---|---|
| Use case | UC26 Tải lên bài hát, UC27 Đặt lịch phát hành |
| Ai gọi được | Chỉ tài khoản `ARTIST` |
| Token | Cần: header `Authorization: Bearer <token>` |
| Giới hạn | 100 request / 60 giây / tài khoản |
| Đọc thêm | Nghiệp vụ: mục 9.1, 13.3, 17. Code: `ArtistSongController.uploadSong` → `ArtistSongService.uploadSong` → `FileStorageService` (C10, C13.2, C19) |

#### Gửi lên

Body form-data (`multipart/form-data`), không phải JSON:

| Key | Loại | Bắt buộc | Luật |
|---|---|---|---|
| `title` | chữ | Có | 1–150 ký tự |
| `genreId` | chữ (số) | Có | Mã thể loại lấy từ E6 |
| `audio` | file | Có | Tên file phải có đuôi `.mp3` (tối đa 20MB) hoặc `.wav` (tối đa 100MB). Phải là file nhạc thật (server đọc thử độ dài) |
| `cover` | file | Không | Ảnh bìa JPG, PNG hoặc WEBP, tối đa 2MB. Loại file khai báo phải đúng `image/jpeg`, `image/png` hoặc `image/webp` |
| `featuredArtistIds` | chữ (số) | Không | Mã nghệ sĩ góp giọng (lấy từ E14). Nhiều người thì lặp lại key này, mỗi lần 1 id. Tối đa 5 người, không có chính mình |
| `releaseAt` | chữ | Không | Giờ phát hành, giờ Việt Nam, dạng `2026-12-24T20:00:00`. Phải ở tương lai. Không gửi = phát hành ngay khi được duyệt |

#### Thành công

Mã 200, trả về:

```json
{
  "id": 40,
  "title": "Chiều Mưa",
  "audioUrl": "/uploads/songs/audio/7b1e4f2a-9c3d-4e5f-8a6b-1c2d3e4f5a6b.mp3",
  "coverUrl": "/uploads/songs/covers/a90f3c2d-1b4e-4f6a-9c8d-7e6f5a4b3c11.jpg",
  "canvasUrl": null,
  "durationSeconds": 214,
  "playCount": 0,
  "status": "PENDING",
  "released": false,
  "releaseAt": "2026-12-24T20:00:00",
  "rejectReason": null,
  "artistId": 3,
  "artistName": "Mây Chiều",
  "featuredArtists": [
    {
      "id": 9,
      "artistName": "Gió Sớm"
    }
  ],
  "genreId": 5,
  "genreName": "Ballad",
  "createdAt": "2026-12-20T09:15:02.481375",
  "updatedAt": "2026-12-20T09:15:02.481375"
}
```

Bài vừa tạo (`SongManageResponse`): gồm mọi trường của `SongResponse` (E1) cộng thêm các trường dưới. Bài mới luôn ở `PENDING`, `released: false`, `playCount: 0`.

| Trường | Kiểu | Ý nghĩa |
|---|---|---|
| `status` | chuỗi | `PENDING` (chờ duyệt), `APPROVED` (đã duyệt), `REJECTED` (bị từ chối hoặc bị gỡ), `HIDDEN` (nghệ sĩ tự ẩn), `DELETED` (đã xóa, chỉ thấy ở trang Admin khi lọc `status=DELETED`) |
| `released` | true / false | `true` khi bài đang phát hành thật: `APPROVED` và đã tới giờ `releaseAt`. Không có trong database, mỗi lần trả về được tính lại |
| `releaseAt` | chuỗi hoặc `null` | `null` nghĩa là "phát hành ngay khi được duyệt" |
| `rejectReason` | chuỗi hoặc `null` | Lý do bị từ chối hoặc bị gỡ. Bị xóa khi bài được duyệt hoặc được gửi duyệt lại |
| `createdAt` | chuỗi | Lúc đăng bài. Có thể có phần lẻ giây |
| `updatedAt` | chuỗi | Lần sửa gần nhất |

#### Lỗi riêng

| Mã | `message` | Khi nào | Giao diện nên làm |
|---|---|---|---|
| 400 | `Title is required` | Thiếu `title` hoặc chỉ toàn dấu cách | Báo đỏ ô tên bài |
| 400 | `Title must not exceed 150 characters` | `title` dài hơn 150 ký tự | Báo đỏ ô tên bài |
| 400 | `Genre is required` | Thiếu `genreId` (hoặc gõ sai tên key, ví dụ `genre_id`) | Báo đỏ ô thể loại |
| 400 | `Audio file is required` | Thiếu key `audio`, hoặc file rỗng 0 byte | Báo đỏ ô chọn file nhạc |
| 400 | `Invalid value for <tên trường>` | Giá trị sai kiểu, ví dụ `Invalid value for genreId` (không phải số), `Invalid value for releaseAt` (sai dạng ngày giờ) | Lỗi code frontend: kiểm tra giá trị của trường đó (số, ngày giờ) |
| 400 | `Release time must be in the future` | `releaseAt` ở quá khứ hoặc đúng bây giờ | Báo đỏ ô chọn giờ phát hành |
| 400 | `Maximum 5 featured artists` | Gửi quá 5 nghệ sĩ góp giọng | Không cho chọn thêm khi đã đủ 5 |
| 400 | `You cannot feature yourself` | Danh sách có id của chính bạn | Bỏ chính mình khỏi danh sách chọn |
| 400 | `Featured artist is not available: <id>` | Người có id đó không phải nghệ sĩ, hoặc đang bị khóa / vô hiệu hóa / đã xóa | Bỏ nghệ sĩ có id đó khỏi danh sách, cho chọn lại |
| 400 | `Some featured artists do not exist` | Có id không thuộc tài khoản nào | Cho chọn lại danh sách nghệ sĩ góp giọng |
| 400 | `Genre does not exist` | `genreId` không có trong bảng thể loại | Tải lại danh sách thể loại |
| 400 | `Only MP3 or WAV files are allowed` | Tên file nhạc không có đuôi `.mp3` hoặc `.wav` (server xét đuôi tên file, không xét loại file khai báo) | Kiểm tra đuôi file trước khi gửi |
| 400 | `MP3 file must not exceed 20MB` | File `.mp3` lớn hơn 20MB | Kiểm tra dung lượng trước khi gửi |
| 400 | `WAV file must not exceed 100MB` | File `.wav` lớn hơn 100MB | Kiểm tra dung lượng trước khi gửi |
| 400 | `Invalid or corrupted audio file` | Đuôi đúng nhưng nội dung không phải nhạc thật, hoặc file hỏng (ví dụ đổi đuôi `.m4a` thành `.mp3`) | Báo chọn file khác |
| 400 | `Image must not exceed 2MB` | Ảnh lớn hơn 2MB | Kiểm tra dung lượng trước khi gửi |
| 400 | `Only JPG, PNG or WEBP images are allowed` | Loại file khai báo không phải `image/jpeg`, `image/png`, `image/webp` (ví dụ ảnh HEIC của iPhone, ảnh GIF) | Kiểm tra loại ảnh trước khi gửi |
| 400 | `Invalid or corrupted image file` | Khai là ảnh nhưng nội dung không phải ảnh thật (ví dụ đổi đuôi file) | Báo chọn ảnh khác |
| 400 | `Only active artists can manage songs` | Hiếm gặp: tài khoản vừa bị đổi role hoặc bị khóa đúng lúc gửi request | Gọi lại hồ sơ (role có thể vừa đổi), ẩn khu vực nghệ sĩ |
| 413 | `File is too large` | File lớn hơn 100MB, hoặc cả request lớn hơn 110MB (giới hạn chung của máy chủ) | Kiểm tra dung lượng trước khi gửi |
| 415 | `(message tiếng Anh do Spring tạo)` | Gửi JSON thay vì form-data | Lỗi code frontend: phải gửi `FormData` |
| 500 | `Internal server error` | Máy chủ không ghi được file xuống ổ đĩa (hiếm, ví dụ ổ đĩa đầy) | Báo backend kèm thời điểm và API bị lỗi |

Lỗi chung của mọi API (401, 403, 429, 500): xem E0.5.

#### Server làm gì

1. Kiểm tra mẫu từng ô (tên bài, có thể loại, có file nhạc, tối đa 5 người góp giọng).
2. Kiểm tra nghệ sĩ còn hoạt động, giờ phát hành ở tương lai, danh sách góp giọng hợp lệ, thể loại tồn tại. 4 bước này chỉ đọc database, chưa lưu file nào.
3. Kiểm tra đuôi và dung lượng file nhạc, rồi lưu file nhạc xuống ổ đĩa với tên ngẫu nhiên.
4. Đọc độ dài bài từ file nhạc (file giả hoặc hỏng thì báo lỗi ở đây).
5. Có ảnh bìa thì kiểm tra rồi lưu ảnh.
6. Tạo bài ở trạng thái `PENDING`, lưu vào MySQL.
7. Lỗi ở bước 4–6: xóa file nhạc và ảnh vừa lưu, rồi báo lỗi (không để lại file "mồ côi").

Dữ liệu thay đổi:

- Ổ đĩa: thêm 1 file nhạc (và 1 ảnh bìa nếu có).
- MySQL: thêm 1 dòng `songs`, thêm các dòng `song_featured_artists`.

#### Thử nhanh

Chạy trước 1 dòng `TOKEN=<token của bạn>`, rồi:

```bash
curl -X POST "http://157.66.100.87:8080/api/artist/songs" \
  -H "Authorization: Bearer $TOKEN" \
  -F "title=Chiều Mưa" \
  -F "genreId=5" \
  -F "audio=@chieu-mua.mp3" \
  -F "cover=@bia.jpg;type=image/jpeg" \
  -F "featuredArtistIds=9" \
  -F "releaseAt=2026-12-24T20:00:00"
```

#### Lưu ý cho frontend

- Gửi bằng `FormData`, không tự đặt header `Content-Type` (W6.8, M8).
- Không có ô canvas và lời bài hát trong form này: đăng xong mới thêm bằng E21, E24.
- Thể loại và file nhạc không đổi được sau khi đăng. Ghi chú rõ dưới 2 ô này.
- `releaseAt` lấy từ ô chọn ngày giờ của trình duyệt (`2026-12-24T20:00`) thì thêm `:00`. Không dùng `new Date().toISOString()`: hàm đó đổi sang giờ quốc tế (UTC) nên bị lệch 7 tiếng.
- File lớn tải lên lâu: hiện thanh tiến trình (W6.8, M8) và khóa nút gửi.
- Thành công thì bài nằm ở trạng thái "Chờ duyệt": người nghe chưa thấy cho tới khi Admin duyệt (E27).

---

### E13. Bài hát của tôi

`GET /api/artist/songs`

| Mục | Thông tin |
|---|---|
| Use case | UC28 Xem danh sách bài hát của tôi |
| Ai gọi được | Chỉ tài khoản `ARTIST` |
| Token | Cần: header `Authorization: Bearer <token>` |
| Giới hạn | 100 request / 60 giây / tài khoản |
| Đọc thêm | Nghiệp vụ: mục 9.2. Code: `ArtistSongController.getMySongs` → `ArtistSongService.getMySongs` (C13, C19) |

#### Gửi lên

Không gửi gì thêm, chỉ cần token.

#### Thành công

Mã 200, trả về:

```json
[
  {
    "id": 40,
    "title": "Chiều Mưa",
    "audioUrl": "/uploads/songs/audio/7b1e4f2a-9c3d-4e5f-8a6b-1c2d3e4f5a6b.mp3",
    "coverUrl": "/uploads/songs/covers/a90f3c2d-1b4e-4f6a-9c8d-7e6f5a4b3c11.jpg",
    "canvasUrl": null,
    "durationSeconds": 214,
    "playCount": 1520,
    "status": "APPROVED",
    "released": true,
    "releaseAt": "2026-12-24T20:00:00",
    "rejectReason": null,
    "artistId": 3,
    "artistName": "Mây Chiều",
    "featuredArtists": [
      {
        "id": 9,
        "artistName": "Gió Sớm"
      }
    ],
    "genreId": 5,
    "genreName": "Ballad",
    "createdAt": "2026-12-20T09:15:02.481375",
    "updatedAt": "2026-12-20T09:15:02.481375"
  }
]
```

Mảng mọi bài của nghệ sĩ (trừ bài đã xóa), bài đăng gần nhất đứng đầu. Mỗi phần tử là `SongManageResponse` (E12). Không phân trang.

#### Lỗi riêng

API này không có lỗi riêng.

Lỗi chung của mọi API (401, 403, 429, 500): xem E0.5.

#### Server làm gì

1. Lấy mọi bài mà người gọi là nghệ sĩ hát chính, trừ `DELETED`, sắp xếp theo lúc đăng giảm dần.

Dữ liệu thay đổi: không có.

#### Thử nhanh

Chạy trước 1 dòng `TOKEN=<token của bạn>`, rồi:

```bash
curl -X GET "http://157.66.100.87:8080/api/artist/songs" \
  -H "Authorization: Bearer $TOKEN"
```

#### Lưu ý cho frontend

- Chỉ có bài mình hát chính. Bài mình được góp giọng không nằm ở đây (xem ở trang nghệ sĩ E5).
- Nhãn trạng thái và nút được bấm cho từng bài: bảng ở W6.9.

---

### E14. Tìm nghệ sĩ để thêm góp giọng

`GET /api/artist/search-artists`

| Mục | Thông tin |
|---|---|
| Use case | UC37 (đặt thêm, không có trong sơ đồ) |
| Ai gọi được | Chỉ tài khoản `ARTIST` |
| Token | Cần: header `Authorization: Bearer <token>` |
| Giới hạn | 100 request / 60 giây / tài khoản |
| Đọc thêm | Nghiệp vụ: mục 9.3. Code: `ArtistSongController.searchArtists` → `ArtistSongService.searchArtists` (C13, C19) |

#### Gửi lên

Tham số sau dấu `?` (query):

| Tham số | Bắt buộc | Mặc định | Luật |
|---|---|---|---|
| `keyword` | Có | (không có) | Một phần nghệ danh, không phân biệt hoa thường |

Ví dụ: `/api/artist/search-artists?keyword=gio`

#### Thành công

Mã 200, trả về:

```json
[
  {
    "id": 9,
    "artistName": "Gió Sớm"
  },
  {
    "id": 14,
    "artistName": "Giọt Nắng"
  }
]
```

Mảng tối đa 10 nghệ sĩ `{ id, artistName }` đang hoạt động, có nghệ danh chứa từ khóa, không có chính mình. Từ khóa rỗng (`keyword=`) thì trả `[]`.

#### Lỗi riêng

| Mã | `message` | Khi nào | Giao diện nên làm |
|---|---|---|---|
| 400 | `Required parameter 'keyword' is not present.` | Không gửi tham số `keyword` (message này do Spring tạo, không cố định như các message khác) | Luôn gửi `keyword`, kể cả khi rỗng |

Lỗi chung của mọi API (401, 403, 429, 500): xem E0.5.

#### Server làm gì

1. Từ khóa rỗng: trả `[]` luôn.
2. Tìm tối đa 10 tài khoản nghệ sĩ đang hoạt động có nghệ danh chứa từ khóa, trừ chính người gọi.

Dữ liệu thay đổi: không có.

#### Thử nhanh

Chạy trước 1 dòng `TOKEN=<token của bạn>`, rồi:

```bash
curl -X GET "http://157.66.100.87:8080/api/artist/search-artists?keyword=gio" \
  -H "Authorization: Bearer $TOKEN"
```

#### Lưu ý cho frontend

- Dùng cho ô chọn người góp giọng khi đăng bài (E12) và sửa bài (E15): người dùng gõ, chờ khoảng 300ms rồi gọi, hiện danh sách `artistName`, chọn thì giữ lại `id`.

---

### E15. Sửa tên bài và người góp giọng

`PUT /api/artist/songs/{songId}`

| Mục | Thông tin |
|---|---|
| Use case | UC29 Cập nhật thông tin bài hát |
| Ai gọi được | Chỉ tài khoản `ARTIST` |
| Token | Cần: header `Authorization: Bearer <token>` |
| Giới hạn | 100 request / 60 giây / tài khoản |
| Đọc thêm | Nghiệp vụ: mục 9.4. Code: `ArtistSongController.updateSong` → `ArtistSongService.updateSong` (C13, C19) |

#### Gửi lên

Trên đường dẫn: `{songId}` là số (mã bài hoặc mã nghệ sĩ). Ví dụ `/api/artist/songs/40`.

Body JSON:

```json
{
  "title": "Chiều Mưa (Acoustic)",
  "featuredArtistIds": [
    9,
    14
  ]
}
```

| Trường | Bắt buộc | Luật | Báo lỗi khi sai |
|---|---|---|---|
| `title` | Có | 1–150 ký tự | `Title is required` · `Title must not exceed 150 characters` |
| `featuredArtistIds` | Không | Danh sách mới thay thế hoàn toàn danh sách cũ. Không gửi, gửi `null` hoặc `[]` đều nghĩa là bỏ hết người góp giọng. Tối đa 5, không có chính mình | `Maximum 5 featured artists` |

#### Thành công

Mã 200, trả về:

```json
{
  "id": 40,
  "title": "Chiều Mưa (Acoustic)",
  "audioUrl": "/uploads/songs/audio/7b1e4f2a-9c3d-4e5f-8a6b-1c2d3e4f5a6b.mp3",
  "coverUrl": "/uploads/songs/covers/a90f3c2d-1b4e-4f6a-9c8d-7e6f5a4b3c11.jpg",
  "canvasUrl": null,
  "durationSeconds": 214,
  "playCount": 0,
  "status": "PENDING",
  "released": false,
  "releaseAt": "2026-12-24T20:00:00",
  "rejectReason": null,
  "artistId": 3,
  "artistName": "Mây Chiều",
  "featuredArtists": [
    {
      "id": 9,
      "artistName": "Gió Sớm"
    },
    {
      "id": 14,
      "artistName": "Giọt Nắng"
    }
  ],
  "genreId": 5,
  "genreName": "Ballad",
  "createdAt": "2026-12-20T09:15:02.481375",
  "updatedAt": "2026-12-20T09:15:02.481375"
}
```

Bài sau khi sửa (`SongManageResponse`, E12).

#### Lỗi riêng

| Mã | `message` | Khi nào | Giao diện nên làm |
|---|---|---|---|
| 400 | `Song does not exist` | Không có bài với id đó, bài không phải của bạn, hoặc bài đã bị xóa | Quay về danh sách, tải lại dữ liệu |
| 400 | `Invalid parameter: songId` | `{songId}` trên đường dẫn không phải số (ví dụ gõ nhầm `undefined`) |  |
| 400 | `You cannot feature yourself` | Danh sách có id của chính bạn | Bỏ chính mình khỏi danh sách chọn |
| 400 | `Featured artist is not available: <id>` | Người có id đó không phải nghệ sĩ, hoặc đang bị khóa / vô hiệu hóa / đã xóa | Bỏ nghệ sĩ có id đó khỏi danh sách, cho chọn lại |
| 400 | `Some featured artists do not exist` | Có id không thuộc tài khoản nào | Cho chọn lại danh sách nghệ sĩ góp giọng |
| 400 | `Only active artists can manage songs` | Hiếm gặp: tài khoản vừa bị đổi role hoặc bị khóa đúng lúc gửi request | Gọi lại hồ sơ (role có thể vừa đổi), ẩn khu vực nghệ sĩ |
| 409 | `This data was changed by someone else, please reload and try again` | Có người khác (Admin, hoặc chính bạn ở tab / máy khác) sửa bài này cùng lúc | Tải lại bài hát rồi cho làm lại |

Nhập sai mẫu thì nhận mã 400 kèm message ở cột "Báo lỗi khi sai" của bảng Gửi lên.

Lỗi chung của mọi API (400 `Invalid request data`, 401, 403, 429, 500): xem E0.5.

#### Server làm gì

1. Kiểm tra nghệ sĩ còn hoạt động, tìm bài của chính mình.
2. Đặt tên mới (bỏ dấu cách 2 đầu) và danh sách góp giọng mới (cùng luật như lúc đăng).
3. Bài đang `REJECTED` (bị từ chối / bị gỡ) thì tự chuyển về `PENDING` và xóa lý do: coi như gửi duyệt lại.

Dữ liệu thay đổi:

- MySQL: `songs.title`, `song_featured_artists` đổi; có thể `status` → `PENDING`, `reject_reason` → `NULL`.

#### Thử nhanh

Chạy trước 1 dòng `TOKEN=<token của bạn>`, rồi:

```bash
curl -X PUT "http://157.66.100.87:8080/api/artist/songs/40" \
  -H "Authorization: Bearer $TOKEN" \
  -H "Content-Type: application/json" \
  -d '{"title": "Chiều Mưa (Acoustic)", "featuredArtistIds": [9, 14]}'
```

#### Lưu ý cho frontend

- Luôn gửi đủ danh sách góp giọng hiện tại, kể cả khi chỉ sửa tên. Quên gửi là mất hết người góp giọng.
- Bài đã duyệt (`APPROVED`) sửa xong vẫn phát hành bình thường, không phải duyệt lại. Chỉ bài bị từ chối mới được gửi duyệt lại.
- Bài `REJECTED` sửa xong: hiện "Bài đã được gửi duyệt lại".
- Không đổi được thể loại và file nhạc ở đây (không có API nào đổi được).

---

### E16. Đổi ảnh bìa

`PUT /api/artist/songs/{songId}/cover`

| Mục | Thông tin |
|---|---|
| Use case | UC30 Cập nhật ảnh bìa |
| Ai gọi được | Chỉ tài khoản `ARTIST` |
| Token | Cần: header `Authorization: Bearer <token>` |
| Giới hạn | 100 request / 60 giây / tài khoản |
| Đọc thêm | Nghiệp vụ: mục 9.5, 17.2. Code: `ArtistSongController.updateCover` → `ArtistSongService.updateCover` (C13, C19) |

#### Gửi lên

Trên đường dẫn: `{songId}` là số (mã bài hoặc mã nghệ sĩ). Ví dụ `/api/artist/songs/40/cover`.

Body form-data (`multipart/form-data`), không phải JSON:

| Key | Loại | Bắt buộc | Luật |
|---|---|---|---|
| `cover` | file | Có | Ảnh JPG, PNG hoặc WEBP, tối đa 2MB. Loại file khai báo phải đúng `image/jpeg`, `image/png` hoặc `image/webp` |

#### Thành công

Mã 200, trả về:

```json
{
  "id": 40,
  "title": "Chiều Mưa",
  "audioUrl": "/uploads/songs/audio/7b1e4f2a-9c3d-4e5f-8a6b-1c2d3e4f5a6b.mp3",
  "coverUrl": "/uploads/songs/covers/c4d5e6f7-8a9b-4c0d-9e1f-2a3b4c5d6e7f.png",
  "canvasUrl": null,
  "durationSeconds": 214,
  "playCount": 0,
  "status": "PENDING",
  "released": false,
  "releaseAt": "2026-12-24T20:00:00",
  "rejectReason": null,
  "artistId": 3,
  "artistName": "Mây Chiều",
  "featuredArtists": [
    {
      "id": 9,
      "artistName": "Gió Sớm"
    }
  ],
  "genreId": 5,
  "genreName": "Ballad",
  "createdAt": "2026-12-20T09:15:02.481375",
  "updatedAt": "2026-12-20T09:15:02.481375"
}
```

Bài sau khi đổi (`SongManageResponse`), `coverUrl` là ảnh mới.

#### Lỗi riêng

| Mã | `message` | Khi nào | Giao diện nên làm |
|---|---|---|---|
| 400 | `File is required` | Không có key nào tên đúng là `cover` trong form-data | Lỗi code frontend: kiểm tra tên key trong form-data |
| 400 | `Image file is required` | Có key `cover` nhưng file rỗng 0 byte | Báo chọn ảnh khác |
| 400 | `Image must not exceed 2MB` | Ảnh lớn hơn 2MB | Kiểm tra dung lượng trước khi gửi |
| 400 | `Only JPG, PNG or WEBP images are allowed` | Loại file khai báo không phải `image/jpeg`, `image/png`, `image/webp` (ví dụ ảnh HEIC của iPhone, ảnh GIF) | Kiểm tra loại ảnh trước khi gửi |
| 400 | `Invalid or corrupted image file` | Khai là ảnh nhưng nội dung không phải ảnh thật (ví dụ đổi đuôi file) | Báo chọn ảnh khác |
| 400 | `Song does not exist` | Không có bài với id đó, bài không phải của bạn, hoặc bài đã bị xóa | Quay về danh sách, tải lại dữ liệu |
| 400 | `Invalid parameter: songId` | `{songId}` trên đường dẫn không phải số (ví dụ gõ nhầm `undefined`) |  |
| 400 | `Only active artists can manage songs` | Hiếm gặp: tài khoản vừa bị đổi role hoặc bị khóa đúng lúc gửi request | Gọi lại hồ sơ (role có thể vừa đổi), ẩn khu vực nghệ sĩ |
| 409 | `This data was changed by someone else, please reload and try again` | Có người khác (Admin, hoặc chính bạn ở tab / máy khác) sửa bài này cùng lúc | Tải lại bài hát rồi cho làm lại |
| 413 | `File is too large` | File lớn hơn 100MB, hoặc cả request lớn hơn 110MB (giới hạn chung của máy chủ) | Kiểm tra dung lượng trước khi gửi |
| 415 | `(message tiếng Anh do Spring tạo)` | Gửi JSON thay vì form-data | Lỗi code frontend: phải gửi `FormData` |
| 500 | `Internal server error` | Máy chủ không ghi được file xuống ổ đĩa (hiếm, ví dụ ổ đĩa đầy) | Báo backend kèm thời điểm và API bị lỗi |

Lỗi chung của mọi API (401, 403, 429, 500): xem E0.5.

#### Server làm gì

1. Kiểm tra nghệ sĩ, tìm bài của mình, ghi nhớ đường dẫn ảnh cũ.
2. Kiểm tra rồi lưu ảnh mới xuống ổ đĩa.
3. Đặt ảnh mới cho bài. Bài đang `REJECTED` thì chuyển về `PENDING` (gửi duyệt lại).
4. Lưu database xong mới xóa file ảnh cũ. Lưu lỗi thì xóa ảnh mới, giữ ảnh cũ.

Dữ liệu thay đổi:

- Ổ đĩa: thêm ảnh mới, xóa ảnh cũ.
- MySQL: `songs.cover_url` đổi; có thể `status` → `PENDING`.

#### Thử nhanh

Chạy trước 1 dòng `TOKEN=<token của bạn>`, rồi:

```bash
curl -X PUT "http://157.66.100.87:8080/api/artist/songs/40/cover" \
  -H "Authorization: Bearer $TOKEN" \
  -F "cover=@bia.jpg;type=image/jpeg"
```

#### Lưu ý cho frontend

- Key của form-data là `cover` (không phải `file` như ảnh đại diện ở module User).
- Không có API gỡ ảnh bìa, chỉ đổi được ảnh khác.

---

### E17. Đổi lịch phát hành

`PUT /api/artist/songs/{songId}/release`

| Mục | Thông tin |
|---|---|
| Use case | UC31 Đổi lịch phát hành |
| Ai gọi được | Chỉ tài khoản `ARTIST` |
| Token | Cần: header `Authorization: Bearer <token>` |
| Giới hạn | 100 request / 60 giây / tài khoản |
| Đọc thêm | Nghiệp vụ: mục 9.6, 20. Code: `ArtistSongController.updateRelease` → `ArtistSongService.updateReleaseSchedule` (C13, C19) |

#### Gửi lên

Trên đường dẫn: `{songId}` là số (mã bài hoặc mã nghệ sĩ). Ví dụ `/api/artist/songs/40/release`.

Body JSON:

```json
{
  "releaseAt": "2026-12-31T21:00:00"
}
```

| Trường | Bắt buộc | Luật | Báo lỗi khi sai |
|---|---|---|---|
| `releaseAt` | Không | Giờ Việt Nam, dạng `2026-12-31T21:00:00`, ở tương lai. Gửi `null` (hoặc không gửi trường này) = bỏ lịch, xem bảng dưới | `Invalid request data` (sai dạng ngày giờ) |

#### Thành công

Mã 200, trả về:

```json
{
  "id": 40,
  "title": "Chiều Mưa",
  "audioUrl": "/uploads/songs/audio/7b1e4f2a-9c3d-4e5f-8a6b-1c2d3e4f5a6b.mp3",
  "coverUrl": "/uploads/songs/covers/a90f3c2d-1b4e-4f6a-9c8d-7e6f5a4b3c11.jpg",
  "canvasUrl": null,
  "durationSeconds": 214,
  "playCount": 0,
  "status": "PENDING",
  "released": false,
  "releaseAt": "2026-12-31T21:00:00",
  "rejectReason": null,
  "artistId": 3,
  "artistName": "Mây Chiều",
  "featuredArtists": [
    {
      "id": 9,
      "artistName": "Gió Sớm"
    }
  ],
  "genreId": 5,
  "genreName": "Ballad",
  "createdAt": "2026-12-20T09:15:02.481375",
  "updatedAt": "2026-12-20T09:15:02.481375"
}
```

Bài sau khi đổi (`SongManageResponse`).

Kết quả theo từng trường hợp:

| Bài đang | Gửi giờ ở tương lai | Gửi `null` |
|---|---|---|
| `PENDING`, `REJECTED` | Lưu giờ đó, phát hành đúng giờ nếu được duyệt trước giờ đó | Bỏ lịch: phát hành ngay khi được duyệt |
| `APPROVED` hoặc `HIDDEN`, chưa tới giờ | Dời sang giờ mới | Phát hành ngay bây giờ |
| `APPROVED` hoặc `HIDDEN`, đã tới giờ (đã phát hành) | Báo lỗi | Báo lỗi |

#### Lỗi riêng

| Mã | `message` | Khi nào | Giao diện nên làm |
|---|---|---|---|
| 400 | `Cannot change the schedule of a released song` | Bài đã được duyệt và đã tới giờ phát hành | Ẩn nút đổi lịch với bài đã phát hành |
| 400 | `Release time must be in the future` | Giờ gửi lên ở quá khứ hoặc đúng bây giờ | Báo đỏ ô chọn giờ phát hành |
| 400 | `Song does not exist` | Không có bài với id đó, bài không phải của bạn, hoặc bài đã bị xóa | Quay về danh sách, tải lại dữ liệu |
| 400 | `Invalid parameter: songId` | `{songId}` trên đường dẫn không phải số (ví dụ gõ nhầm `undefined`) |  |
| 400 | `Only active artists can manage songs` | Hiếm gặp: tài khoản vừa bị đổi role hoặc bị khóa đúng lúc gửi request | Gọi lại hồ sơ (role có thể vừa đổi), ẩn khu vực nghệ sĩ |
| 409 | `This data was changed by someone else, please reload and try again` | Có người khác (Admin, hoặc chính bạn ở tab / máy khác) sửa bài này cùng lúc | Tải lại bài hát rồi cho làm lại |

Nhập sai mẫu thì nhận mã 400 kèm message ở cột "Báo lỗi khi sai" của bảng Gửi lên.

Lỗi chung của mọi API (400 `Invalid request data`, 401, 403, 429, 500): xem E0.5.

#### Server làm gì

1. Kiểm tra nghệ sĩ, tìm bài của mình.
2. Bài đã phát hành thì báo lỗi.
3. Giờ mới (nếu có) phải ở tương lai.
4. Lưu giờ mới theo bảng trên. Không làm bài phải duyệt lại.

Dữ liệu thay đổi:

- MySQL: `songs.release_at` đổi.

#### Thử nhanh

Chạy trước 1 dòng `TOKEN=<token của bạn>`, rồi:

```bash
curl -X PUT "http://157.66.100.87:8080/api/artist/songs/40/release" \
  -H "Authorization: Bearer $TOKEN" \
  -H "Content-Type: application/json" \
  -d '{"releaseAt": "2026-12-31T21:00:00"}'
```

#### Lưu ý cho frontend

- Body luôn là JSON có trường `releaseAt`. Muốn bỏ lịch thì gửi `{ "releaseAt": null }`.
- Ẩn nút "Đổi lịch" khi `released: true` (bảng nút ở W6.9).
- Cách tạo chuỗi giờ đúng: W6.8.

---

### E18. Ẩn bài

`PUT /api/artist/songs/{songId}/hide`

| Mục | Thông tin |
|---|---|
| Use case | UC32 Ẩn / Hiện bài hát |
| Ai gọi được | Chỉ tài khoản `ARTIST` |
| Token | Cần: header `Authorization: Bearer <token>` |
| Giới hạn | 100 request / 60 giây / tài khoản |
| Đọc thêm | Nghiệp vụ: mục 9.7. Code: `ArtistSongController.hideSong` → `ArtistSongService.hideSong` (C13, C19) |

#### Gửi lên

Trên đường dẫn: `{songId}` là số (mã bài hoặc mã nghệ sĩ). Ví dụ `/api/artist/songs/40/hide`.

Không có body.

#### Thành công

Mã 200, trả về:

```json
{
  "id": 40,
  "title": "Chiều Mưa",
  "audioUrl": "/uploads/songs/audio/7b1e4f2a-9c3d-4e5f-8a6b-1c2d3e4f5a6b.mp3",
  "coverUrl": "/uploads/songs/covers/a90f3c2d-1b4e-4f6a-9c8d-7e6f5a4b3c11.jpg",
  "canvasUrl": null,
  "durationSeconds": 214,
  "playCount": 1520,
  "status": "HIDDEN",
  "released": false,
  "releaseAt": "2026-12-24T20:00:00",
  "rejectReason": null,
  "artistId": 3,
  "artistName": "Mây Chiều",
  "featuredArtists": [
    {
      "id": 9,
      "artistName": "Gió Sớm"
    }
  ],
  "genreId": 5,
  "genreName": "Ballad",
  "createdAt": "2026-12-20T09:15:02.481375",
  "updatedAt": "2026-12-20T09:15:02.481375"
}
```

Bài sau khi ẩn (`SongManageResponse`), `status: "HIDDEN"`.

#### Lỗi riêng

| Mã | `message` | Khi nào | Giao diện nên làm |
|---|---|---|---|
| 400 | `Only approved songs can be hidden` | Bài không ở `APPROVED` (đang chờ duyệt, bị từ chối, hoặc đã ẩn rồi) | Tải lại bài, ẩn nút Ẩn |
| 400 | `Song does not exist` | Không có bài với id đó, bài không phải của bạn, hoặc bài đã bị xóa | Quay về danh sách, tải lại dữ liệu |
| 400 | `Invalid parameter: songId` | `{songId}` trên đường dẫn không phải số (ví dụ gõ nhầm `undefined`) |  |
| 400 | `Only active artists can manage songs` | Hiếm gặp: tài khoản vừa bị đổi role hoặc bị khóa đúng lúc gửi request | Gọi lại hồ sơ (role có thể vừa đổi), ẩn khu vực nghệ sĩ |
| 409 | `This data was changed by someone else, please reload and try again` | Có người khác (Admin, hoặc chính bạn ở tab / máy khác) sửa bài này cùng lúc | Tải lại bài hát rồi cho làm lại |

Lỗi chung của mọi API (401, 403, 429, 500): xem E0.5.

#### Server làm gì

1. Kiểm tra nghệ sĩ, tìm bài của mình.
2. Bài phải đang `APPROVED`, đổi sang `HIDDEN`.

Dữ liệu thay đổi:

- MySQL: `songs.status` → `HIDDEN`.

#### Thử nhanh

Chạy trước 1 dòng `TOKEN=<token của bạn>`, rồi:

```bash
curl -X PUT "http://157.66.100.87:8080/api/artist/songs/40/hide" \
  -H "Authorization: Bearer $TOKEN"
```

#### Lưu ý cho frontend

- Bài ẩn biến mất ngay với người nghe: danh sách, tìm kiếm, gợi ý, lịch sử, playlist của người khác. Lượt nghe giữ nguyên.
- Không cần Admin duyệt khi ẩn hay hiện lại.

---

### E19. Hiện lại bài

`PUT /api/artist/songs/{songId}/show`

| Mục | Thông tin |
|---|---|
| Use case | UC32 Ẩn / Hiện bài hát |
| Ai gọi được | Chỉ tài khoản `ARTIST` |
| Token | Cần: header `Authorization: Bearer <token>` |
| Giới hạn | 100 request / 60 giây / tài khoản |
| Đọc thêm | Nghiệp vụ: mục 9.7. Code: `ArtistSongController.showSong` → `ArtistSongService.showSong` (C13, C19) |

#### Gửi lên

Trên đường dẫn: `{songId}` là số (mã bài hoặc mã nghệ sĩ). Ví dụ `/api/artist/songs/40/show`.

Không có body.

#### Thành công

Mã 200, trả về:

```json
{
  "id": 40,
  "title": "Chiều Mưa",
  "audioUrl": "/uploads/songs/audio/7b1e4f2a-9c3d-4e5f-8a6b-1c2d3e4f5a6b.mp3",
  "coverUrl": "/uploads/songs/covers/a90f3c2d-1b4e-4f6a-9c8d-7e6f5a4b3c11.jpg",
  "canvasUrl": null,
  "durationSeconds": 214,
  "playCount": 1520,
  "status": "APPROVED",
  "released": true,
  "releaseAt": "2026-12-24T20:00:00",
  "rejectReason": null,
  "artistId": 3,
  "artistName": "Mây Chiều",
  "featuredArtists": [
    {
      "id": 9,
      "artistName": "Gió Sớm"
    }
  ],
  "genreId": 5,
  "genreName": "Ballad",
  "createdAt": "2026-12-20T09:15:02.481375",
  "updatedAt": "2026-12-20T09:15:02.481375"
}
```

Bài sau khi hiện lại (`SongManageResponse`), `status: "APPROVED"`.

#### Lỗi riêng

| Mã | `message` | Khi nào | Giao diện nên làm |
|---|---|---|---|
| 400 | `Only hidden songs can be shown again` | Bài không ở `HIDDEN` | Tải lại bài, ẩn nút Hiện |
| 400 | `Song does not exist` | Không có bài với id đó, bài không phải của bạn, hoặc bài đã bị xóa | Quay về danh sách, tải lại dữ liệu |
| 400 | `Invalid parameter: songId` | `{songId}` trên đường dẫn không phải số (ví dụ gõ nhầm `undefined`) |  |
| 400 | `Only active artists can manage songs` | Hiếm gặp: tài khoản vừa bị đổi role hoặc bị khóa đúng lúc gửi request | Gọi lại hồ sơ (role có thể vừa đổi), ẩn khu vực nghệ sĩ |
| 409 | `This data was changed by someone else, please reload and try again` | Có người khác (Admin, hoặc chính bạn ở tab / máy khác) sửa bài này cùng lúc | Tải lại bài hát rồi cho làm lại |

Lỗi chung của mọi API (401, 403, 429, 500): xem E0.5.

#### Server làm gì

1. Kiểm tra nghệ sĩ, tìm bài của mình.
2. Bài phải đang `HIDDEN`, đổi về `APPROVED`.

Dữ liệu thay đổi:

- MySQL: `songs.status` → `APPROVED`.

#### Thử nhanh

Chạy trước 1 dòng `TOKEN=<token của bạn>`, rồi:

```bash
curl -X PUT "http://157.66.100.87:8080/api/artist/songs/40/show" \
  -H "Authorization: Bearer $TOKEN"
```

#### Lưu ý cho frontend

- Bài hiện lại ở mọi nơi như cũ, kể cả trong lịch sử nghe và playlist của người khác.

---

### E20. Xóa bài

`DELETE /api/artist/songs/{songId}`

| Mục | Thông tin |
|---|---|
| Use case | UC33 Xóa bài hát |
| Ai gọi được | Chỉ tài khoản `ARTIST` |
| Token | Cần: header `Authorization: Bearer <token>` |
| Giới hạn | 100 request / 60 giây / tài khoản |
| Đọc thêm | Nghiệp vụ: mục 9.8, 8.7. Code: `ArtistSongController.deleteSong` → `ArtistSongService.deleteSong` (C13, C19) |

#### Gửi lên

Trên đường dẫn: `{songId}` là số (mã bài hoặc mã nghệ sĩ). Ví dụ `/api/artist/songs/40`.

Không có body.

#### Thành công

Mã 200, trả về:

```json
{
  "message": "Song has been deleted"
}
```

#### Lỗi riêng

| Mã | `message` | Khi nào | Giao diện nên làm |
|---|---|---|---|
| 400 | `Song does not exist` | Không có bài với id đó, bài không phải của bạn, hoặc bài đã bị xóa | Quay về danh sách, tải lại dữ liệu |
| 400 | `Invalid parameter: songId` | `{songId}` trên đường dẫn không phải số (ví dụ gõ nhầm `undefined`) |  |
| 400 | `Only active artists can manage songs` | Hiếm gặp: tài khoản vừa bị đổi role hoặc bị khóa đúng lúc gửi request | Gọi lại hồ sơ (role có thể vừa đổi), ẩn khu vực nghệ sĩ |
| 409 | `This data was changed by someone else, please reload and try again` | Có người khác (Admin, hoặc chính bạn ở tab / máy khác) sửa bài này cùng lúc | Tải lại bài hát rồi cho làm lại |

Lỗi chung của mọi API (401, 403, 429, 500): xem E0.5.

#### Server làm gì

1. Kiểm tra nghệ sĩ, tìm bài của mình (xóa được ở mọi trạng thái, trừ bài đã xóa).
2. Đổi trạng thái thành `DELETED` (xóa mềm: dòng dữ liệu vẫn còn trong database).
3. Xóa file nhạc, ảnh bìa, video canvas khỏi ổ đĩa.

Dữ liệu thay đổi:

- MySQL: `songs.status` → `DELETED`.
- Ổ đĩa: xóa 1 đến 3 file của bài.

#### Thử nhanh

Chạy trước 1 dòng `TOKEN=<token của bạn>`, rồi:

```bash
curl -X DELETE "http://157.66.100.87:8080/api/artist/songs/40" \
  -H "Authorization: Bearer $TOKEN"
```

#### Lưu ý cho frontend

- **Không khôi phục được** (file đã bị xóa). Bắt người dùng xác nhận trước khi gọi.
- Bài biến mất khỏi mọi nơi, kể cả playlist của người khác.

---

### E21. Đổi video canvas

`PUT /api/artist/songs/{songId}/canvas`

| Mục | Thông tin |
|---|---|
| Use case | Không có trong sơ đồ (thêm sau) |
| Ai gọi được | Chỉ tài khoản `ARTIST` |
| Token | Cần: header `Authorization: Bearer <token>` |
| Giới hạn | 100 request / 60 giây / tài khoản |
| Đọc thêm | Nghiệp vụ: mục 14, 17.2a. Code: `ArtistSongController.updateCanvas` → `ArtistSongService.updateCanvas` (C10, C13, C19) |

#### Gửi lên

Trên đường dẫn: `{songId}` là số (mã bài hoặc mã nghệ sĩ). Ví dụ `/api/artist/songs/40/canvas`.

Body form-data (`multipart/form-data`), không phải JSON:

| Key | Loại | Bắt buộc | Luật |
|---|---|---|---|
| `canvas` | file | Có | Video MP4 (loại file khai báo đúng `video/mp4`), tối đa 50MB, dài 7 đến 10 giây |

#### Thành công

Mã 200, trả về:

```json
{
  "id": 40,
  "title": "Chiều Mưa",
  "audioUrl": "/uploads/songs/audio/7b1e4f2a-9c3d-4e5f-8a6b-1c2d3e4f5a6b.mp3",
  "coverUrl": "/uploads/songs/covers/a90f3c2d-1b4e-4f6a-9c8d-7e6f5a4b3c11.jpg",
  "canvasUrl": "/uploads/songs/canvas/5d1e7a2b-3c4d-4e5f-8a9b-0c1d2e3f4a5b.mp4",
  "durationSeconds": 214,
  "playCount": 0,
  "status": "PENDING",
  "released": false,
  "releaseAt": "2026-12-24T20:00:00",
  "rejectReason": null,
  "artistId": 3,
  "artistName": "Mây Chiều",
  "featuredArtists": [
    {
      "id": 9,
      "artistName": "Gió Sớm"
    }
  ],
  "genreId": 5,
  "genreName": "Ballad",
  "createdAt": "2026-12-20T09:15:02.481375",
  "updatedAt": "2026-12-20T09:15:02.481375"
}
```

Bài sau khi đổi (`SongManageResponse`), `canvasUrl` là video mới.

#### Lỗi riêng

| Mã | `message` | Khi nào | Giao diện nên làm |
|---|---|---|---|
| 400 | `File is required` | Không có key nào tên đúng là `canvas` trong form-data | Lỗi code frontend: kiểm tra tên key trong form-data |
| 400 | `Video file is required` | Có key `canvas` nhưng file rỗng 0 byte | Báo chọn video khác |
| 400 | `Video must not exceed 50MB` | Video lớn hơn 50MB | Kiểm tra dung lượng trước khi gửi |
| 400 | `Only MP4 videos are allowed` | Loại file khai báo không phải `video/mp4` (ví dụ video `.mov` của iPhone) | Kiểm tra loại video trước khi gửi |
| 400 | `Invalid or corrupted video file` | Khai là MP4 nhưng nội dung không phải MP4 thật, hoặc file hỏng | Báo chọn video khác |
| 400 | `Canvas video must be between 7 and 10 seconds (current: Xs)` | Video ngắn hơn 7 giây hoặc dài hơn 10 giây. `X` là độ dài thật, ví dụ `current: 12.3s` | Kiểm tra độ dài video trước khi gửi |
| 400 | `Song does not exist` | Không có bài với id đó, bài không phải của bạn, hoặc bài đã bị xóa | Quay về danh sách, tải lại dữ liệu |
| 400 | `Invalid parameter: songId` | `{songId}` trên đường dẫn không phải số (ví dụ gõ nhầm `undefined`) |  |
| 400 | `Only active artists can manage songs` | Hiếm gặp: tài khoản vừa bị đổi role hoặc bị khóa đúng lúc gửi request | Gọi lại hồ sơ (role có thể vừa đổi), ẩn khu vực nghệ sĩ |
| 409 | `This data was changed by someone else, please reload and try again` | Có người khác (Admin, hoặc chính bạn ở tab / máy khác) sửa bài này cùng lúc | Tải lại bài hát rồi cho làm lại |
| 413 | `File is too large` | File lớn hơn 100MB, hoặc cả request lớn hơn 110MB (giới hạn chung của máy chủ) | Kiểm tra dung lượng trước khi gửi |
| 415 | `(message tiếng Anh do Spring tạo)` | Gửi JSON thay vì form-data | Lỗi code frontend: phải gửi `FormData` |
| 500 | `Internal server error` | Máy chủ không ghi được file xuống ổ đĩa (hiếm, ví dụ ổ đĩa đầy) | Báo backend kèm thời điểm và API bị lỗi |

Lỗi chung của mọi API (401, 403, 429, 500): xem E0.5.

#### Server làm gì

1. Kiểm tra nghệ sĩ, tìm bài của mình, ghi nhớ canvas cũ.
2. Kiểm tra dung lượng, loại file, chữ ký MP4, rồi lưu video mới xuống ổ đĩa.
3. Đọc độ dài video: phải từ 7 đến 10 giây.
4. Đặt canvas mới cho bài. Bài đang `REJECTED` thì chuyển về `PENDING` (gửi duyệt lại).
5. Lưu database xong mới xóa video cũ. Lỗi ở bước 3–5 thì xóa video mới, giữ video cũ.

Dữ liệu thay đổi:

- Ổ đĩa: thêm video mới, xóa video cũ.
- MySQL: `songs.canvas_url` đổi; có thể `status` → `PENDING`.

#### Thử nhanh

Chạy trước 1 dòng `TOKEN=<token của bạn>`, rồi:

```bash
curl -X PUT "http://157.66.100.87:8080/api/artist/songs/40/canvas" \
  -H "Authorization: Bearer $TOKEN" \
  -F "canvas=@canvas.mp4;type=video/mp4"
```

#### Lưu ý cho frontend

- Key của form-data là `canvas`.
- Kiểm tra độ dài trước khi gửi để đỡ phải tải 50MB lên rồi mới biết sai: web W6.6, mobile M5.

---

### E22. Gỡ video canvas

`DELETE /api/artist/songs/{songId}/canvas`

| Mục | Thông tin |
|---|---|
| Use case | Không có trong sơ đồ (thêm sau) |
| Ai gọi được | Chỉ tài khoản `ARTIST` |
| Token | Cần: header `Authorization: Bearer <token>` |
| Giới hạn | 100 request / 60 giây / tài khoản |
| Đọc thêm | Nghiệp vụ: mục 14.3. Code: `ArtistSongController.removeCanvas` → `ArtistSongService.removeCanvas` (C13, C19) |

#### Gửi lên

Trên đường dẫn: `{songId}` là số (mã bài hoặc mã nghệ sĩ). Ví dụ `/api/artist/songs/40/canvas`.

Không có body.

#### Thành công

Mã 200, trả về:

```json
{
  "id": 40,
  "title": "Chiều Mưa",
  "audioUrl": "/uploads/songs/audio/7b1e4f2a-9c3d-4e5f-8a6b-1c2d3e4f5a6b.mp3",
  "coverUrl": "/uploads/songs/covers/a90f3c2d-1b4e-4f6a-9c8d-7e6f5a4b3c11.jpg",
  "canvasUrl": null,
  "durationSeconds": 214,
  "playCount": 0,
  "status": "PENDING",
  "released": false,
  "releaseAt": "2026-12-24T20:00:00",
  "rejectReason": null,
  "artistId": 3,
  "artistName": "Mây Chiều",
  "featuredArtists": [
    {
      "id": 9,
      "artistName": "Gió Sớm"
    }
  ],
  "genreId": 5,
  "genreName": "Ballad",
  "createdAt": "2026-12-20T09:15:02.481375",
  "updatedAt": "2026-12-20T09:15:02.481375"
}
```

Bài sau khi gỡ (`SongManageResponse`), `canvasUrl: null`.

#### Lỗi riêng

| Mã | `message` | Khi nào | Giao diện nên làm |
|---|---|---|---|
| 400 | `Song has no canvas video` | Bài chưa có canvas | Ẩn nút gỡ canvas |
| 400 | `Song does not exist` | Không có bài với id đó, bài không phải của bạn, hoặc bài đã bị xóa | Quay về danh sách, tải lại dữ liệu |
| 400 | `Invalid parameter: songId` | `{songId}` trên đường dẫn không phải số (ví dụ gõ nhầm `undefined`) |  |
| 400 | `Only active artists can manage songs` | Hiếm gặp: tài khoản vừa bị đổi role hoặc bị khóa đúng lúc gửi request | Gọi lại hồ sơ (role có thể vừa đổi), ẩn khu vực nghệ sĩ |
| 409 | `This data was changed by someone else, please reload and try again` | Có người khác (Admin, hoặc chính bạn ở tab / máy khác) sửa bài này cùng lúc | Tải lại bài hát rồi cho làm lại |

Lỗi chung của mọi API (401, 403, 429, 500): xem E0.5.

#### Server làm gì

1. Kiểm tra nghệ sĩ, tìm bài của mình.
2. Bài phải đang có canvas. Đặt canvas = `null`, lưu, rồi xóa file video.

Dữ liệu thay đổi:

- MySQL: `songs.canvas_url` → `NULL`.
- Ổ đĩa: xóa file video.

#### Thử nhanh

Chạy trước 1 dòng `TOKEN=<token của bạn>`, rồi:

```bash
curl -X DELETE "http://157.66.100.87:8080/api/artist/songs/40/canvas" \
  -H "Authorization: Bearer $TOKEN"
```

#### Lưu ý cho frontend

- Chỉ hiện nút "Gỡ canvas" khi `canvasUrl` khác `null`.
- Gỡ canvas không làm bài phải duyệt lại.

---

### E23. Lời bài hát của tôi (để sửa)

`GET /api/artist/songs/{songId}/lyrics`

| Mục | Thông tin |
|---|---|
| Use case | Không có trong sơ đồ (thêm sau) |
| Ai gọi được | Chỉ tài khoản `ARTIST` |
| Token | Cần: header `Authorization: Bearer <token>` |
| Giới hạn | 100 request / 60 giây / tài khoản |
| Đọc thêm | Nghiệp vụ: mục 15. Code: `LyricsController.getMyLyrics` → `LyricsService.getMyLyrics` (C15, C21) |

#### Gửi lên

Trên đường dẫn: `{songId}` là số (mã bài hoặc mã nghệ sĩ). Ví dụ `/api/artist/songs/40/lyrics`.

#### Thành công

Mã 200, trả về:

```json
{
  "songId": 40,
  "synced": true,
  "content": "[00:12.50] Chiều nay mưa rơi bên hiên\n[00:17.20] Nhớ em như nhớ một miền\n[00:22.00]",
  "lines": [
    {
      "timeMs": 12500,
      "text": "Chiều nay mưa rơi bên hiên"
    },
    {
      "timeMs": 17200,
      "text": "Nhớ em như nhớ một miền"
    },
    {
      "timeMs": 22000,
      "text": ""
    }
  ],
  "updatedAt": "2026-12-20T10:02:41.117204"
}
```

Giống E8 (`LyricsResponse`), nhưng xem được ở mọi trạng thái của bài (kể cả đang chờ duyệt, đang ẩn).

#### Lỗi riêng

| Mã | `message` | Khi nào | Giao diện nên làm |
|---|---|---|---|
| 400 | `Song does not exist` | Không có bài với id đó, bài không phải của bạn, hoặc bài đã bị xóa | Quay về danh sách, tải lại dữ liệu |
| 400 | `Invalid parameter: songId` | `{songId}` trên đường dẫn không phải số (ví dụ gõ nhầm `undefined`) |  |

Lỗi chung của mọi API (401, 403, 429, 500): xem E0.5.

#### Server làm gì

1. Tìm bài của mình (trừ bài đã xóa).
2. Đọc bản lời, tách thành từng dòng.

Dữ liệu thay đổi: không có.

#### Thử nhanh

Chạy trước 1 dòng `TOKEN=<token của bạn>`, rồi:

```bash
curl -X GET "http://157.66.100.87:8080/api/artist/songs/40/lyrics" \
  -H "Authorization: Bearer $TOKEN"
```

#### Lưu ý cho frontend

- Mở trang sửa lời: điền sẵn `content` vào ô soạn. Chưa có lời thì `content` là `""`.

---

### E24. Thêm hoặc sửa lời bài hát

`PUT /api/artist/songs/{songId}/lyrics`

| Mục | Thông tin |
|---|---|
| Use case | Không có trong sơ đồ (thêm sau) |
| Ai gọi được | Chỉ tài khoản `ARTIST` |
| Token | Cần: header `Authorization: Bearer <token>` |
| Giới hạn | 100 request / 60 giây / tài khoản |
| Đọc thêm | Nghiệp vụ: mục 15.4 → 15.6. Code: `LyricsController.saveLyrics` → `LyricsService.saveLyrics` (C15, C21) |

#### Gửi lên

Trên đường dẫn: `{songId}` là số (mã bài hoặc mã nghệ sĩ). Ví dụ `/api/artist/songs/40/lyrics`.

Body JSON:

```json
{
  "content": "[ti:Chiều Mưa]\n[00:12.50] Chiều nay mưa rơi bên hiên\n[00:17.20] Nhớ em như nhớ một miền\n[00:22.00]"
}
```

| Trường | Bắt buộc | Luật | Báo lỗi khi sai |
|---|---|---|---|
| `content` | Có | Toàn bộ lời, các dòng cách nhau bằng xuống dòng `\n`. Tối đa 10.000 ký tự, 300 dòng, mỗi dòng 200 ký tự. Hoặc mọi dòng có mốc `[mm:ss.xx]`, hoặc không dòng nào có | `Lyrics must not be empty` · `Lyrics must not exceed 10000 characters` |

#### Thành công

Mã 200, trả về:

```json
{
  "songId": 40,
  "synced": true,
  "content": "[00:12.50] Chiều nay mưa rơi bên hiên\n[00:17.20] Nhớ em như nhớ một miền\n[00:22.00]",
  "lines": [
    {
      "timeMs": 12500,
      "text": "Chiều nay mưa rơi bên hiên"
    },
    {
      "timeMs": 17200,
      "text": "Nhớ em như nhớ một miền"
    },
    {
      "timeMs": 22000,
      "text": ""
    }
  ],
  "updatedAt": "2026-12-20T10:02:41.117204"
}
```

Bản lời đã được chuẩn hóa (`LyricsResponse`): bỏ dòng trống, bỏ dòng thông tin như `[ti:...]`, viết lại mốc thời gian theo 1 dạng `[mm:ss.xx]`. Ví dụ `[0:12.5]` thành `[00:12.50]`.

| Trường | Kiểu | Ý nghĩa |
|---|---|---|
| `songId` | số | Mã bài hát |
| `synced` | true / false | `true`: mỗi dòng có mốc thời gian, chạy theo nhạc được. `false`: lời thường, hoặc chưa có lời |
| `content` | chuỗi | Toàn bộ lời đã được chuẩn hóa, các dòng cách nhau bởi ký tự xuống dòng `\n`. Chưa có lời thì là `""` |
| `lines` | mảng | Từng dòng: `{ timeMs, text }`. `timeMs` là mốc tính bằng mili giây từ đầu bài (`12500` = giây thứ 12,5), hoặc `null` với lời thường. `text` có thể rỗng (đoạn nhạc không lời). Chưa có lời thì là `[]` |
| `updatedAt` | chuỗi hoặc `null` | Lần lưu lời gần nhất. `null` khi chưa có lời |

#### Lỗi riêng

| Mã | `message` | Khi nào | Giao diện nên làm |
|---|---|---|---|
| 400 | `Lyrics must not be empty` | `content` rỗng, hoặc chỉ có dòng trống và dòng thông tin `[ti:...]` | Báo đỏ ô soạn lời |
| 400 | `Lyrics must not exceed 300 lines` | Quá 300 dòng có nội dung | Báo dưới ô soạn lời |
| 400 | `Line N: invalid time, seconds must be 00 - 59` | Dòng N có phần giây từ 60 trở lên, ví dụ `[01:75.00]` | Bôi đỏ dòng N |
| 400 | `Line N: time is longer than the song` | Mốc thời gian ở dòng N vượt quá độ dài bài | Bôi đỏ dòng N |
| 400 | `Line N: time must be greater than the previous line` | Mốc ở dòng N không lớn hơn mốc dòng có mốc ngay trước | Bôi đỏ dòng N |
| 400 | `Line N: must not exceed 200 characters` | Phần chữ của dòng N dài hơn 200 ký tự | Bôi đỏ dòng N |
| 400 | `Only X/Y lines have a time. Either all lines must have a time or none` | Trộn dòng có mốc và dòng không mốc (X dòng có mốc trên tổng Y dòng) | Báo dưới ô soạn lời |
| 400 | `Song does not exist` | Không có bài với id đó, bài không phải của bạn, hoặc bài đã bị xóa | Quay về danh sách, tải lại dữ liệu |
| 400 | `Invalid parameter: songId` | `{songId}` trên đường dẫn không phải số (ví dụ gõ nhầm `undefined`) |  |
| 400 | `Only active artists can manage songs` | Hiếm gặp: tài khoản vừa bị đổi role hoặc bị khóa đúng lúc gửi request | Gọi lại hồ sơ (role có thể vừa đổi), ẩn khu vực nghệ sĩ |
| 409 | `Data already exists` | Hiếm gặp: 2 request cùng tạo lời cho 1 bài trong cùng 1 tích tắc | Cho thử lại |

Nhập sai mẫu thì nhận mã 400 kèm message ở cột "Báo lỗi khi sai" của bảng Gửi lên.

Lỗi chung của mọi API (400 `Invalid request data`, 401, 403, 429, 500): xem E0.5.

#### Server làm gì

1. Kiểm tra mẫu `content` (không rỗng, tối đa 10.000 ký tự).
2. Kiểm tra nghệ sĩ, tìm bài của mình (lưu được ở mọi trạng thái của bài, trừ đã xóa).
3. Đọc từng dòng, kiểm tra theo luật ở mục 15.4. `N` trong message là số thứ tự dòng trong nội dung gửi lên, tính từ 1, có tính cả dòng trống.
4. Bài đã có lời thì thay nội dung cũ, chưa có thì tạo mới. Lưu bản đã chuẩn hóa.

Dữ liệu thay đổi:

- MySQL: thêm hoặc sửa 1 dòng `song_lyrics`.

#### Thử nhanh

Chạy trước 1 dòng `TOKEN=<token của bạn>`, rồi:

```bash
curl -X PUT "http://157.66.100.87:8080/api/artist/songs/40/lyrics" \
  -H "Authorization: Bearer $TOKEN" \
  -H "Content-Type: application/json" \
  -d '{"content": "[ti:Chiều Mưa]\n[00:12.50] Chiều nay mưa rơi bên hiên\n[00:17.20] Nhớ em như nhớ một miền\n[00:22.00]"}'
```

#### Lưu ý cho frontend

- Lưu lời không làm bài phải duyệt lại.
- Lỗi dạng `Line N: ...`: bôi đỏ dòng thứ N trong ô soạn (W6.7).
- Sau khi lưu, điền lại ô soạn bằng `content` trả về để người dùng thấy bản đã chuẩn hóa.
- Hướng dẫn ngắn nên hiện dưới ô soạn: "Mỗi dòng 1 câu. Muốn lời chạy theo nhạc, thêm mốc thời gian ở đầu mọi dòng, ví dụ `[00:12.50] Câu hát`".

---

### E25. Xóa lời bài hát

`DELETE /api/artist/songs/{songId}/lyrics`

| Mục | Thông tin |
|---|---|
| Use case | Không có trong sơ đồ (thêm sau) |
| Ai gọi được | Chỉ tài khoản `ARTIST` |
| Token | Cần: header `Authorization: Bearer <token>` |
| Giới hạn | 100 request / 60 giây / tài khoản |
| Đọc thêm | Nghiệp vụ: mục 15. Code: `LyricsController.deleteLyrics` → `LyricsService.deleteLyrics` (C15, C21) |

#### Gửi lên

Trên đường dẫn: `{songId}` là số (mã bài hoặc mã nghệ sĩ). Ví dụ `/api/artist/songs/40/lyrics`.

Không có body.

#### Thành công

Mã 200, trả về:

```json
{
  "message": "Lyrics have been deleted"
}
```

#### Lỗi riêng

| Mã | `message` | Khi nào | Giao diện nên làm |
|---|---|---|---|
| 400 | `Song has no lyrics` | Bài chưa có lời | Ẩn nút xóa lời |
| 400 | `Song does not exist` | Không có bài với id đó, bài không phải của bạn, hoặc bài đã bị xóa | Quay về danh sách, tải lại dữ liệu |
| 400 | `Invalid parameter: songId` | `{songId}` trên đường dẫn không phải số (ví dụ gõ nhầm `undefined`) |  |
| 400 | `Only active artists can manage songs` | Hiếm gặp: tài khoản vừa bị đổi role hoặc bị khóa đúng lúc gửi request | Gọi lại hồ sơ (role có thể vừa đổi), ẩn khu vực nghệ sĩ |

Lỗi chung của mọi API (401, 403, 429, 500): xem E0.5.

#### Server làm gì

1. Kiểm tra nghệ sĩ, tìm bài của mình.
2. Bài phải đang có lời, xóa bản lời.

Dữ liệu thay đổi:

- MySQL: xóa 1 dòng `song_lyrics`.

#### Thử nhanh

Chạy trước 1 dòng `TOKEN=<token của bạn>`, rồi:

```bash
curl -X DELETE "http://157.66.100.87:8080/api/artist/songs/40/lyrics" \
  -H "Authorization: Bearer $TOKEN"
```

#### Lưu ý cho frontend

- Chỉ hiện nút "Xóa lời" khi E23 trả `lines` khác rỗng.

---

### E26. Admin: danh sách bài hát

`GET /api/admin/songs`

| Mục | Thông tin |
|---|---|
| Use case | UC34 Xem toàn bộ bài hát |
| Ai gọi được | Chỉ tài khoản `ADMIN` |
| Token | Cần: header `Authorization: Bearer <token>` |
| Giới hạn | 100 request / 60 giây / tài khoản |
| Đọc thêm | Nghiệp vụ: mục 10.1, 21. Code: `AdminSongController.getSongs` → `AdminSongService.getSongs` (C14, C20) |

#### Gửi lên

Tham số sau dấu `?` (query):

| Tham số | Bắt buộc | Mặc định | Luật |
|---|---|---|---|
| `status` | Không | (mọi trạng thái trừ `DELETED`) | Lọc theo 1 trạng thái: `PENDING`, `APPROVED`, `REJECTED`, `HIDDEN` hoặc `DELETED`. Viết IN HOA |
| `page` | Không | `0` | Như E1 |
| `size` | Không | `20` | Như E1 |

Ví dụ: `/api/admin/songs?status=PENDING&page=0&size=20`

#### Thành công

Mã 200, trả về:

```json
{
  "content": [
    {
      "id": 40,
      "title": "Chiều Mưa",
      "audioUrl": "/uploads/songs/audio/7b1e4f2a-9c3d-4e5f-8a6b-1c2d3e4f5a6b.mp3",
      "coverUrl": "/uploads/songs/covers/a90f3c2d-1b4e-4f6a-9c8d-7e6f5a4b3c11.jpg",
      "canvasUrl": null,
      "durationSeconds": 214,
      "playCount": 0,
      "status": "PENDING",
      "released": false,
      "releaseAt": "2026-12-24T20:00:00",
      "rejectReason": null,
      "artistId": 3,
      "artistName": "Mây Chiều",
      "featuredArtists": [
        {
          "id": 9,
          "artistName": "Gió Sớm"
        }
      ],
      "genreId": 5,
      "genreName": "Ballad",
      "createdAt": "2026-12-20T09:15:02.481375",
      "updatedAt": "2026-12-20T09:15:02.481375"
    }
  ],
  "page": 0,
  "size": 20,
  "totalElements": 4,
  "totalPages": 1
}
```

1 trang (`PageResponse`) bài hát dạng `SongManageResponse` (E12), bài đăng gần nhất đứng đầu.

#### Lỗi riêng

| Mã | `message` | Khi nào | Giao diện nên làm |
|---|---|---|---|
| 400 | `Invalid parameter: status` | `status` viết thường (`pending`) hoặc không có trong danh sách |  |
| 400 | `Invalid parameter: page` | `page` không phải số |  |
| 400 | `Invalid parameter: size` | `size` không phải số |  |

Lỗi chung của mọi API (401, 403, 429, 500): xem E0.5.

#### Server làm gì

1. Không có `status`: lấy mọi bài trừ `DELETED`. Có: chỉ lấy bài ở trạng thái đó.
2. Sắp xếp theo lúc đăng giảm dần, cắt trang (tối đa 50 bài / trang).

Dữ liệu thay đổi: không có.

#### Thử nhanh

Chạy trước 1 dòng `TOKEN=<token của bạn>`, rồi:

```bash
curl -X GET "http://157.66.100.87:8080/api/admin/songs?status=PENDING&page=0&size=20" \
  -H "Authorization: Bearer $TOKEN"
```

#### Lưu ý cho frontend

- Trang "Chờ duyệt" của Admin: gọi với `status=PENDING`.
- Admin nghe thử trước khi duyệt bằng `BASE_URL + audioUrl` (file nhạc xem được ở mọi trạng thái, trừ bài đã xóa vì file đã bị xóa).

---

### E27. Admin: duyệt bài

`PUT /api/admin/songs/{songId}/approve`

| Mục | Thông tin |
|---|---|
| Use case | UC35 Duyệt bài hát |
| Ai gọi được | Chỉ tài khoản `ADMIN` |
| Token | Cần: header `Authorization: Bearer <token>` |
| Giới hạn | 100 request / 60 giây / tài khoản |
| Đọc thêm | Nghiệp vụ: mục 10.2. Code: `AdminSongController.approveSong` → `AdminSongService.approveSong` (C14, C20) |

#### Gửi lên

Trên đường dẫn: `{songId}` là số (mã bài hoặc mã nghệ sĩ). Ví dụ `/api/admin/songs/40/approve`.

Không có body.

#### Thành công

Mã 200, trả về:

```json
{
  "id": 40,
  "title": "Chiều Mưa",
  "audioUrl": "/uploads/songs/audio/7b1e4f2a-9c3d-4e5f-8a6b-1c2d3e4f5a6b.mp3",
  "coverUrl": "/uploads/songs/covers/a90f3c2d-1b4e-4f6a-9c8d-7e6f5a4b3c11.jpg",
  "canvasUrl": null,
  "durationSeconds": 214,
  "playCount": 0,
  "status": "APPROVED",
  "released": false,
  "releaseAt": "2026-12-24T20:00:00",
  "rejectReason": null,
  "artistId": 3,
  "artistName": "Mây Chiều",
  "featuredArtists": [
    {
      "id": 9,
      "artistName": "Gió Sớm"
    }
  ],
  "genreId": 5,
  "genreName": "Ballad",
  "createdAt": "2026-12-20T09:15:02.481375",
  "updatedAt": "2026-12-20T09:15:02.481375"
}
```

Bài sau khi duyệt (`SongManageResponse`). `released` là `false` nếu bài có lịch ở tương lai, `true` nếu phát hành ngay.

#### Lỗi riêng

| Mã | `message` | Khi nào | Giao diện nên làm |
|---|---|---|---|
| 400 | `Only pending songs can be approved` | Bài không ở `PENDING` (đã được duyệt, bị từ chối, đang ẩn) | Tải lại danh sách |
| 400 | `Artist account is not active` | Nghệ sĩ của bài đang bị khóa / vô hiệu hóa / đã xóa, hoặc không còn là ARTIST | Báo quản trị viên, tải lại danh sách |
| 400 | `Song does not exist` | Không có bài với id đó, hoặc bài đã bị nghệ sĩ xóa | Quay về danh sách, tải lại dữ liệu |
| 400 | `Invalid parameter: songId` | `{songId}` trên đường dẫn không phải số (ví dụ gõ nhầm `undefined`) |  |
| 409 | `This data was changed by someone else, please reload and try again` | Có người khác (Admin, hoặc chính bạn ở tab / máy khác) sửa bài này cùng lúc | Tải lại bài hát rồi cho làm lại |

Lỗi chung của mọi API (401, 403, 429, 500): xem E0.5.

#### Server làm gì

1. Tìm bài (bài đã xóa coi như không có), bài phải đang `PENDING`.
2. Nghệ sĩ của bài phải còn hoạt động.
3. Bài không có lịch: đặt giờ phát hành = bây giờ (phát hành ngay). Có lịch: giữ nguyên, kể cả khi lịch đã qua (thì cũng phát hành ngay).
4. Xóa lý do từ chối cũ, đổi trạng thái sang `APPROVED`.

Dữ liệu thay đổi:

- MySQL: `songs.status` → `APPROVED`, `reject_reason` → `NULL`, có thể `release_at` → bây giờ.

#### Thử nhanh

Chạy trước 1 dòng `TOKEN=<token của bạn>`, rồi:

```bash
curl -X PUT "http://157.66.100.87:8080/api/admin/songs/40/approve" \
  -H "Authorization: Bearer $TOKEN"
```

#### Lưu ý cho frontend

- Duyệt xong, bài tự xuất hiện với người nghe đúng giờ `releaseAt`, không cần làm gì thêm.

---

### E28. Admin: từ chối bài

`PUT /api/admin/songs/{songId}/reject`

| Mục | Thông tin |
|---|---|
| Use case | UC35 Duyệt bài hát (nhánh từ chối) |
| Ai gọi được | Chỉ tài khoản `ADMIN` |
| Token | Cần: header `Authorization: Bearer <token>` |
| Giới hạn | 100 request / 60 giây / tài khoản |
| Đọc thêm | Nghiệp vụ: mục 10.3. Code: `AdminSongController.rejectSong` → `AdminSongService.rejectSong` (C14, C20) |

#### Gửi lên

Trên đường dẫn: `{songId}` là số (mã bài hoặc mã nghệ sĩ). Ví dụ `/api/admin/songs/40/reject`.

Body JSON:

```json
{
  "reason": "Ảnh bìa có nội dung không phù hợp"
}
```

| Trường | Bắt buộc | Luật | Báo lỗi khi sai |
|---|---|---|---|
| `reason` | Có | 1–255 ký tự. Nghệ sĩ sẽ thấy lý do này | `Reason is required` · `Reason must not exceed 255 characters` |

#### Thành công

Mã 200, trả về:

```json
{
  "id": 40,
  "title": "Chiều Mưa",
  "audioUrl": "/uploads/songs/audio/7b1e4f2a-9c3d-4e5f-8a6b-1c2d3e4f5a6b.mp3",
  "coverUrl": "/uploads/songs/covers/a90f3c2d-1b4e-4f6a-9c8d-7e6f5a4b3c11.jpg",
  "canvasUrl": null,
  "durationSeconds": 214,
  "playCount": 0,
  "status": "REJECTED",
  "released": false,
  "releaseAt": "2026-12-24T20:00:00",
  "rejectReason": "Ảnh bìa có nội dung không phù hợp",
  "artistId": 3,
  "artistName": "Mây Chiều",
  "featuredArtists": [
    {
      "id": 9,
      "artistName": "Gió Sớm"
    }
  ],
  "genreId": 5,
  "genreName": "Ballad",
  "createdAt": "2026-12-20T09:15:02.481375",
  "updatedAt": "2026-12-20T09:15:02.481375"
}
```

Bài sau khi từ chối (`SongManageResponse`), `status: "REJECTED"`, `rejectReason` là lý do (đã bỏ dấu cách 2 đầu).

#### Lỗi riêng

| Mã | `message` | Khi nào | Giao diện nên làm |
|---|---|---|---|
| 400 | `Only pending songs can be rejected` | Bài không ở `PENDING` | Tải lại danh sách |
| 400 | `Song does not exist` | Không có bài với id đó, hoặc bài đã bị nghệ sĩ xóa | Quay về danh sách, tải lại dữ liệu |
| 400 | `Invalid parameter: songId` | `{songId}` trên đường dẫn không phải số (ví dụ gõ nhầm `undefined`) |  |
| 409 | `This data was changed by someone else, please reload and try again` | Có người khác (Admin, hoặc chính bạn ở tab / máy khác) sửa bài này cùng lúc | Tải lại bài hát rồi cho làm lại |

Nhập sai mẫu thì nhận mã 400 kèm message ở cột "Báo lỗi khi sai" của bảng Gửi lên.

Lỗi chung của mọi API (400 `Invalid request data`, 401, 403, 429, 500): xem E0.5.

#### Server làm gì

1. Tìm bài, bài phải đang `PENDING`.
2. Đổi sang `REJECTED`, lưu lý do.

Dữ liệu thay đổi:

- MySQL: `songs.status` → `REJECTED`, `reject_reason` = lý do.

#### Thử nhanh

Chạy trước 1 dòng `TOKEN=<token của bạn>`, rồi:

```bash
curl -X PUT "http://157.66.100.87:8080/api/admin/songs/40/reject" \
  -H "Authorization: Bearer $TOKEN" \
  -H "Content-Type: application/json" \
  -d '{"reason": "Ảnh bìa có nội dung không phù hợp"}'
```

#### Lưu ý cho frontend

- Nghệ sĩ sửa tên / góp giọng (E15), đổi ảnh bìa (E16) hoặc đổi canvas (E21) thì bài tự quay lại `PENDING` để Admin duyệt lại.

---

### E29. Admin: gỡ bài đã duyệt

`PUT /api/admin/songs/{songId}/remove`

| Mục | Thông tin |
|---|---|
| Use case | UC36 Gỡ bài hát vi phạm |
| Ai gọi được | Chỉ tài khoản `ADMIN` |
| Token | Cần: header `Authorization: Bearer <token>` |
| Giới hạn | 100 request / 60 giây / tài khoản |
| Đọc thêm | Nghiệp vụ: mục 10.4, 8.6. Code: `AdminSongController.removeSong` → `AdminSongService.removeSong` (C14, C20) |

#### Gửi lên

Trên đường dẫn: `{songId}` là số (mã bài hoặc mã nghệ sĩ). Ví dụ `/api/admin/songs/40/remove`.

Body JSON:

```json
{
  "reason": "Vi phạm bản quyền"
}
```

| Trường | Bắt buộc | Luật | Báo lỗi khi sai |
|---|---|---|---|
| `reason` | Có | 1–255 ký tự | `Reason is required` · `Reason must not exceed 255 characters` |

#### Thành công

Mã 200, trả về:

```json
{
  "id": 40,
  "title": "Chiều Mưa",
  "audioUrl": "/uploads/songs/audio/7b1e4f2a-9c3d-4e5f-8a6b-1c2d3e4f5a6b.mp3",
  "coverUrl": "/uploads/songs/covers/a90f3c2d-1b4e-4f6a-9c8d-7e6f5a4b3c11.jpg",
  "canvasUrl": null,
  "durationSeconds": 214,
  "playCount": 1520,
  "status": "REJECTED",
  "released": false,
  "releaseAt": "2026-12-24T20:00:00",
  "rejectReason": "Vi phạm bản quyền",
  "artistId": 3,
  "artistName": "Mây Chiều",
  "featuredArtists": [
    {
      "id": 9,
      "artistName": "Gió Sớm"
    }
  ],
  "genreId": 5,
  "genreName": "Ballad",
  "createdAt": "2026-12-20T09:15:02.481375",
  "updatedAt": "2026-12-20T09:15:02.481375"
}
```

Bài sau khi gỡ (`SongManageResponse`), `status: "REJECTED"`.

#### Lỗi riêng

| Mã | `message` | Khi nào | Giao diện nên làm |
|---|---|---|---|
| 400 | `Only approved songs can be removed` | Bài không ở `APPROVED` hoặc `HIDDEN` | Tải lại danh sách |
| 400 | `Song does not exist` | Không có bài với id đó, hoặc bài đã bị nghệ sĩ xóa | Quay về danh sách, tải lại dữ liệu |
| 400 | `Invalid parameter: songId` | `{songId}` trên đường dẫn không phải số (ví dụ gõ nhầm `undefined`) |  |
| 409 | `This data was changed by someone else, please reload and try again` | Có người khác (Admin, hoặc chính bạn ở tab / máy khác) sửa bài này cùng lúc | Tải lại bài hát rồi cho làm lại |

Nhập sai mẫu thì nhận mã 400 kèm message ở cột "Báo lỗi khi sai" của bảng Gửi lên.

Lỗi chung của mọi API (400 `Invalid request data`, 401, 403, 429, 500): xem E0.5.

#### Server làm gì

1. Tìm bài, bài phải đang `APPROVED` hoặc `HIDDEN`.
2. Đổi sang `REJECTED`, lưu lý do. Lượt nghe giữ nguyên.

Dữ liệu thay đổi:

- MySQL: `songs.status` → `REJECTED`, `reject_reason` = lý do.

#### Thử nhanh

Chạy trước 1 dòng `TOKEN=<token của bạn>`, rồi:

```bash
curl -X PUT "http://157.66.100.87:8080/api/admin/songs/40/remove" \
  -H "Authorization: Bearer $TOKEN" \
  -H "Content-Type: application/json" \
  -d '{"reason": "Vi phạm bản quyền"}'
```

#### Lưu ý cho frontend

- Bài biến mất ngay với người nghe. Nghệ sĩ sửa lại thì bài quay về `PENDING`, Admin duyệt lại (mục 8.6).

---

### E30. Bảng tra nhanh 29 API

| # | Method | Đường dẫn | Ai gọi | Gửi lên | Thành công trả về |
|---|---|---|---|---|---|
| E1 | GET | `/api/songs` | Đã đăng nhập | query `genreId`, `page`, `size` | Trang bài hát |
| E2 | GET | `/api/songs/search` | Đã đăng nhập | query `keyword`, `page`, `size` | Trang bài hát |
| E3 | GET | `/api/songs/{songId}` | Đã đăng nhập | — | 1 bài hát |
| E4 | POST | `/api/songs/{songId}/play` | Đã đăng nhập | — | `message` |
| E5 | GET | `/api/songs/artists/{artistId}` | Đã đăng nhập | query `page`, `size` | Nghệ sĩ + trang bài hát |
| E6 | GET | `/api/genres` | Đã đăng nhập | — | Mảng thể loại |
| E7 | GET | `/api/users/me/history` | Đã đăng nhập | — | Mảng lịch sử nghe |
| E8 | GET | `/api/songs/{songId}/lyrics` | Đã đăng nhập | — | Lời bài hát |
| E9 | GET | `/api/songs/{songId}/recommendations` | Đã đăng nhập | query `limit`, `excludeIds` | Mảng bài hát |
| E10 | GET | `/api/songs/{songId}/recommendations/artist` | Đã đăng nhập | query `limit` | Mảng bài hát |
| E11 | GET | `/api/recommendations/genres` | Đã đăng nhập | query `genreIds`, `limit` | Mảng bài hát |
| E12 | POST | `/api/artist/songs` | ARTIST | form-data `title`, `genreId`, `audio`, `cover`, `featuredArtistIds`, `releaseAt` | 1 bài hát |
| E13 | GET | `/api/artist/songs` | ARTIST | — | Mảng bài hát |
| E14 | GET | `/api/artist/search-artists` | ARTIST | query `keyword` | Mảng nghệ sĩ |
| E15 | PUT | `/api/artist/songs/{songId}` | ARTIST | JSON `title`, `featuredArtistIds` | 1 bài hát |
| E16 | PUT | `/api/artist/songs/{songId}/cover` | ARTIST | form-data `cover` | 1 bài hát |
| E17 | PUT | `/api/artist/songs/{songId}/release` | ARTIST | JSON `releaseAt` | 1 bài hát |
| E18 | PUT | `/api/artist/songs/{songId}/hide` | ARTIST | — | 1 bài hát |
| E19 | PUT | `/api/artist/songs/{songId}/show` | ARTIST | — | 1 bài hát |
| E20 | DELETE | `/api/artist/songs/{songId}` | ARTIST | — | `message` |
| E21 | PUT | `/api/artist/songs/{songId}/canvas` | ARTIST | form-data `canvas` | 1 bài hát |
| E22 | DELETE | `/api/artist/songs/{songId}/canvas` | ARTIST | — | 1 bài hát |
| E23 | GET | `/api/artist/songs/{songId}/lyrics` | ARTIST | — | Lời bài hát |
| E24 | PUT | `/api/artist/songs/{songId}/lyrics` | ARTIST | JSON `content` | Lời bài hát |
| E25 | DELETE | `/api/artist/songs/{songId}/lyrics` | ARTIST | — | `message` |
| E26 | GET | `/api/admin/songs` | ADMIN | query `status`, `page`, `size` | Trang bài hát |
| E27 | PUT | `/api/admin/songs/{songId}/approve` | ADMIN | — | 1 bài hát |
| E28 | PUT | `/api/admin/songs/{songId}/reject` | ADMIN | JSON `reason` | 1 bài hát |
| E29 | PUT | `/api/admin/songs/{songId}/remove` | ADMIN | JSON `reason` | 1 bài hát |

File nhạc, ảnh, video (`/uploads/...`) không phải API: mở thẳng bằng `BASE_URL + đường dẫn`, không cần token (E0.8).

---

## PHẦN W — HƯỚNG DẪN CHO BẠN LÀM FRONTEND WEB (REACT)

Phần này viết cho bạn làm web bằng React. Phần này nối tiếp Phần W của `docs/user.md`: file gọi API chung (`client.js`), lưu đăng nhập (`AuthContext`), xử lý lỗi (`errors.js`) đã có ở đó. Ở đây chỉ nói những gì riêng của module Song.

Chi tiết từng API (gửi gì, nhận gì, lỗi gì): Phần E.

### W1. Bức tranh chung

#### W1.1. Các màn hình của module Song

| Màn hình | Ai thấy | API dùng | Hướng dẫn |
|---|---|---|---|
| Trang chủ: bài mới, lọc theo thể loại, "Dành cho bạn", "Nghe gần đây" | Mọi người | E1, E6, E7, E11 | W6.1, W6.12 |
| Tìm kiếm | Mọi người | E2 | W6.2 |
| Thanh phát nhạc (luôn nằm dưới cùng) và màn "Đang phát" | Mọi người | File nhạc, E4, E8, E9 | W6.3, W6.4, W6.6 |
| Chi tiết bài, trang nghệ sĩ | Mọi người | E3, E5, E10 | W6.5 |
| Đăng bài | Nghệ sĩ | E6, E12, E14 | W6.8 |
| Bài hát của tôi | Nghệ sĩ | E13 | W6.9 |
| Sửa bài: tên, người góp giọng, ảnh bìa, lịch, canvas, lời, ẩn / hiện / xóa | Nghệ sĩ | E14 → E25 | W6.6, W6.7, W6.10 |
| Duyệt bài | Quản trị viên | E26 → E29 | W6.11 |

#### W1.2. Cấu trúc thư mục gợi ý

Thêm vào cấu trúc đã có ở `docs/user.md` W2.3:

| Thư mục | File | Dùng để | Xem |
|---|---|---|---|
| `api/` | `songApi.js` | 29 hàm gọi 29 API của module Song | W3.2 |
| | `viSong.js` | Bảng dịch message của module Song | W5.1 |
| `player/` | `PlayerContext.jsx` | Trình phát nhạc dùng chung cho cả web | W6.3 |
| | `LyricsView.jsx` | Lời bài hát chạy theo nhạc | W6.4 |
| `utils/` | `media.js` | Ghép đường dẫn file, đổi giây thành `3:34`, tạo chuỗi giờ | W4 |
| `pages/` | `HomePage.jsx`, `SearchPage.jsx`, `SongPage.jsx`, `ArtistPage.jsx` | Các trang của người nghe | W6.1 → W6.5 |
| `pages/artist/` | `UploadSongPage.jsx`, `MySongsPage.jsx`, `EditSongPage.jsx` | Các trang của nghệ sĩ | W6.6 → W6.10 |
| `pages/admin/` | `AdminSongsPage.jsx` | Trang duyệt bài | W6.11 |

#### W1.3. Web chạy `https`, backend chạy `http`: thêm cả file nhạc, ảnh, video

`docs/user.md` W1.3 đã nói: web trên Vercel chạy `https`, backend chỉ có `http`, trình duyệt chặn web gọi API. Với module Song còn thêm 1 chuyện: trình duyệt cũng chặn (hoặc tự đổi sang `https` rồi tải hỏng) file nhạc, ảnh, video lấy từ địa chỉ `http`. Kết quả: web gọi được API nhưng không phát được nhạc, không hiện được ảnh bìa.

Cách A ở `docs/user.md` W1.3 (proxy qua Vercel) đã chuyển tiếp cả `/uploads/...`, nên giải quyết được cả file. Khi đó `BASE_URL` lúc chạy thật là chuỗi rỗng `""` và mọi đường dẫn file tự thành `https://<web của bạn>/uploads/...`.

Hai điều cần tự thử sau khi deploy lên Vercel, vì chưa có ai kiểm chứng:

- **Tua nhạc** qua proxy: kéo thanh thời gian tới giữa bài, nhạc phải phát ngay từ chỗ đó.
- **Đăng bài file lớn** (10–20MB) qua proxy: Vercel có giới hạn dung lượng cho 1 số loại request. Nếu đăng bài trên bản Vercel bị lỗi mà trên máy bạn chạy được, báo backend. Cách B (cho backend chạy `https`) không gặp vấn đề này.

---

### W2. Chuẩn bị

Dùng lại nguyên các file ở `docs/user.md`:

| File | Ở `docs/user.md` |
|---|---|
| `src/api/client.js` (axios dùng chung, tự gắn token, bắt 401) | W3.1 |
| `src/auth/AuthContext.jsx`, `src/auth/RequireAuth.jsx` | W4.2, W4.3 |
| `src/api/errors.js` | W5.1 (sẽ mở rộng ở W5.1 dưới đây) |

Khai báo thêm các trang của module Song (cùng chỗ khai báo `<Routes>` ở `docs/user.md` W4.3):

```jsx
<Route path="/" element={<RequireAuth><HomePage /></RequireAuth>} />
<Route path="/search" element={<RequireAuth><SearchPage /></RequireAuth>} />
<Route path="/songs/:songId" element={<RequireAuth><SongPage /></RequireAuth>} />
<Route path="/artists/:artistId" element={<RequireAuth><ArtistPage /></RequireAuth>} />
<Route path="/artist/upload" element={<RequireAuth roles={["ARTIST"]}><UploadSongPage /></RequireAuth>} />
<Route path="/artist/songs" element={<RequireAuth roles={["ARTIST"]}><MySongsPage /></RequireAuth>} />
<Route path="/artist/songs/:songId" element={<RequireAuth roles={["ARTIST"]}><EditSongPage /></RequireAuth>} />
<Route path="/admin/songs" element={<RequireAuth roles={["ADMIN"]}><AdminSongsPage /></RequireAuth>} />
```

Mọi trang đều bọc `RequireAuth` vì mọi API của module Song cần đăng nhập.

Trình phát nhạc phải nằm ngoài `<Routes>` để nhạc không tắt khi chuyển trang. Bọc ứng dụng trong `main.jsx`:

```jsx
<BrowserRouter>
  <AuthProvider>
    <PlayerProvider>
      <App />
    </PlayerProvider>
  </AuthProvider>
</BrowserRouter>
```

---

### W3. File gọi API

#### W3.1. Sửa 1 chỗ trong `client.js`: tham số là mảng

API gợi ý nhận danh sách id dạng `excludeIds=12&excludeIds=15` (E0.2). Mặc định axios lại viết mảng thành `excludeIds[]=12&excludeIds[]=15`, server không hiểu, coi như không gửi.

Sửa chỗ tạo axios trong `src/api/client.js` (`docs/user.md` W3.1), thêm 1 dòng:

```js
const client = axios.create({
  baseURL: BASE_URL,
  timeout: 20000,
  paramsSerializer: { indexes: null }, // mảng thành excludeIds=12&excludeIds=15
});
```

#### W3.2. `src/api/songApi.js`: đủ 29 API

```js
import client from "./client";

// Mọi hàm trả thẳng dữ liệu (res.data), lỗi thì ném ra để màn hình tự bắt
const get = (url, params) => client.get(url, { params }).then((res) => res.data);
const put = (url, body) => client.put(url, body).then((res) => res.data);
const del = (url) => client.delete(url).then((res) => res.data);

// ===== Người nghe (E1 → E11) =====
export const songApi = {
  list: ({ genreId, page = 0, size = 20 } = {}) => get("/api/songs", { genreId, page, size }),            // E1
  search: (keyword, page = 0, size = 20) => get("/api/songs/search", { keyword, page, size }),             // E2
  detail: (songId) => get(`/api/songs/${songId}`),                                                         // E3
  play: (songId) => client.post(`/api/songs/${songId}/play`).then((res) => res.data),                      // E4
  artistPage: (artistId, page = 0, size = 20) => get(`/api/songs/artists/${artistId}`, { page, size }),   // E5
  genres: () => get("/api/genres"),                                                                        // E6
  history: () => get("/api/users/me/history"),                                                             // E7
  lyrics: (songId) => get(`/api/songs/${songId}/lyrics`),                                                  // E8
  nextSongs: (songId, limit = 5, excludeIds = []) =>
    get(`/api/songs/${songId}/recommendations`, { limit, excludeIds }),                                    // E9
  moreFromArtist: (songId, limit = 5) => get(`/api/songs/${songId}/recommendations/artist`, { limit }),   // E10
  forYou: (genreIds, limit = 10) => get("/api/recommendations/genres", { genreIds, limit }),               // E11
};

// ===== Nghệ sĩ (E12 → E25) =====
export const artistSongApi = {
  upload: (form, onProgress) =>                                                                            // E12
    client.post("/api/artist/songs", form, { onUploadProgress: onProgress, timeout: 0 }).then((res) => res.data),
  mySongs: () => get("/api/artist/songs"),                                                                 // E13
  searchArtists: (keyword) => get("/api/artist/search-artists", { keyword }),                             // E14
  update: (songId, title, featuredArtistIds) =>
    put(`/api/artist/songs/${songId}`, { title, featuredArtistIds }),                                      // E15
  updateCover: (songId, file) => {                                                                         // E16
    const form = new FormData();
    form.append("cover", file);
    return put(`/api/artist/songs/${songId}/cover`, form);
  },
  updateRelease: (songId, releaseAt) => put(`/api/artist/songs/${songId}/release`, { releaseAt }),        // E17
  hide: (songId) => put(`/api/artist/songs/${songId}/hide`),                                               // E18
  show: (songId) => put(`/api/artist/songs/${songId}/show`),                                               // E19
  remove: (songId) => del(`/api/artist/songs/${songId}`),                                                  // E20
  updateCanvas: (songId, file, onProgress) => {                                                            // E21
    const form = new FormData();
    form.append("canvas", file);
    return client.put(`/api/artist/songs/${songId}/canvas`, form, { onUploadProgress: onProgress, timeout: 0 })
      .then((res) => res.data);
  },
  removeCanvas: (songId) => del(`/api/artist/songs/${songId}/canvas`),                                     // E22
  myLyrics: (songId) => get(`/api/artist/songs/${songId}/lyrics`),                                         // E23
  saveLyrics: (songId, content) => put(`/api/artist/songs/${songId}/lyrics`, { content }),               // E24
  deleteLyrics: (songId) => del(`/api/artist/songs/${songId}/lyrics`),                                     // E25
};

// ===== Quản trị viên (E26 → E29) =====
export const adminSongApi = {
  list: ({ status, page = 0, size = 20 } = {}) => get("/api/admin/songs", { status, page, size }),         // E26
  approve: (songId) => put(`/api/admin/songs/${songId}/approve`),                                          // E27
  reject: (songId, reason) => put(`/api/admin/songs/${songId}/reject`, { reason }),                        // E28
  removeApproved: (songId, reason) => put(`/api/admin/songs/${songId}/remove`, { reason }),                // E29
};
```

| Chỗ | Giải thích |
|---|---|
| `get(url, params)` | Truyền tham số qua `params`, axios tự ghép sau dấu `?` và tự mã hóa chữ có dấu, dấu cách. Tham số `undefined` (ví dụ không lọc `genreId`) bị bỏ qua |
| `timeout: 0` ở `upload`, `updateCanvas` | Tắt giới hạn 20 giây cho request tải file lớn, mạng chậm có thể mất vài phút |
| `onUploadProgress` | axios gọi hàm này nhiều lần trong lúc gửi file, để vẽ thanh tiến trình (W6.8) |
| `put(url)` không có body | Các API ẩn, hiện, duyệt không cần body |
| Không tự đặt `Content-Type` | Gửi `FormData` thì axios tự điền `multipart/form-data` kèm `boundary`. Tự đặt là server không đọc được |

---

### W4. Hàm tiện ích: `src/utils/media.js`

```js
import { BASE_URL } from "../api/client";

// Đường dẫn tương đối của server → địa chỉ đầy đủ. null giữ nguyên null
export function mediaUrl(path) {
  return path ? BASE_URL + path : null;
}

// 214 → "3:34"
export function formatDuration(totalSeconds) {
  const s = Math.max(0, Math.floor(totalSeconds ?? 0));
  return `${Math.floor(s / 60)}:${String(s % 60).padStart(2, "0")}`;
}

// "2026-12-24T20:00:00" → "20:00 24/12/2026" (giờ Việt Nam, dùng thẳng, không cộng trừ)
export function formatDateTime(value) {
  if (!value) return "";
  const [date, time] = value.split("T");
  const [y, m, d] = date.split("-");
  return `${time.slice(0, 5)} ${d}/${m}/${y}`;
}

// Giá trị ô <input type="datetime-local"> ("2026-12-24T20:00") → chuỗi gửi server
export function toServerDateTime(inputValue) {
  return inputValue ? `${inputValue}:00` : null;
}

// Nhãn trạng thái cho trang "Bài hát của tôi" và trang Admin
export function songStatusLabel(song) {
  switch (song.status) {
    case "PENDING": return "Chờ duyệt";
    case "APPROVED": return song.released ? "Đã phát hành" : "Đã lên lịch";
    case "REJECTED": return `Bị từ chối: ${song.rejectReason ?? ""}`;
    case "HIDDEN": return "Đã ẩn";
    case "DELETED": return "Đã xóa";
    default: return song.status;
  }
}
```

| Hàm | Vì sao cần |
|---|---|
| `mediaUrl` | `audioUrl`, `coverUrl`, `canvasUrl`, `avatarUrl` chỉ là phần sau của địa chỉ (E0.8). Quên ghép `BASE_URL` là không phát được nhạc, không hiện được ảnh |
| `formatDateTime` | Cắt chuỗi thay vì dùng `new Date(...)`, để không bị trình duyệt tự đổi múi giờ |
| `toServerDateTime` | Ô chọn ngày giờ của trình duyệt cho ra `2026-12-24T20:00` (thiếu giây). Không dùng `toISOString()`: lệch 7 tiếng (E0.6) |

---

### W5. Xử lý lỗi

#### W5.1. Mở rộng `src/api/errors.js` cho module Song

Tạo file `src/api/viSong.js` (bảng dịch module Song, sinh từ bảng W5.3):

```js
// Bảng dịch message của module Song (W5.3): message gốc của server → câu hiển thị
// Lỗi 429 có số giây thay đổi nên xử lý riêng bằng mã 429 (W5.1), không nằm trong bảng này
export const VI_SONG = {
  // ----- Kiểm tra dữ liệu gửi lên (ô nhập sai mẫu) -----
  "Title is required": "Vui lòng nhập tên bài hát",
  "Title must not exceed 150 characters": "Tên bài hát tối đa 150 ký tự",
  "Genre is required": "Vui lòng chọn thể loại",
  "Audio file is required": "Vui lòng chọn file nhạc",
  "Maximum 5 featured artists": "Tối đa 5 nghệ sĩ góp giọng",
  "Reason is required": "Vui lòng nhập lý do",
  "Reason must not exceed 255 characters": "Lý do tối đa 255 ký tự",
  "Lyrics must not be empty": "Vui lòng nhập lời bài hát",
  "Lyrics must not exceed 10000 characters": "Lời bài hát tối đa 10.000 ký tự",
  // ----- Bài hát, nghệ sĩ, thể loại -----
  "Song does not exist": "Bài hát không tồn tại hoặc không còn phát hành",
  "Artist does not exist": "Nghệ sĩ không tồn tại",
  "User does not exist": "Không tìm thấy tài khoản",
  "Only active artists can manage songs": "Chỉ nghệ sĩ đang hoạt động mới quản lý được bài hát",
  "Genre does not exist": "Thể loại không tồn tại",
  "Release time must be in the future": "Giờ phát hành phải ở tương lai",
  "You cannot feature yourself": "Không thể tự thêm chính mình làm nghệ sĩ góp giọng",
  "Some featured artists do not exist": "Có nghệ sĩ góp giọng không tồn tại",
  "Cannot change the schedule of a released song": "Bài đã phát hành, không đổi lịch được nữa",
  "Only approved songs can be hidden": "Chỉ ẩn được bài đã được duyệt",
  "Only hidden songs can be shown again": "Chỉ hiện lại được bài đang ẩn",
  "Song has no canvas video": "Bài hát chưa có video canvas",
  "Only pending songs can be approved": "Chỉ duyệt được bài đang chờ duyệt",
  "Artist account is not active": "Tài khoản nghệ sĩ không còn hoạt động",
  "Only pending songs can be rejected": "Chỉ từ chối được bài đang chờ duyệt",
  "Only approved songs can be removed": "Chỉ gỡ được bài đã duyệt hoặc đang ẩn",
  // ----- Lời bài hát -----
  "Song has no lyrics": "Bài hát chưa có lời",
  "Lyrics must not exceed 300 lines": "Lời bài hát tối đa 300 dòng",
  // ----- Gợi ý bài hát -----
  "Genre ids are required": "Vui lòng chọn ít nhất 1 thể loại",
  "At most 10 genres are allowed": "Chọn tối đa 10 thể loại",
  // ----- File nhạc, ảnh, video -----
  "Only MP3 or WAV files are allowed": "Chỉ nhận file nhạc MP3 hoặc WAV",
  "MP3 file must not exceed 20MB": "File MP3 tối đa 20MB",
  "WAV file must not exceed 100MB": "File WAV tối đa 100MB",
  "Invalid or corrupted audio file": "File nhạc không hợp lệ hoặc đã bị hỏng",
  "Image file is required": "File ảnh rỗng, vui lòng chọn ảnh khác",
  "Image must not exceed 2MB": "Ảnh tối đa 2MB",
  "Only JPG, PNG or WEBP images are allowed": "Chỉ nhận ảnh JPG, PNG hoặc WEBP",
  "Invalid or corrupted image file": "File không phải ảnh hợp lệ hoặc đã bị hỏng",
  "Video file is required": "File video rỗng, vui lòng chọn video khác",
  "Video must not exceed 50MB": "Video tối đa 50MB",
  "Only MP4 videos are allowed": "Chỉ nhận video MP4",
  "Invalid or corrupted video file": "File video không hợp lệ hoặc đã bị hỏng",
  "File is required": "Vui lòng chọn file",
  "File is too large": "File quá lớn",
  // ----- Đăng nhập, quyền, hệ thống -----
  "Unauthorized, please login": "Vui lòng đăng nhập lại",
  "Your session has ended. Your account may have been logged in on another device": "Phiên đăng nhập đã kết thúc (có thể tài khoản vừa đăng nhập ở nơi khác). Vui lòng đăng nhập lại",
  "You do not have permission to access this resource": "Bạn không có quyền thực hiện thao tác này",
  "This data was changed by someone else, please reload and try again": "Dữ liệu vừa được người khác thay đổi, vui lòng tải lại",
  "Data already exists": "Dữ liệu vừa bị trùng, vui lòng thử lại",
  "Invalid request data": "Dữ liệu gửi lên không hợp lệ",
  "Internal server error": "Hệ thống đang gặp sự cố, vui lòng thử lại sau",
};

// Message có phần thay đổi (số dòng, số giây, id): [biểu thức chính quy, câu tiếng Việt]
// $1, $2 trong câu tiếng Việt được thay bằng phần số lấy ra từ message
export const VI_PATTERNS = [
  [/^Line (\d+): invalid time/, "Dòng $1: thời gian sai, giây phải từ 00 đến 59"],
  [/^Line (\d+): time is longer than the song/, "Dòng $1: thời gian vượt quá độ dài bài hát"],
  [/^Line (\d+): time must be greater/, "Dòng $1: thời gian phải lớn hơn dòng trước"],
  [/^Line (\d+): must not exceed 200 characters/, "Dòng $1: tối đa 200 ký tự"],
  [/^Only (\d+)\/(\d+) lines have a time/, "Chỉ $1/$2 dòng có thời gian. Hoặc tất cả các dòng đều có, hoặc không dòng nào có"],
  [/^Canvas video must be between 7 and 10 seconds \(current: ([\d.]+)s\)/, "Video canvas phải dài 7 đến 10 giây (video của bạn: $1 giây)"],
  [/^Featured artist is not available: (\d+)/, "Nghệ sĩ góp giọng (id $1) không còn hoạt động"],
  [/^Invalid value for /, "Dữ liệu gửi lên không hợp lệ"],
  [/^Invalid parameter: /, "Đường dẫn hoặc tham số không hợp lệ"],
];
```

Sửa `src/api/errors.js` của `docs/user.md` W5.1 để dùng chung cho cả 2 module. Có 3 chỗ sửa, phần còn lại giữ nguyên:

| # | Chỗ | Sửa thành |
|---|---|---|
| 1 | Đầu file | Thêm dòng `import { VI_SONG, VI_PATTERNS } from "./viSong";` |
| 2 | `export const VI = { ... };` | Đổi tên thành `const VI_USER = { ... };` (giữ nguyên nội dung), rồi thêm hàm `translateMessage` ở dưới |
| 3 | Dòng `if (message && VI[message]) return VI[message];` trong `getErrorMessage` | `const vi = translateMessage(message); if (vi) return vi;` |

Phần thêm ở chỗ số 2:

```js
// Gộp 2 bảng. Message trùng nhau (ví dụ "File is required") thì lấy câu của module Song
export const VI = { ...VI_USER, ...VI_SONG };

// Dịch 1 message. Không có trong bảng thì trả null
export function translateMessage(message) {
  if (!message) return null;
  if (VI[message]) return VI[message];
  for (const [regex, text] of VI_PATTERNS) {
    const match = message.match(regex);
    if (match) return text.replace(/\$(\d)/g, (_, i) => match[Number(i)]);
  }
  return null;
}
```

`getErrorMessage` sau khi sửa:

```js
export function getErrorMessage(error) {
  if (!error.response) {
    return "Không kết nối được máy chủ. Kiểm tra mạng rồi thử lại.";
  }
  const { status, data, headers } = error.response;

  if (status === 429) {
    const seconds = headers["retry-after"];
    return `Bạn thao tác quá nhanh, vui lòng thử lại sau ${seconds ?? "vài"} giây.`;
  }

  const message = data?.message;
  const vi = translateMessage(message);
  if (vi) return vi;
  if (status === 413) return "File quá lớn.";
  if (status >= 500) return "Hệ thống đang gặp sự cố, vui lòng thử lại sau.";
  return message || "Có lỗi xảy ra, vui lòng thử lại.";
}
```

Ví dụ: server trả `Line 7: time must be greater than the previous line`, hàm trả `Dòng 7: thời gian phải lớn hơn dòng trước`.

#### W5.2. Lỗi xử lý chung

Giống `docs/user.md` W5.2 (401, 403, 429, lỗi mạng), thêm 1 lỗi của module Song:

| Lỗi | Xử lý ở đâu | Làm gì |
|---|---|---|
| 409 `This data was changed by someone else, please reload and try again` | Màn hình sửa bài, trang Admin | Báo "Bài vừa được người khác thay đổi", gọi lại API lấy bài (E13 hoặc E26), cho người dùng làm lại |

#### W5.3. Bảng dịch toàn bộ message của module Song

Đây là mọi message module Song có thể trả về: 60 message, đúng từng chữ trong code. Message có chữ `N`, `X`, `Y`, `<id>`, `<tên>` là phần thay đổi, được so khớp bằng `VI_PATTERNS` ở W5.1.

**1. Kiểm tra dữ liệu gửi lên (ô nhập sai mẫu)**

| `message` server trả về | Mã | Hiện cho người dùng | Nên làm |
|---|---|---|---|
| `Title is required` | 400 | Vui lòng nhập tên bài hát | Báo đỏ ô tên bài |
| `Title must not exceed 150 characters` | 400 | Tên bài hát tối đa 150 ký tự | Báo đỏ ô tên bài |
| `Genre is required` | 400 | Vui lòng chọn thể loại | Báo đỏ ô thể loại |
| `Audio file is required` | 400 | Vui lòng chọn file nhạc | Báo đỏ ô chọn file nhạc |
| `Maximum 5 featured artists` | 400 | Tối đa 5 nghệ sĩ góp giọng | Không cho chọn thêm khi đã đủ 5 |
| `Reason is required` | 400 | Vui lòng nhập lý do | Báo đỏ ô lý do |
| `Reason must not exceed 255 characters` | 400 | Lý do tối đa 255 ký tự | Báo đỏ ô lý do |
| `Lyrics must not be empty` | 400 | Vui lòng nhập lời bài hát | Báo đỏ ô soạn lời |
| `Lyrics must not exceed 10000 characters` | 400 | Lời bài hát tối đa 10.000 ký tự | Hiện bộ đếm ký tự dưới ô soạn lời |
| `Invalid value for <tên trường>` | 400 | Dữ liệu gửi lên không hợp lệ | Lỗi code frontend: kiểm tra giá trị của trường đó (số, ngày giờ) |
| `Invalid parameter: <tên>` | 400 | Đường dẫn hoặc tham số không hợp lệ | Lỗi code frontend: id phải là số, trạng thái viết IN HOA |

**2. Bài hát, nghệ sĩ, thể loại**

| `message` server trả về | Mã | Hiện cho người dùng | Nên làm |
|---|---|---|---|
| `Song does not exist` | 400 | Bài hát không tồn tại hoặc không còn phát hành | Quay về danh sách, tải lại dữ liệu |
| `Artist does not exist` | 400 | Nghệ sĩ không tồn tại | Quay về trang trước |
| `User does not exist` | 400 | Không tìm thấy tài khoản | Đăng xuất, đăng nhập lại |
| `Only active artists can manage songs` | 400 | Chỉ nghệ sĩ đang hoạt động mới quản lý được bài hát | Gọi lại hồ sơ (role có thể vừa đổi), ẩn khu vực nghệ sĩ |
| `Genre does not exist` | 400 | Thể loại không tồn tại | Tải lại danh sách thể loại |
| `Release time must be in the future` | 400 | Giờ phát hành phải ở tương lai | Báo đỏ ô chọn giờ phát hành |
| `You cannot feature yourself` | 400 | Không thể tự thêm chính mình làm nghệ sĩ góp giọng | Bỏ chính mình khỏi danh sách chọn |
| `Featured artist is not available: <id>` | 400 | Có nghệ sĩ góp giọng không còn hoạt động | Bỏ nghệ sĩ có id đó khỏi danh sách, cho chọn lại |
| `Some featured artists do not exist` | 400 | Có nghệ sĩ góp giọng không tồn tại | Cho chọn lại danh sách nghệ sĩ góp giọng |
| `Cannot change the schedule of a released song` | 400 | Bài đã phát hành, không đổi lịch được nữa | Ẩn nút đổi lịch với bài đã phát hành |
| `Only approved songs can be hidden` | 400 | Chỉ ẩn được bài đã được duyệt | Tải lại bài, ẩn nút Ẩn |
| `Only hidden songs can be shown again` | 400 | Chỉ hiện lại được bài đang ẩn | Tải lại bài, ẩn nút Hiện |
| `Song has no canvas video` | 400 | Bài hát chưa có video canvas | Ẩn nút gỡ canvas |
| `Only pending songs can be approved` | 400 | Chỉ duyệt được bài đang chờ duyệt | Tải lại danh sách |
| `Artist account is not active` | 400 | Tài khoản nghệ sĩ không còn hoạt động | Báo quản trị viên, tải lại danh sách |
| `Only pending songs can be rejected` | 400 | Chỉ từ chối được bài đang chờ duyệt | Tải lại danh sách |
| `Only approved songs can be removed` | 400 | Chỉ gỡ được bài đã duyệt hoặc đang ẩn | Tải lại danh sách |

**3. Lời bài hát**

| `message` server trả về | Mã | Hiện cho người dùng | Nên làm |
|---|---|---|---|
| `Song has no lyrics` | 400 | Bài hát chưa có lời | Ẩn nút xóa lời |
| `Lyrics must not exceed 300 lines` | 400 | Lời bài hát tối đa 300 dòng | Báo dưới ô soạn lời |
| `Line N: invalid time, seconds must be 00 - 59` | 400 | Dòng N: thời gian sai, giây phải từ 00 đến 59 | Bôi đỏ dòng N |
| `Line N: time is longer than the song` | 400 | Dòng N: thời gian vượt quá độ dài bài hát | Bôi đỏ dòng N |
| `Line N: time must be greater than the previous line` | 400 | Dòng N: thời gian phải lớn hơn dòng trước | Bôi đỏ dòng N |
| `Line N: must not exceed 200 characters` | 400 | Dòng N: tối đa 200 ký tự | Bôi đỏ dòng N |
| `Only X/Y lines have a time. Either all lines must have a time or none` | 400 | Chỉ X/Y dòng có thời gian. Hoặc tất cả các dòng đều có, hoặc không dòng nào có | Báo dưới ô soạn lời |

**4. Gợi ý bài hát**

| `message` server trả về | Mã | Hiện cho người dùng | Nên làm |
|---|---|---|---|
| `Genre ids are required` | 400 | Vui lòng chọn ít nhất 1 thể loại | Bắt chọn thể loại trước khi gọi |
| `At most 10 genres are allowed` | 400 | Chọn tối đa 10 thể loại | Không cho chọn quá 10 |

**5. File nhạc, ảnh, video**

| `message` server trả về | Mã | Hiện cho người dùng | Nên làm |
|---|---|---|---|
| `Only MP3 or WAV files are allowed` | 400 | Chỉ nhận file nhạc MP3 hoặc WAV | Kiểm tra đuôi file trước khi gửi |
| `MP3 file must not exceed 20MB` | 400 | File MP3 tối đa 20MB | Kiểm tra dung lượng trước khi gửi |
| `WAV file must not exceed 100MB` | 400 | File WAV tối đa 100MB | Kiểm tra dung lượng trước khi gửi |
| `Invalid or corrupted audio file` | 400 | File nhạc không hợp lệ hoặc đã bị hỏng | Báo chọn file khác |
| `Image file is required` | 400 | File ảnh rỗng, vui lòng chọn ảnh khác | Báo chọn ảnh khác |
| `Image must not exceed 2MB` | 400 | Ảnh tối đa 2MB | Kiểm tra dung lượng trước khi gửi |
| `Only JPG, PNG or WEBP images are allowed` | 400 | Chỉ nhận ảnh JPG, PNG hoặc WEBP | Kiểm tra loại ảnh trước khi gửi |
| `Invalid or corrupted image file` | 400 | File không phải ảnh hợp lệ hoặc đã bị hỏng | Báo chọn ảnh khác |
| `Video file is required` | 400 | File video rỗng, vui lòng chọn video khác | Báo chọn video khác |
| `Video must not exceed 50MB` | 400 | Video tối đa 50MB | Kiểm tra dung lượng trước khi gửi |
| `Only MP4 videos are allowed` | 400 | Chỉ nhận video MP4 | Kiểm tra loại video trước khi gửi |
| `Invalid or corrupted video file` | 400 | File video không hợp lệ hoặc đã bị hỏng | Báo chọn video khác |
| `Canvas video must be between 7 and 10 seconds (current: Xs)` | 400 | Video canvas phải dài 7 đến 10 giây (video của bạn: X giây) | Kiểm tra độ dài video trước khi gửi |
| `File is required` | 400 | Vui lòng chọn file | Lỗi code frontend: kiểm tra tên key trong form-data |
| `File is too large` | 413 | File quá lớn | Kiểm tra dung lượng trước khi gửi |

**6. Đăng nhập, quyền, hệ thống**

| `message` server trả về | Mã | Hiện cho người dùng | Nên làm |
|---|---|---|---|
| `Unauthorized, please login` | 401 | Vui lòng đăng nhập lại | Xóa token, chuyển về trang đăng nhập |
| `Your session has ended. Your account may have been logged in on another device` | 401 | Phiên đăng nhập đã kết thúc (có thể tài khoản vừa đăng nhập ở nơi khác). Vui lòng đăng nhập lại | Xóa token, báo cho người dùng, chuyển về trang đăng nhập |
| `You do not have permission to access this resource` | 403 | Bạn không có quyền thực hiện thao tác này | Gọi lại hồ sơ (role có thể vừa đổi), ẩn chức năng |
| `This data was changed by someone else, please reload and try again` | 409 | Dữ liệu vừa được người khác thay đổi, vui lòng tải lại | Tải lại bài hát rồi cho làm lại |
| `Data already exists` | 409 | Dữ liệu vừa bị trùng, vui lòng thử lại | Cho thử lại |
| `Too many requests. Please try again in N seconds` | 429 | Bạn thao tác quá nhanh, vui lòng thử lại sau N giây | Đọc header Retry-After, khóa nút đúng số giây |
| `Invalid request data` | 400 | Dữ liệu gửi lên không hợp lệ | Lỗi code frontend: kiểm tra JSON, tên trường, định dạng ngày giờ |
| `Internal server error` | 500 | Hệ thống đang gặp sự cố, vui lòng thử lại sau | Báo backend kèm thời điểm và API bị lỗi |

Message của module User (đăng nhập, ảnh đại diện...): `docs/user.md` W5.3.

---

### W6. Từng màn hình

Quy tắc chung cho mọi nút gửi (giống `docs/user.md` W6): bấm xong thì khóa nút cho tới khi có trả lời; kiểm tra ô nhập trước khi gửi; không gọi API `POST` / `PUT` / `DELETE` trong `useEffect`.

#### W6.1. Trang chủ: danh sách bài, lọc theo thể loại, tải thêm

```jsx
import { useEffect, useState } from "react";
import { songApi } from "../api/songApi";
import { getErrorMessage } from "../api/errors";

export function useSongPages(genreId) {
  const [songs, setSongs] = useState([]);
  const [page, setPage] = useState(0);
  const [hasMore, setHasMore] = useState(true);
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState("");

  async function loadPage(nextPage) {
    setLoading(true);
    setError("");
    try {
      const data = await songApi.list({ genreId, page: nextPage, size: 20 });
      setSongs((old) => (nextPage === 0 ? data.content : [...old, ...data.content]));
      setPage(nextPage);
      setHasMore(nextPage < data.totalPages - 1);
    } catch (e) {
      setError(getErrorMessage(e));
    } finally {
      setLoading(false);
    }
  }

  // Đổi thể loại thì tải lại từ trang đầu. GET nên gọi trong useEffect được
  useEffect(() => { loadPage(0); }, [genreId]);

  return { songs, hasMore, loading, error, loadMore: () => loadPage(page + 1) };
}
```

Dùng trong trang:

```jsx
const [genreId, setGenreId] = useState(undefined);  // undefined = mọi thể loại
const { songs, hasMore, loading, error, loadMore } = useSongPages(genreId);

// ...
{songs.map((song) => <SongRow key={song.id} song={song} />)}
{hasMore && <button disabled={loading} onClick={loadMore}>{loading ? "Đang tải..." : "Tải thêm"}</button>}
```

- Ô chọn thể loại: lấy danh sách từ E6 1 lần lúc mở web, thêm 1 lựa chọn "Tất cả" (giá trị `undefined`).
- `SongRow` hiện ảnh bìa (`mediaUrl(song.coverUrl)`, `null` thì ảnh mặc định), tên bài, nghệ danh, người góp giọng (`featuredArtists.map(a => a.artistName).join(", ")`), độ dài (`formatDuration(song.durationSeconds)`).
- Bấm vào nghệ danh thì mở `/artists/{artistId}`. Bấm vào bài thì phát (W6.3).

#### W6.2. Tìm kiếm

```jsx
const [keyword, setKeyword] = useState("");
const [result, setResult] = useState(null);

// Chờ người dùng ngừng gõ 300ms rồi mới gọi API (debounce)
useEffect(() => {
  const timer = setTimeout(async () => {
    if (keyword.trim() === "") return setResult(null);
    try {
      setResult(await songApi.search(keyword.trim()));
    } catch (e) {
      setError(getErrorMessage(e));
    }
  }, 300);
  return () => clearTimeout(timer);   // gõ tiếp trong 300ms thì hủy lần gọi cũ
}, [keyword]);
```

- Kết quả rỗng (`content: []`): hiện "Không tìm thấy bài hát nào".
- Kết quả có nhiều trang thì "Tải thêm" giống W6.1, đổi `songApi.list` thành `songApi.search`.

#### W6.3. Trình phát nhạc: `src/player/PlayerContext.jsx`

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
  const recentIds = useRef([]);                  // các bài vừa phát, để gợi ý không lặp lại

  async function playSong(nextSong) {
    const audio = audioRef.current;
    audio.src = mediaUrl(nextSong.audioUrl);
    setSong(nextSong);
    try {
      await audio.play();
    } catch {
      return; // trình duyệt chặn tự phát: người dùng bấm nút phát là được
    }
    recentIds.current = [nextSong.id, ...recentIds.current.filter((id) => id !== nextSong.id)].slice(0, 30);
    songApi.play(nextSong.id).catch(() => {}); // E4: lỗi cũng không được làm dừng nhạc
  }

  function togglePlay() {
    const audio = audioRef.current;
    if (audio.paused) audio.play(); else audio.pause();
  }

  function seek(seconds) {
    audioRef.current.currentTime = seconds;  // tua: không gọi lại E4
  }

  useEffect(() => {
    const audio = audioRef.current;
    const onTime = () => setTime(audio.currentTime);
    const onPlay = () => setPlaying(true);
    const onPause = () => setPlaying(false);
    const onEnded = async () => {
      // Hết bài: xin 1 bài gợi ý (E9), không lấy lại các bài vừa phát
      try {
        const next = await songApi.nextSongs(song.id, 1, recentIds.current);
        if (next.length > 0) playSong(next[0]);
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
  }, [song]);

  return (
    <PlayerContext.Provider value={{ song, playing, time, playSong, togglePlay, seek }}>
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
| `new Audio()` | 1 trình phát âm thanh của trình duyệt, không hiện gì trên màn hình. Nút bấm, thanh thời gian do bạn tự vẽ |
| `audio.src = mediaUrl(...)` | Trình duyệt tự xin file từng đoạn (mục A12): vừa tải vừa phát, tua được |
| `await audio.play()` | Trình duyệt chỉ cho phát khi người dùng đã bấm vào trang ít nhất 1 lần. Lần đầu phải do người dùng bấm |
| `songApi.play(...)` sau khi phát được | Gọi E4 đúng 1 lần mỗi khi 1 bài bắt đầu phát. Không gọi lúc tạm dừng, lúc tua |
| `timeupdate` | Trình duyệt báo vị trí đang phát khoảng 4 lần mỗi giây. Dùng cho thanh thời gian và lời bài hát (W6.4) |
| `ended` | Hết bài thì tự xin bài tiếp theo bằng E9, gửi kèm 30 bài vừa phát |

Thanh thời gian: `<input type="range" min={0} max={song.durationSeconds} value={time} onChange={(e) => seek(Number(e.target.value))} />`, hai bên là `formatDuration(time)` và `formatDuration(song.durationSeconds)`.

Khi chuyển sang bài mới, màn "Đang phát" phải đổi cùng lúc: nhạc, ảnh bìa hoặc canvas (W6.6), lời (W6.4). Cập nhật mục "Nghe gần đây" (E7) thì gọi lại sau khoảng 1 giây.

Nút "Thêm vào playlist" trên màn "Đang phát" và trên mỗi bài: `docs/playlist.md` mục 11.9.

#### W6.4. Lời bài hát chạy theo nhạc: `src/player/LyricsView.jsx`

```jsx
import { useEffect, useRef, useState } from "react";
import { songApi } from "../api/songApi";
import { usePlayer } from "./PlayerContext";

// Dòng đang hát = dòng cuối cùng có timeMs <= vị trí đang phát
function activeLineIndex(lines, timeMs) {
  let index = -1;
  for (let i = 0; i < lines.length; i++) {
    if (lines[i].timeMs <= timeMs) index = i;
    else break;
  }
  return index;
}

export default function LyricsView() {
  const { song, time, seek } = usePlayer();
  const [lyrics, setLyrics] = useState(null);
  const activeRef = useRef(null);

  useEffect(() => {
    setLyrics(null);
    if (song) songApi.lyrics(song.id).then(setLyrics).catch(() => setLyrics(null));
  }, [song?.id]);

  const active = lyrics?.synced ? activeLineIndex(lyrics.lines, time * 1000) : -1;

  // Tự cuộn dòng đang hát vào giữa khung
  useEffect(() => {
    activeRef.current?.scrollIntoView({ block: "center", behavior: "smooth" });
  }, [active]);

  if (!lyrics) return null;
  if (lyrics.lines.length === 0) return <p>Chưa có lời bài hát</p>;

  return (
    <div className="lyrics">
      {lyrics.lines.map((line, i) => (
        <p
          key={i}
          ref={i === active ? activeRef : null}
          className={i === active ? "active" : ""}
          onClick={() => lyrics.synced && seek(line.timeMs / 1000)}
        >
          {line.text || "♪"}
        </p>
      ))}
    </div>
  );
}
```

- `time` tính bằng giây, `timeMs` tính bằng mili giây: phải nhân 1000 trước khi so.
- Lời thường (`synced: false`): hiện cả bài, không tô dòng nào.
- Dòng có chữ rỗng là đoạn nhạc không lời: hiện ký hiệu nốt nhạc hoặc khoảng trống.
- `{line.text}` để React tự hiện thành chữ. Không dùng `dangerouslySetInnerHTML` (lời do nghệ sĩ gõ, có thể chứa mã độc).
- Bấm vào 1 dòng thì tua tới dòng đó (chỉ với lời có mốc).

#### W6.5. Chi tiết bài và trang nghệ sĩ

- Trang `/songs/:songId`: gọi E3. Lỗi `Song does not exist` thì hiện "Bài hát không còn khả dụng" và nút về trang chủ.
- Dưới bài, mục "Thêm từ nghệ sĩ này": gọi E10. Nếu `result[0].artistId !== song.artistId` thì đổi tiêu đề thành "Có thể bạn cũng thích" (E10 đang dùng dự phòng).
- Trang `/artists/:artistId`: gọi E5. Phần đầu là ảnh đại diện (`mediaUrl(avatarUrl)`), nghệ danh, giới thiệu (`bio`, có thể `null`). Phần dưới là `songs` có "Tải thêm" như W6.1, đổi `songApi.list` thành `songApi.artistPage(artistId, page)` và đọc `data.songs.content`.
- Bài có cả bài người này góp giọng: hiện thêm nhãn "Góp giọng" khi `song.artistId !== artistId`.

#### W6.6. Canvas: hiển thị và tải lên

**Hiển thị** ở màn "Đang phát":

```jsx
{song.canvasUrl ? (
  <video key={song.canvasUrl} src={mediaUrl(song.canvasUrl)} autoPlay muted loop playsInline className="canvas" />
) : (
  <img src={mediaUrl(song.coverUrl) ?? "/default-cover.png"} alt="" className="cover" />
)}
```

| Thuộc tính | Vì sao |
|---|---|
| `muted` | Trình duyệt chỉ cho video tự chạy khi tắt tiếng. Tiếng đã có ở trình phát nhạc |
| `autoPlay`, `loop` | Tự chạy, chạy lặp lại |
| `playsInline` | Trên iPhone, không tự bật toàn màn hình |
| `key={song.canvasUrl}` | Đổi bài thì React tạo lại thẻ video mới, tránh hiện nhầm video bài cũ |

**Tải lên** (trang sửa bài của nghệ sĩ). Kiểm tra trước khi gửi để đỡ phải tải 50MB lên rồi mới biết sai:

```js
// Đọc độ dài video ngay trên trình duyệt, chưa cần gửi lên
function getVideoSeconds(file) {
  return new Promise((resolve, reject) => {
    const url = URL.createObjectURL(file);
    const video = document.createElement("video");
    video.preload = "metadata";
    video.onloadedmetadata = () => { URL.revokeObjectURL(url); resolve(video.duration); };
    video.onerror = () => { URL.revokeObjectURL(url); reject(new Error("Không đọc được video")); };
    video.src = url;
  });
}

async function onPickCanvas(e) {
  const file = e.target.files[0];
  if (!file) return;
  if (file.type !== "video/mp4") return setError("Chỉ nhận video MP4");
  if (file.size > 50 * 1024 * 1024) return setError("Video tối đa 50MB");
  const seconds = Math.round((await getVideoSeconds(file)) * 10) / 10; // làm tròn như server
  if (seconds < 7 || seconds > 10) return setError(`Video canvas phải dài 7 đến 10 giây (video của bạn: ${seconds} giây)`);
  try {
    const updated = await artistSongApi.updateCanvas(songId, file, (p) => setProgress(p.total ? Math.round((p.loaded * 100) / p.total) : 0));
    setSong(updated);
  } catch (err) {
    setError(getErrorMessage(err));
  }
}

// <input type="file" accept="video/mp4" onChange={onPickCanvas} />
```

- Nút "Gỡ canvas" (E22) chỉ hiện khi `song.canvasUrl !== null`.
- Bài đang `REJECTED` đổi canvas xong sẽ về `PENDING`: hiện "Bài đã được gửi duyệt lại".

#### W6.7. Soạn lời bài hát (nghệ sĩ)

- Mở trang: gọi E23, điền `content` vào ô soạn (`<textarea>`). Chưa có lời thì `content` là `""`.
- Dưới ô soạn hiện hướng dẫn: "Mỗi dòng 1 câu. Muốn lời chạy theo nhạc, thêm mốc thời gian ở đầu mọi dòng, ví dụ `[00:12.50] Câu hát`".
- Hiện bộ đếm ký tự (tối đa 10.000) và số dòng (tối đa 300).
- Bấm "Lưu": gọi E24 với `{ content }`. Thành công thì điền lại ô soạn bằng `content` trả về (bản đã chuẩn hóa).
- Lỗi dạng `Line N: ...`: lấy số dòng rồi bôi đỏ dòng đó.

```js
const match = getRawMessage(error).match(/^Line (\d+):/);
if (match) setErrorLine(Number(match[1]));   // dòng thứ N, tính từ 1, có tính cả dòng trống
setError(getErrorMessage(error));
```

- Nút "Xóa lời" (E25) chỉ hiện khi bài đang có lời (`lines.length > 0`). Hỏi xác nhận trước khi xóa.
- Mẹo cho nghệ sĩ: phát bài ở 1 tab, xem `formatDuration` lúc mỗi câu bắt đầu để ghi mốc. Hoặc dùng các trang soạn lời LRC miễn phí trên mạng rồi dán vào.

#### W6.8. Đăng bài (nghệ sĩ)

Các ô nhập:

| Ô | Kiểu | Kiểm tra trước khi gửi |
|---|---|---|
| Tên bài | `<input>` | Không trống, tối đa 150 ký tự |
| Thể loại | `<select>` lấy từ E6 | Bắt buộc chọn. Ghi chú: "Không đổi được sau khi đăng" |
| File nhạc | `<input type="file" accept=".mp3,.wav">` | Tên file kết thúc bằng `.mp3` (tối đa 20MB) hoặc `.wav` (tối đa 100MB). Ghi chú: "Không đổi được sau khi đăng" |
| Ảnh bìa | `<input type="file" accept="image/jpeg,image/png,image/webp">` | Không bắt buộc. `file.type` là 1 trong 3 loại, tối đa 2MB |
| Người góp giọng | Ô gõ tên, gợi ý từ E14 | Tối đa 5 người |
| Giờ phát hành | 2 lựa chọn: "Ngay khi được duyệt" hoặc "Hẹn giờ" (`<input type="datetime-local">`) | Hẹn giờ thì phải ở tương lai |

```js
import { artistSongApi } from "../../api/songApi";
import { getErrorMessage } from "../../api/errors";
import { toServerDateTime } from "../../utils/media";

const MB = 1024 * 1024;

function checkAudio(file) {
  if (!file) return "Vui lòng chọn file nhạc";
  const name = file.name.toLowerCase();
  if (name.endsWith(".mp3")) return file.size > 20 * MB ? "File MP3 tối đa 20MB" : null;
  if (name.endsWith(".wav")) return file.size > 100 * MB ? "File WAV tối đa 100MB" : null;
  return "Chỉ nhận file nhạc MP3 hoặc WAV";
}

async function onSubmit() {
  const audioError = checkAudio(audioFile);
  if (audioError) return setError(audioError);
  if (releaseInput && new Date(releaseInput) <= new Date()) return setError("Giờ phát hành phải ở tương lai");

  const form = new FormData();
  form.append("title", title.trim());
  form.append("genreId", String(genreId));
  form.append("audio", audioFile);
  if (coverFile) form.append("cover", coverFile);
  featured.forEach((artist) => form.append("featuredArtistIds", String(artist.id))); // lặp key, mỗi lần 1 id
  if (releaseInput) form.append("releaseAt", toServerDateTime(releaseInput));

  setSending(true);
  try {
    const song = await artistSongApi.upload(form, (p) => setProgress(p.total ? Math.round((p.loaded * 100) / p.total) : 0));
    navigate(`/artist/songs/${song.id}`); // sang trang sửa bài để thêm canvas, lời
  } catch (e) {
    setError(getErrorMessage(e));
  } finally {
    setSending(false);
  }
}
```

- Server xét đuôi tên file nhạc (`.mp3`, `.wav`), không xét `file.type`. Nên kiểm tra bằng `file.name` như trên.
- Ô người góp giọng: gõ, chờ 300ms, gọi E14, hiện danh sách `artistName`, bấm chọn thì thêm `{ id, artistName }` vào mảng `featured`. Đủ 5 người thì khóa ô.
- Trong lúc tải lên: hiện thanh tiến trình theo `progress` (0 → 100), khóa nút "Đăng", cảnh báo nếu người dùng định đóng tab.
- Thành công: bài ở trạng thái "Chờ duyệt". Chuyển sang trang sửa bài để thêm canvas, lời.

#### W6.9. Bài hát của tôi (nghệ sĩ)

Gọi E13, mỗi bài hiện ảnh bìa, tên, nhãn trạng thái (`songStatusLabel` ở W4), lượt nghe, giờ phát hành (`formatDateTime`).

Nút nào hiện ở trạng thái nào (theo luật ở mục 8.3):

| Trạng thái | Sửa tên, góp giọng | Đổi ảnh bìa | Canvas | Lời | Đổi lịch | Ẩn | Hiện | Xóa |
|---|---|---|---|---|---|---|---|---|
| `PENDING` | Có | Có | Có | Có | Có | | | Có |
| `APPROVED`, `released: false` (đã lên lịch) | Có | Có | Có | Có | Có | Có | | Có |
| `APPROVED`, `released: true` (đã phát hành) | Có | Có | Có | Có | | Có | | Có |
| `REJECTED` | Có | Có | Có | Có | Có | | | Có |
| `HIDDEN` | Có | Có | Có | Có | | | Có | Có |

- Cột "Canvas" gồm đổi và gỡ canvas. Cột "Lời" gồm thêm, sửa, xóa lời.
- `HIDDEN` mà chưa tới giờ phát hành thì server vẫn cho đổi lịch, nhưng hiếm gặp: ẩn nút cho đơn giản.
- `REJECTED`: hiện rõ lý do (`rejectReason`) và câu "Sửa tên, ảnh bìa hoặc canvas để gửi duyệt lại".

```js
const canHide = (s) => s.status === "APPROVED";
const canShow = (s) => s.status === "HIDDEN";
const canChangeRelease = (s) => s.status === "PENDING" || s.status === "REJECTED" || (s.status === "APPROVED" && !s.released);
```

#### W6.10. Sửa bài (nghệ sĩ)

| Phần | API | Lưu ý |
|---|---|---|
| Tên và người góp giọng | E15 | Luôn gửi đủ danh sách góp giọng hiện tại, kể cả khi chỉ sửa tên. Quên là mất hết |
| Ảnh bìa | E16 | Key form-data là `cover`. Kiểm tra loại và dung lượng như W6.8 |
| Lịch phát hành | E17 | Gửi `{ releaseAt: toServerDateTime(value) }`, hoặc `{ releaseAt: null }` để "phát hành ngay khi được duyệt" (bài đã duyệt mà gửi `null` thì phát hành ngay bây giờ) |
| Ẩn, hiện | E18, E19 | Không cần hỏi xác nhận |
| Canvas | E21, E22 | W6.6 |
| Lời | E23 → E25 | W6.7 |
| Xóa bài | E20 | Hộp xác nhận: "Xóa vĩnh viễn, không khôi phục được. Bài biến mất khỏi mọi playlist." |

- Thể loại và file nhạc hiện ở dạng chỉ đọc (không có API đổi).
- Mỗi API sửa thành công đều trả bài mới nhất (`SongManageResponse`): dùng luôn kết quả đó để cập nhật màn hình, không cần gọi lại E13.
- Bài `REJECTED` sửa tên / góp giọng / ảnh bìa / canvas xong thì thành `PENDING`: hiện "Bài đã được gửi duyệt lại".
- Gặp 409: tải lại bài rồi cho làm lại (W5.2).

#### W6.11. Duyệt bài (quản trị viên)

- Tab "Chờ duyệt": gọi E26 với `status: "PENDING"`. Tab "Tất cả": không gửi `status`. Có thể thêm tab theo từng trạng thái.
- Mỗi bài: ảnh bìa, tên, nghệ danh, thể loại, giờ hẹn phát hành (`releaseAt`, `null` thì ghi "Ngay khi duyệt"), và trình nghe thử `<audio controls src={mediaUrl(song.audioUrl)} />`.
- Nút "Duyệt" (E27): duyệt xong bỏ bài khỏi tab "Chờ duyệt".
- Nút "Từ chối" (E28): mở hộp nhập lý do (bắt buộc, tối đa 255 ký tự).
- Bài đang `APPROVED` hoặc `HIDDEN`: nút "Gỡ bài" (E29), cũng bắt nhập lý do.
- Lỗi `Only pending songs can be approved` hoặc tương tự: bài vừa được xử lý ở nơi khác, tải lại danh sách.

#### W6.12. "Dành cho bạn" và "Nghe gần đây"

- "Nghe gần đây": gọi E7 lúc mở trang chủ. Mỗi phần tử có `song` và `playedAt`. Rỗng thì ẩn cả mục. Muốn hiện "15 phút trước": lấy giờ hiện tại của máy trừ `playedAt` (đọc `playedAt` bằng `new Date(playedAt)`: chuỗi không có múi giờ nên trình duyệt hiểu là giờ của máy, đúng khi máy đặt giờ Việt Nam).
- "Dành cho bạn": backend không lưu thể loại yêu thích. Cho người dùng chọn 1 đến 10 thể loại (từ E6), lưu vào `localStorage`, rồi gọi E11 với các id đó. Chưa chọn thì ẩn mục này hoặc hiện nút "Chọn thể loại bạn thích".
- E11 có thể chậm tới khoảng 3 giây: hiện khung chờ cho riêng mục này, không bắt cả trang chờ.

---

### W7. Lỗi hay gặp khi làm web

| Triệu chứng | Nguyên nhân | Cách sửa |
|---|---|---|
| Không phát được nhạc, ảnh bìa không hiện | Quên ghép `BASE_URL`, hoặc web chạy `https` mà file là `http` | `mediaUrl(...)` (W4), W1.3 |
| Gợi ý phát tiếp lặp lại các bài vừa nghe | `excludeIds` bị axios viết thành `excludeIds[]` nên server không nhận | W3.1 |
| Đăng bài báo `Genre is required` dù đã chọn | Gõ sai key (`genre_id`, `genre`) | Key đúng là `genreId` |
| Thể loại đúng trên máy mình, sai trên máy khác | Viết cứng id thể loại (ví dụ Chill = 24) | Luôn lấy danh sách từ E6 |
| Đăng bài báo `Only MP3 or WAV files are allowed` dù file là MP3 | Tên file không có đuôi `.mp3` (ví dụ file tải về tên `audio`) | Đổi tên file, hoặc kiểm tra bằng `file.name` trước khi gửi |
| Đổi canvas báo `File is required` | Key form-data không phải `canvas` (ví dụ `video`, `file`) | `form.append("canvas", file)` |
| Đổi ảnh bìa báo `File is required` | Key không phải `cover` | `form.append("cover", file)` |
| Gửi form báo 415 hoặc server không đọc được form | Tự đặt `Content-Type` cho `FormData` | Bỏ dòng đó, để axios tự đặt |
| Bài hẹn giờ phát hành lệch 7 tiếng | Dùng `toISOString()` | `toServerDateTime` (W4) |
| Sửa bài xong mất hết người góp giọng | Không gửi `featuredArtistIds` | Luôn gửi đủ danh sách hiện tại |
| Lượt nghe tăng mỗi lần bấm tạm dừng / phát tiếp | Gọi E4 trong sự kiện `play` của thẻ audio | Chỉ gọi khi bắt đầu 1 bài mới (W6.3) |
| Video canvas không tự chạy | Thiếu `muted` | Thêm `muted autoPlay loop playsInline` |
| Lời bài hát không tô đúng dòng | So giây với mili giây | `time * 1000` (W6.4) |
| Lưu lời báo 415 hoặc `Invalid request data` | Gửi lời bằng `FormData` | Gửi JSON `{ "content": "..." }` (W3.2 đã làm sẵn) |
| Lời bài hát hiện ra cả thẻ HTML lạ, hoặc chạy mã lạ | Dùng `dangerouslySetInnerHTML` / `innerHTML` | Để React tự hiện chữ (W6.4) |
| Hiện "lỗi" khi bài chưa có lời | Coi `lines: []` là lỗi | Bài chưa có lời vẫn trả 200 |
| Đăng file lớn bị ngắt giữa chừng | Timeout 20 giây của `client.js` | `timeout: 0` cho request tải file (W3.2) |
| Bấm "Tải thêm" lấy trùng bài đã có | Bài mới vừa được phát hành chen lên đầu danh sách | Bỏ bài trùng `id` khi gộp, hoặc tải lại từ trang đầu |

---

### W8. Checklist trước khi bàn giao web

- [ ] Mọi đường dẫn file đều đi qua `mediaUrl()`; `coverUrl`, `canvasUrl`, `avatarUrl` là `null` thì có ảnh mặc định.
- [ ] `client.js` đã có `paramsSerializer: { indexes: null }`.
- [ ] Trình phát nằm ngoài `<Routes>`: chuyển trang không tắt nhạc.
- [ ] E4 chỉ được gọi 1 lần mỗi khi bắt đầu 1 bài, lỗi của E4 không làm dừng nhạc.
- [ ] Hết bài thì tự phát bài gợi ý, có gửi `excludeIds`.
- [ ] Lời có mốc chạy theo nhạc, bấm vào dòng thì tua được; bài chưa có lời hiện "Chưa có lời bài hát".
- [ ] Canvas chạy lặp, tắt tiếng; không có canvas thì hiện ảnh bìa.
- [ ] Danh sách dài có "Tải thêm"; tìm kiếm có debounce.
- [ ] Form đăng bài kiểm tra trước: đuôi và dung lượng file nhạc, ảnh, thể loại, giờ phát hành ở tương lai, tối đa 5 người góp giọng.
- [ ] Đăng bài và đổi canvas có thanh tiến trình.
- [ ] `releaseAt` gửi đúng dạng `2026-12-24T20:00:00`, không dùng `toISOString()`.
- [ ] Trang "Bài hát của tôi" hiện đúng nhãn và đúng nút theo bảng W6.9.
- [ ] Sửa bài luôn gửi đủ danh sách góp giọng.
- [ ] Xóa bài và xóa lời có hộp xác nhận.
- [ ] Mọi message lỗi hiện bằng tiếng Việt, kể cả message có số (`Line N`, `current: Xs`).
- [ ] Chạy thật trên Vercel: phát được nhạc, tua được, đăng được bài.

---

## PHẦN M — HƯỚNG DẪN CHO BẠN LÀM MOBILE APP (REACT NATIVE)

Phần này viết cho bạn làm app điện thoại bằng React Native, theo kiểu **Expo**. Phần này nối tiếp Phần M của `docs/user.md`: địa chỉ server khi chạy máy ảo / điện thoại thật, cho phép gọi `http`, lưu token, file gọi API (`client.js`), `AuthContext`, xử lý lỗi đã có ở đó.

Luồng màn hình và cách xử lý từng lỗi giống hệt web: đọc W6 và bảng dịch W5.3. Phần M chỉ nói những chỗ mobile khác web.

### M1. Mobile khác web ở đâu (với module Song)?

| Việc | Web (Phần W) | Mobile |
|---|---|---|
| Phát nhạc | Thẻ `Audio` có sẵn của trình duyệt | Thư viện `expo-audio` (M4) |
| Nghe khi tắt màn hình, khi chuyển sang app khác | Không cần lo | Phải khai báo cho phép phát nền và build lại app (M2.2) |
| Điều khiển ở màn hình khóa | Không có | `setActiveForLockScreen` của `expo-audio` (M4) |
| Video canvas | Thẻ `<video>` | Thư viện `expo-video` (M5) |
| Chọn file nhạc | `<input type="file">` | `expo-document-picker` (M8) |
| Chọn video canvas | `<input type="file">` | `expo-image-picker`, có sẵn độ dài video (M5) |
| Tham số query | axios tự ghép | `fetch` không tự ghép: dùng hàm `withQuery` (M2.3) |
| Thanh tiến trình khi tải file lên | `onUploadProgress` của axios | `fetch` không báo tiến trình: dùng `XMLHttpRequest` (M2.3) |
| Danh sách dài | Nút "Tải thêm" | `FlatList` tự tải khi cuộn gần cuối (M7) |

---

### M2. Chuẩn bị

#### M2.1. Thư viện

| Thư viện | Để làm gì | Cài bằng |
|---|---|---|
| `expo-audio` | Phát nhạc, phát nền, màn hình khóa | `npx expo install expo-audio` |
| `expo-video` | Phát video canvas | `npx expo install expo-video` |
| `expo-document-picker` | Chọn file nhạc trong máy | `npx expo install expo-document-picker` |
| `expo-image-picker`, `expo-image-manipulator` | Chọn ảnh bìa, chọn video canvas | Đã cài ở `docs/user.md` M8 |

#### M2.2. Cho phép nghe nhạc khi app chạy nền

Thêm vào `app.json` (gộp vào mảng `plugins` sẵn có, đừng xóa gì):

```json
{
  "expo": {
    "plugins": [
      ["expo-audio", { "enableBackgroundPlayback": true }]
    ]
  }
}
```

- Đây là cấu hình phần native: sửa xong phải build lại app (giống `docs/user.md` M3). Chạy bằng Expo Go thì phát nhạc vẫn được, nhưng đừng dựa vào Expo Go để thử nghe nền.
- Trên Android, muốn nghe nền lâu thì phải bật điều khiển ở màn hình khóa (`setActiveForLockScreen`, M4). Thiếu bước này, hệ điều hành có thể tắt nhạc sau 1 lúc.

#### M2.3. Thêm 2 hàm vào `src/api/client.js`

Dùng lại `src/api/client.js` ở `docs/user.md` M5.1, thêm vào **cuối file** (cùng file, để dùng được `unauthorizedHandler` có sẵn):

```js
// Ghép tham số query. Mảng thì lặp tên: excludeIds=12&excludeIds=15. Bỏ qua giá trị null / undefined
export function withQuery(path, params = {}) {
  const parts = [];
  for (const [key, value] of Object.entries(params)) {
    if (value === undefined || value === null) continue;
    const values = Array.isArray(value) ? value : [value];
    for (const v of values) parts.push(`${encodeURIComponent(key)}=${encodeURIComponent(v)}`);
  }
  return parts.length > 0 ? `${path}?${parts.join("&")}` : path;
}

// Gửi FormData có báo tiến trình (0 → 100). fetch không làm được việc này
export function uploadForm(method, path, form, onProgress) {
  return new Promise((resolve, reject) => {
    const xhr = new XMLHttpRequest();
    xhr.open(method, BASE_URL + path);
    const token = tokenStore.get();
    if (token) xhr.setRequestHeader("Authorization", `Bearer ${token}`);
    xhr.upload.onprogress = (e) => {
      if (e.lengthComputable) onProgress?.(Math.round((e.loaded * 100) / e.total));
    };
    xhr.onload = async () => {
      let data = null;
      try {
        data = xhr.responseText ? JSON.parse(xhr.responseText) : null;
      } catch {
        data = null;
      }
      if (xhr.status >= 200 && xhr.status < 300) return resolve(data);
      const message = data?.message ?? "";
      if (xhr.status === 401) {
        await tokenStore.clear();
        unauthorizedHandler?.(message);
      }
      reject(new ApiError(xhr.status, message, xhr.getResponseHeader("Retry-After")));
    };
    xhr.onerror = () => reject(new ApiError(0, "NETWORK"));
    xhr.send(form); // KHÔNG tự đặt Content-Type
  });
}
```

| Hàm | Giải thích |
|---|---|
| `withQuery("/api/songs", { page: 0, size: 20 })` | Ra `/api/songs?page=0&size=20`. `encodeURIComponent` mã hóa chữ có dấu, dấu cách trong từ khóa tìm kiếm |
| `uploadForm(...)` | Giống `request` ở `docs/user.md` M5.1 (cùng kiểu lỗi `ApiError`, cùng cách xử lý 401), nhưng báo được tiến trình |
| Không có giới hạn thời gian | File nhạc lớn trên mạng 4G có thể mất vài phút |

---

### M3. File gọi API: `src/api/songApi.js`

Tên hàm giống hệt web (W3.2), để 2 bạn dễ trao đổi. Khác: dùng `request`, `withQuery`, `uploadForm`, và hàm tải file nhận `{ uri, name, type }` thay cho `File`.

```js
import { request, uploadForm, withQuery } from "./client";

// ===== Người nghe (E1 → E11) =====
export const songApi = {
  list: ({ genreId, page = 0, size = 20 } = {}) => request("GET", withQuery("/api/songs", { genreId, page, size })),   // E1
  search: (keyword, page = 0, size = 20) => request("GET", withQuery("/api/songs/search", { keyword, page, size })),  // E2
  detail: (songId) => request("GET", `/api/songs/${songId}`),                                                         // E3
  play: (songId) => request("POST", `/api/songs/${songId}/play`),                                                     // E4
  artistPage: (artistId, page = 0, size = 20) => request("GET", withQuery(`/api/songs/artists/${artistId}`, { page, size })), // E5
  genres: () => request("GET", "/api/genres"),                                                                        // E6
  history: () => request("GET", "/api/users/me/history"),                                                             // E7
  lyrics: (songId) => request("GET", `/api/songs/${songId}/lyrics`),                                                  // E8
  nextSongs: (songId, limit = 5, excludeIds = []) =>
    request("GET", withQuery(`/api/songs/${songId}/recommendations`, { limit, excludeIds })),                         // E9
  moreFromArtist: (songId, limit = 5) => request("GET", withQuery(`/api/songs/${songId}/recommendations/artist`, { limit })), // E10
  forYou: (genreIds, limit = 10) => request("GET", withQuery("/api/recommendations/genres", { genreIds, limit })),    // E11
};

// ===== Nghệ sĩ (E12 → E25) =====
export const artistSongApi = {
  upload: (form, onProgress) => uploadForm("POST", "/api/artist/songs", form, onProgress),                           // E12
  mySongs: () => request("GET", "/api/artist/songs"),                                                                  // E13
  searchArtists: (keyword) => request("GET", withQuery("/api/artist/search-artists", { keyword })),                   // E14
  update: (songId, title, featuredArtistIds) =>
    request("PUT", `/api/artist/songs/${songId}`, { body: { title, featuredArtistIds } }),                            // E15
  updateCover: (songId, image) => {                                                                                    // E16
    const form = new FormData();
    form.append("cover", image); // image = { uri, name, type }
    return uploadForm("PUT", `/api/artist/songs/${songId}/cover`, form);
  },
  updateRelease: (songId, releaseAt) => request("PUT", `/api/artist/songs/${songId}/release`, { body: { releaseAt } }), // E17
  hide: (songId) => request("PUT", `/api/artist/songs/${songId}/hide`),                                               // E18
  show: (songId) => request("PUT", `/api/artist/songs/${songId}/show`),                                               // E19
  remove: (songId) => request("DELETE", `/api/artist/songs/${songId}`),                                               // E20
  updateCanvas: (songId, video, onProgress) => {                                                                       // E21
    const form = new FormData();
    form.append("canvas", video); // video = { uri, name, type: "video/mp4" }
    return uploadForm("PUT", `/api/artist/songs/${songId}/canvas`, form, onProgress);
  },
  removeCanvas: (songId) => request("DELETE", `/api/artist/songs/${songId}/canvas`),                                  // E22
  myLyrics: (songId) => request("GET", `/api/artist/songs/${songId}/lyrics`),                                         // E23
  saveLyrics: (songId, content) => request("PUT", `/api/artist/songs/${songId}/lyrics`, { body: { content } }),      // E24
  deleteLyrics: (songId) => request("DELETE", `/api/artist/songs/${songId}/lyrics`),                                  // E25
};

// ===== Quản trị viên (E26 → E29) =====
export const adminSongApi = {
  list: ({ status, page = 0, size = 20 } = {}) => request("GET", withQuery("/api/admin/songs", { status, page, size })), // E26
  approve: (songId) => request("PUT", `/api/admin/songs/${songId}/approve`),                                          // E27
  reject: (songId, reason) => request("PUT", `/api/admin/songs/${songId}/reject`, { body: { reason } }),             // E28
  removeApproved: (songId, reason) => request("PUT", `/api/admin/songs/${songId}/remove`, { body: { reason } }),     // E29
};
```

Xử lý lỗi: dùng `getErrorMessage` ở `docs/user.md` M6, thêm bảng dịch của module Song giống W5.1: chép `src/api/viSong.js` của web sang, gộp `VI_SONG` vào object `VI`, và thử `VI_PATTERNS` trước khi trả message gốc.

Các hàm tiện ích `mediaUrl`, `formatDuration`, `formatDateTime`, `songStatusLabel` ở W4 dùng được nguyên trên mobile (đổi `import { BASE_URL }` cho đúng file `client.js` của app).

---

### M4. Trình phát nhạc: `src/player/PlayerContext.js`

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
  const recentIds = useRef([]);

  // Cho phép phát khi điện thoại để chế độ im lặng, và khi app chạy nền
  useEffect(() => {
    setAudioModeAsync({ playsInSilentMode: true, shouldPlayInBackground: true, interruptionMode: "doNotMix" });
  }, []);

  async function playSong(nextSong) {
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
    songApi.play(nextSong.id).catch(() => {}); // E4: lỗi cũng không được làm dừng nhạc
  }

  // Hết bài: xin bài gợi ý (E9) rồi phát tiếp
  useEffect(() => {
    if (!status.didJustFinish || !song) return;
    songApi.nextSongs(song.id, 1, recentIds.current)
      .then((next) => { if (next.length > 0) playSong(next[0]); })
      .catch(() => {});
  }, [status.didJustFinish]);

  const value = {
    song,
    playing: status.playing,
    time: status.currentTime,                    // giây
    togglePlay: () => (status.playing ? player.pause() : player.play()),
    seek: (seconds) => player.seekTo(seconds),   // tua: không gọi lại E4
    playSong,
  };
  return <PlayerContext.Provider value={value}>{children}</PlayerContext.Provider>;
}

export function usePlayer() {
  return useContext(PlayerContext);
}
```

| Chỗ | Giải thích |
|---|---|
| `useAudioPlayer(null)` | Tạo 1 trình phát, tự dọn khi tắt app. Đặt ở `PlayerProvider` bọc ngoài cả app (giống `AuthProvider`), để chuyển màn hình không tắt nhạc |
| `player.replace({ uri })` | Đổi sang bài mới. Thư viện tự xin file từng đoạn, tua được |
| `useAudioPlayerStatus(player)` | Trạng thái trình phát, tự cập nhật khoảng 2 lần mỗi giây. `currentTime`, `duration` tính bằng giây |
| `didJustFinish` | Bằng `true` đúng lúc vừa hết bài |
| `playsInSilentMode` | iPhone gạt sang chế độ im lặng vẫn nghe được nhạc |
| `setActiveForLockScreen` | Hiện tên bài, nghệ sĩ, ảnh bìa và nút điều khiển ở màn hình khóa |

Bọc app (trong `App.js` của `docs/user.md` M7.2):

```jsx
<AuthProvider>
  <PlayerProvider>
    <NavigationContainer>
      <RootNavigator />
    </NavigationContainer>
  </PlayerProvider>
</AuthProvider>
```

- Đăng xuất thì dừng nhạc và tắt màn hình khóa: gọi `player.pause()` và `player.setActiveForLockScreen(false)`.
- Thanh thời gian: thư viện thanh kéo (ví dụ `@react-native-community/slider`), `value={time}`, `maximumValue={song.durationSeconds}`, kéo xong gọi `seek`.

---

### M5. Video canvas: hiển thị và tải lên

**Hiển thị** ở màn "Đang phát":

```jsx
import { Image } from "react-native";
import { useVideoPlayer, VideoView } from "expo-video";
import { mediaUrl } from "../utils/media";

function CanvasVideo({ uri }) {
  const player = useVideoPlayer(uri, (p) => {
    p.loop = true;   // chạy lặp lại
    p.muted = true;  // tắt tiếng: tiếng đã có ở trình phát nhạc
    p.play();
  });
  return <VideoView player={player} style={{ width: "100%", height: "100%" }} contentFit="cover" nativeControls={false} />;
}

// Trong màn "Đang phát":
{song.canvasUrl ? (
  <CanvasVideo key={song.canvasUrl} uri={mediaUrl(song.canvasUrl)} />
) : (
  <Image source={song.coverUrl ? { uri: mediaUrl(song.coverUrl) } : require("../../assets/default-cover.png")}
         style={{ width: "100%", aspectRatio: 1 }} />
)}
```

- `key={song.canvasUrl}`: đổi bài thì tạo lại trình phát video mới, tránh hiện nhầm video bài cũ.
- `nativeControls={false}`: không hiện nút điều khiển của video.

**Tải lên** (trang sửa bài của nghệ sĩ). Chọn video bằng `expo-image-picker` vì thư viện này cho biết sẵn độ dài video:

```js
import * as ImagePicker from "expo-image-picker";

async function pickAndUploadCanvas(songId) {
  const picked = await ImagePicker.launchImageLibraryAsync({ mediaTypes: ["videos"] });
  if (picked.canceled) return;
  const video = picked.assets[0];

  if (video.mimeType !== "video/mp4") {
    return setError("Chỉ nhận video MP4. Video quay bằng iPhone thường là .mov, hãy đổi sang MP4 trước");
  }
  if (video.fileSize && video.fileSize > 50 * 1024 * 1024) return setError("Video tối đa 50MB");
  const seconds = Math.round((video.duration ?? 0) / 100) / 10; // duration tính bằng mili giây, làm tròn như server
  if (seconds < 7 || seconds > 10) {
    return setError(`Video canvas phải dài 7 đến 10 giây (video của bạn: ${seconds} giây)`);
  }

  try {
    const updated = await artistSongApi.updateCanvas(
      songId,
      { uri: video.uri, name: "canvas.mp4", type: "video/mp4" },
      setProgress,
    );
    setSong(updated);
  } catch (e) {
    setError(getErrorMessage(e));
  }
}
```

| Chỗ | Giải thích |
|---|---|
| `mediaTypes: ["videos"]` | Chỉ cho chọn video |
| `video.duration` | Độ dài video tính bằng mili giây (có thể `null` ở vài máy: khi đó server vẫn kiểm tra lại) |
| `video.mimeType` | Loại video. Server chỉ nhận đúng `video/mp4` |
| `{ uri, name, type }` | Cách React Native gửi file trong `FormData` (giống ảnh đại diện ở `docs/user.md` M8). `type` phải đúng `"video/mp4"` |

Video quay bằng điện thoại thường dài hơn 10 giây và nặng: nghệ sĩ nên cắt sẵn đoạn 7–10 giây, lưu MP4 rồi mới chọn.

---

### M6. Lời bài hát chạy theo nhạc

```jsx
import { useEffect, useRef, useState } from "react";
import { FlatList, Pressable, Text } from "react-native";
import { songApi } from "../api/songApi";
import { usePlayer } from "./PlayerContext";

function activeLineIndex(lines, timeMs) {
  let index = -1;
  for (let i = 0; i < lines.length; i++) {
    if (lines[i].timeMs <= timeMs) index = i;
    else break;
  }
  return index;
}

export default function LyricsView() {
  const { song, time, seek } = usePlayer();
  const [lyrics, setLyrics] = useState(null);
  const listRef = useRef(null);

  useEffect(() => {
    setLyrics(null);
    if (song) songApi.lyrics(song.id).then(setLyrics).catch(() => setLyrics(null));
  }, [song?.id]);

  const active = lyrics?.synced ? activeLineIndex(lyrics.lines, time * 1000) : -1;

  // Cuộn dòng đang hát vào giữa màn hình
  useEffect(() => {
    if (active >= 0) listRef.current?.scrollToIndex({ index: active, viewPosition: 0.5, animated: true });
  }, [active]);

  if (!lyrics) return null;
  if (lyrics.lines.length === 0) return <Text>Chưa có lời bài hát</Text>;

  return (
    <FlatList
      ref={listRef}
      data={lyrics.lines}
      keyExtractor={(_, i) => String(i)}
      onScrollToIndexFailed={() => {}}
      renderItem={({ item, index }) => (
        <Pressable onPress={() => lyrics.synced && seek(item.timeMs / 1000)}>
          <Text style={{ fontSize: 18, paddingVertical: 6, opacity: index === active || !lyrics.synced ? 1 : 0.4 }}>
            {item.text || "♪"}
          </Text>
        </Pressable>
      )}
    />
  );
}
```

- `time` từ trình phát tính bằng giây, `timeMs` của lời tính bằng mili giây: nhân 1000 trước khi so.
- `onScrollToIndexFailed`: bắt buộc có khi dùng `scrollToIndex` với danh sách chưa vẽ hết, không có thì app báo lỗi.
- `<Text>` hiện chữ thường, an toàn với nội dung do nghệ sĩ gõ.

---

### M7. Danh sách dài: tự tải khi cuộn gần cuối

```jsx
import { useEffect, useState } from "react";
import { ActivityIndicator, FlatList, RefreshControl } from "react-native";
import { songApi } from "../api/songApi";

function SongListScreen({ genreId }) {
  const [songs, setSongs] = useState([]);
  const [page, setPage] = useState(0);
  const [hasMore, setHasMore] = useState(true);
  const [loading, setLoading] = useState(false);

  async function loadPage(nextPage) {
    if (loading) return;
    setLoading(true);
    try {
      const data = await songApi.list({ genreId, page: nextPage, size: 20 });
      setSongs((old) => {
        const merged = nextPage === 0 ? data.content : [...old, ...data.content];
        return merged.filter((s, i) => merged.findIndex((x) => x.id === s.id) === i); // bỏ bài trùng
      });
      setPage(nextPage);
      setHasMore(nextPage < data.totalPages - 1);
    } finally {
      setLoading(false);
    }
  }

  useEffect(() => { loadPage(0); }, [genreId]);

  return (
    <FlatList
      data={songs}
      keyExtractor={(s) => String(s.id)}
      renderItem={({ item }) => <SongRow song={item} />}
      onEndReached={() => hasMore && loadPage(page + 1)}   // cuộn gần cuối thì tải trang sau
      onEndReachedThreshold={0.5}
      refreshControl={<RefreshControl refreshing={loading && page === 0} onRefresh={() => loadPage(0)} />}
      ListFooterComponent={loading && page > 0 ? <ActivityIndicator /> : null}
    />
  );
}
```

- `onEndReached` có thể bị gọi nhiều lần liên tiếp: biến `loading` chặn việc tải trùng.
- Bỏ bài trùng `id` khi gộp: trong lúc cuộn có bài mới được phát hành chen lên đầu, trang sau sẽ lặp lại 1 bài của trang trước.
- Tìm kiếm (E2): cùng cách, thêm chờ 300ms sau lần gõ cuối (giống W6.2).

---

### M8. Đăng bài: chọn file nhạc, ảnh bìa, gửi có tiến trình

```js
import * as DocumentPicker from "expo-document-picker";

const MB = 1024 * 1024;

// Chọn file nhạc trong máy
async function pickAudio() {
  const result = await DocumentPicker.getDocumentAsync({
    type: ["audio/mpeg", "audio/wav", "audio/x-wav"],
    copyToCacheDirectory: true,
  });
  if (result.canceled) return null;
  const file = result.assets[0]; // { uri, name, size, mimeType }

  const name = (file.name ?? "").toLowerCase();
  if (name.endsWith(".mp3")) {
    if (file.size > 20 * MB) throw new Error("File MP3 tối đa 20MB");
  } else if (name.endsWith(".wav")) {
    if (file.size > 100 * MB) throw new Error("File WAV tối đa 100MB");
  } else {
    throw new Error("Chỉ nhận file nhạc MP3 hoặc WAV");
  }
  return { uri: file.uri, name: file.name, type: name.endsWith(".wav") ? "audio/wav" : "audio/mpeg" };
}

async function submit() {
  const form = new FormData();
  form.append("title", title.trim());
  form.append("genreId", String(genreId));
  form.append("audio", audio);          // { uri, name, type } từ pickAudio()
  if (cover) form.append("cover", cover); // { uri, name: "cover.jpg", type: "image/jpeg" }
  featured.forEach((a) => form.append("featuredArtistIds", String(a.id)));
  if (releaseAt) form.append("releaseAt", releaseAt); // "2026-12-24T20:00:00"

  setSending(true);
  try {
    const song = await artistSongApi.upload(form, setProgress);
    navigation.replace("EditSong", { songId: song.id });
  } catch (e) {
    setError(getErrorMessage(e));
  } finally {
    setSending(false);
  }
}
```

| Chỗ | Giải thích |
|---|---|
| `name` của file nhạc | Server xét đuôi tên file (`.mp3`, `.wav`). Gửi `name` không có đuôi là bị từ chối dù file đúng là MP3 |
| `copyToCacheDirectory: true` | Chép file vào bộ nhớ tạm của app để chắc chắn đọc được khi gửi |
| Ảnh bìa | Chọn và thu nhỏ đổi sang JPG giống hệt ảnh đại diện ở `docs/user.md` M8, rồi gửi `{ uri, name: "cover.jpg", type: "image/jpeg" }` |
| `setProgress` | Nhận số 0 → 100 từ `uploadForm` (M2.3), vẽ thanh tiến trình |
| `releaseAt` | Ghép chuỗi `yyyy-MM-ddTHH:mm:ss` theo giờ Việt Nam từ ô chọn ngày giờ của app. Không dùng `toISOString()` |

Chọn giờ phát hành: React Native không có sẵn ô chọn ngày giờ, dùng thư viện `@react-native-community/datetimepicker` (`npx expo install @react-native-community/datetimepicker`). Thư viện trả về 1 `Date`; đổi sang chuỗi:

```js
const pad = (n) => String(n).padStart(2, "0");
const toServerDateTime = (d) =>
  `${d.getFullYear()}-${pad(d.getMonth() + 1)}-${pad(d.getDate())}T${pad(d.getHours())}:${pad(d.getMinutes())}:00`;
```

Hàm dùng giờ của điện thoại (giờ Việt Nam nếu điện thoại đặt múi giờ Việt Nam), không đổi sang giờ quốc tế.

---

### M9. Lỗi hay gặp khi làm mobile

| Triệu chứng | Nguyên nhân | Cách sửa |
|---|---|---|
| Không phát được nhạc, ảnh bìa không hiện | Quên ghép `BASE_URL`, hoặc bản build thật chưa cho phép `http` | `mediaUrl(...)`; `docs/user.md` M3 |
| Tắt màn hình là nhạc dừng | Chưa khai báo phát nền, hoặc chưa build lại sau khi sửa `app.json`, hoặc chưa bật màn hình khóa (Android) | M2.2, M4 |
| Điện thoại để chế độ im lặng thì không nghe được (iPhone) | Thiếu `playsInSilentMode: true` | M4 |
| Gợi ý phát tiếp lặp lại các bài vừa nghe | Không gửi `excludeIds`, hoặc tự ghép thành `excludeIds=[12,15]` | `withQuery` (M2.3) |
| Đăng bài báo `Only MP3 or WAV files are allowed` dù đúng file MP3 | `name` gửi lên không có đuôi `.mp3` | Gửi `name` của file chọn được, có đuôi |
| Đổi canvas báo `Only MP4 videos are allowed` | Video `.mov` của iPhone, hoặc `type` khai báo sai | Đổi video sang MP4, khai `type: "video/mp4"` |
| Đổi canvas báo `File is required` | Key không phải `canvas` | `form.append("canvas", ...)` |
| Thanh tiến trình đứng ở 0 | Gửi bằng `fetch` (không báo tiến trình) | `uploadForm` (M2.3) |
| Lời bài hát không tô đúng dòng | So giây với mili giây | `time * 1000` (M6) |
| App báo lỗi khi cuộn lời bài hát | Thiếu `onScrollToIndexFailed` | M6 |
| Danh sách tải trùng trang | `onEndReached` gọi nhiều lần | Chặn bằng biến `loading` (M7) |
| Giờ phát hành lệch 7 tiếng | Dùng `toISOString()` | `toServerDateTime` (M8) |

---

### M10. Checklist trước khi bàn giao app

- [ ] Phát được nhạc trên điện thoại thật dùng 4G, tua được.
- [ ] Tắt màn hình, chuyển sang app khác: nhạc vẫn phát (bản build thật, cả Android và iPhone).
- [ ] Màn hình khóa có tên bài, nghệ sĩ, ảnh bìa, nút phát / dừng.
- [ ] E4 chỉ gọi 1 lần mỗi khi bắt đầu 1 bài; lỗi của E4 không làm dừng nhạc.
- [ ] Hết bài tự phát bài gợi ý, có gửi `excludeIds`.
- [ ] Canvas chạy lặp, tắt tiếng; không có canvas thì hiện ảnh bìa.
- [ ] Lời có mốc chạy theo nhạc và tự cuộn; bài chưa có lời hiện "Chưa có lời bài hát".
- [ ] Danh sách tự tải khi cuộn, kéo xuống để làm mới.
- [ ] Đăng bài: chọn được file MP3 / WAV, kiểm tra dung lượng, có thanh tiến trình.
- [ ] Đổi canvas: kiểm tra MP4, 50MB, 7–10 giây trước khi gửi.
- [ ] `releaseAt` đúng giờ Việt Nam.
- [ ] Mọi message lỗi hiện bằng tiếng Việt (bảng W5.3).

---

## PHẦN C — ĐỌC CODE TỪNG FILE CỦA MODULE SONG

### C0. Cách đọc phần này

- Code trích là code thật trên nhánh `main`, đã bỏ comment và dòng `import`. File thật trong IntelliJ có comment tiếng Việt rất chi tiết, nên mở song song.
- `// ...` = đoạn lặp lại hoặc không quan trọng, đã lược. Các chú thích `// ①`, `// BƯỚC ...` do tài liệu thêm cho dễ theo dõi.
- Getter / setter viết tay đều theo 1 khuôn như module User (`docs/user.md` A5.2), không nhắc lại.
- Thứ tự đọc từ dưới lên: dữ liệu → truy vấn → DTO → mapper → service → controller.

| Mục | File | Nội dung |
|---|---|---|
| C1 | `SongStatus` | 5 trạng thái bài |
| C2 | `Song` | Bảng `songs` và `song_featured_artists` |
| C3 | `Genre`, `SongLyrics` | Bảng `genres`, `song_lyrics` |
| C4 | `ListeningHistory` | Collection MongoDB |
| C5 | `SongRepository` | Mọi truy vấn bài hát |
| C6 | 3 repository còn lại | |
| C7 | DTO request | Dữ liệu nhận vào |
| C8 | DTO response | Dữ liệu trả ra, Builder |
| C9 | `SongMapper` | Entity → DTO, lọc feat |
| C10 | `FileStorageService` | Phần nhạc, video |
| C11 | `SongService` | Người nghe |
| C12 | `ListeningHistoryService` | Lịch sử nghe, chạy nền |
| C13 | `ArtistSongService` | Nghệ sĩ quản lý bài |
| C14 | `AdminSongService` | Duyệt, từ chối, gỡ |
| C15 | `LyricsService` | Đọc / kiểm tra lời LRC |
| C16 | `RecommendClient` | Gọi service Python |
| C17 | `RecommendationService` | 3 kiểu gợi ý |
| C18 | `SongController`, `GenreController` | |
| C19 | `ArtistSongController` | |
| C20 | `AdminSongController` | |
| C21 | `LyricsController`, `RecommendationController`, `ListeningHistoryController` | |
| C22 | Theo dấu: đăng bài → duyệt → nghe | |
| C23 | Ví dụ luyện tập: tự thêm 1 API mới | |
| C24 | Bài tập tự kiểm tra (có đáp án) | |

---

### C1. `enums/SongStatus.java`

```java
public enum SongStatus {
    PENDING,
    APPROVED,
    REJECTED,
    HIDDEN,
    DELETED
}
```

| Giá trị | Nghĩa | Ai đưa bài vào trạng thái này |
|---|---|---|
| `PENDING` | Chờ Admin duyệt | Artist đăng bài; Artist sửa bài đang `REJECTED` |
| `APPROVED` | Đã duyệt | Admin duyệt; Artist hiện lại bài đang ẩn |
| `REJECTED` | Bị từ chối / bị gỡ | Admin từ chối bài chờ; Admin gỡ bài đã duyệt |
| `HIDDEN` | Artist tự ẩn | Artist ẩn bài đã duyệt |
| `DELETED` | Đã xóa (xóa mềm) | Artist xóa bài |

Bảng chuyển trạng thái đầy đủ: mục 8.2. **Chỉ `APPROVED`** mới có thể "đã phát hành" (mục 8.4).

---

### C2. `entity/Song.java` — bảng `songs`

```java
@Entity
@Table(
        name = "songs",
        indexes = {
                @Index(name = "idx_songs_status_release", columnList = "status, release_at"),
                @Index(name = "idx_songs_artist_status", columnList = "artist_id, status")
        }
)
public class Song {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "artist_id", nullable = false)
    private User artist;

    @ManyToMany(fetch = FetchType.LAZY)
    @JoinTable(
            name = "song_featured_artists",
            joinColumns = @JoinColumn(name = "song_id"),
            inverseJoinColumns = @JoinColumn(name = "artist_id")
    )
    private Set<User> featuredArtists = new HashSet<>();

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "genre_id")
    private Genre genre;

    @Column(nullable = false, length = 150)
    private String title;

    @Column(name = "audio_url", nullable = false, length = 255)
    private String audioUrl;

    @Column(name = "cover_url", length = 255)
    private String coverUrl;

    @Column(name = "canvas_url", length = 255)
    private String canvasUrl;

    @Column(name = "duration_seconds", nullable = false)
    private Integer durationSeconds;

    @Column(name = "play_count", nullable = false, updatable = false)
    private Long playCount = 0L;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private SongStatus status = SongStatus.PENDING;

    @Column(name = "release_at")
    private LocalDateTime releaseAt;

    @Column(name = "reject_reason", length = 255)
    private String rejectReason;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    @Version
    @Column(nullable = false)
    private long version;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }

    // ... getter, setter
}
```

| Code | Giải thích |
|---|---|
| `idx_songs_status_release` (`status, release_at`) | Chỉ mục cho câu hỏi hay gặp nhất: "bài nào `APPROVED` và đã tới giờ phát hành" (mọi danh sách của người nghe) |
| `idx_songs_artist_status` (`artist_id, status`) | Cho câu "bài của nghệ sĩ X, trừ bài đã xóa" (trang "Bài hát của tôi") |
| `artist` — `@ManyToOne` LAZY, `nullable = false` | Nghệ sĩ chính, bắt buộc có (A2.1, A3) |
| `featuredArtists` — `@ManyToMany` + `@JoinTable` | Các nghệ sĩ feat, lưu ở bảng trung gian `song_featured_artists` (A2.2) |
| `= new HashSet<>()` | Khởi tạo sẵn tập rỗng. Bài không có feat thì là tập rỗng, không phải `null` → code duyệt `for (User u : song.getFeaturedArtists())` không bị lỗi |
| `genre` — không có `nullable = false` | Bài đăng trước khi có tính năng thể loại không có thể loại. Code luôn kiểm tra `genre != null` trước khi dùng (C9, C17) |
| `title`, `length = 150` | Khớp `@Size(max = 150)` của DTO |
| `audioUrl` bắt buộc; `coverUrl`, `canvasUrl` được trống | Bài phải có nhạc; ảnh bìa và canvas là tùy chọn |
| `durationSeconds` | Do server tự đo khi đăng (A13.2), không nhận từ người dùng |
| `playCount`, `updatable = false`, `= 0L` | Bắt đầu từ 0; chỉ đổi được qua câu `incrementPlayCount` (A6) |
| `status = SongStatus.PENDING` | Bài mới luôn chờ duyệt |
| `releaseAt` | Giờ phát hành. `null` = "phát hành ngay khi được duyệt" (lúc duyệt sẽ tự gán giờ duyệt, C14) |
| `rejectReason` | Lý do Admin từ chối / gỡ. Xóa về `null` khi bài được gửi duyệt lại |
| `createdAt` (`updatable = false`), `updatedAt` | Tự điền bằng `@PrePersist` / `@PreUpdate` (A8) |
| `@Version long version` | Chống 2 người cùng sửa đè nhau (A7) |

---

### C3. `Genre` và `SongLyrics`

#### C3.1. `entity/Genre.java` — bảng `genres`

```java
@Entity
@Table(name = "genres")
public class Genre {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 50)
    private String name;

    // ... getter, setter
}
```

Bảng nhỏ, 25 dòng cố định (Pop, V-Pop, Ballad...). **Không có API** thêm / sửa / xóa thể loại: dữ liệu được thêm 1 lần bằng câu `INSERT` (mục 24.2a). `name` unique → không có 2 thể loại trùng tên.

#### C3.2. `entity/SongLyrics.java` — bảng `song_lyrics`

```java
@Entity
@Table(name = "song_lyrics")
public class SongLyrics {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "song_id", nullable = false, unique = true)
    private Song song;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String content;

    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    @PrePersist
    @PreUpdate
    protected void onSave() {
        updatedAt = LocalDateTime.now();
    }
}
```

| Code | Giải thích |
|---|---|
| Bảng riêng, không phải 1 cột trong `songs` | Lời bài hát dài (tới 10.000 ký tự). Để riêng thì mọi câu đọc danh sách bài không phải kéo theo cục chữ lớn này |
| `@OneToOne` + `unique = true` | Mỗi bài tối đa 1 bản lời (A2.3) |
| `columnDefinition = "TEXT"` | Bảo Hibernate tạo cột kiểu `TEXT` của MySQL (chứa tới ~65.000 byte), thay vì `VARCHAR(255)` mặc định |
| `content` | Lưu chữ đã chuẩn hóa (mục 15.5, C15), không phải nguyên văn người dùng gửi |
| `@PrePersist` + `@PreUpdate` trên cùng 1 method | Lưu lần đầu hay sửa đều cập nhật `updatedAt` (A8) |

---

### C4. `document/ListeningHistory.java` — collection MongoDB

```java
@Document(collection = "listening_history")
@CompoundIndex(name = "idx_user_played_at", def = "{'userId': 1, 'playedAt': -1}")
public class ListeningHistory {

    @Id
    private String id;

    private Long userId;
    private Long songId;

    @Indexed(name = "idx_played_at_ttl", expireAfter = "90d")
    private LocalDateTime playedAt;

    public ListeningHistory() {}

    public ListeningHistory(Long userId, Long songId, LocalDateTime playedAt) {
        this.userId = userId;
        this.songId = songId;
        this.playedAt = playedAt;
    }

    // ... getter, setter
}
```

| Code | Giải thích |
|---|---|
| Nằm ở package `document/`, không phải `entity/` | Quy ước của dự án: `entity` = MySQL, `document` = MongoDB |
| `@Document(collection = "listening_history")` | "Class này là 1 loại document, lưu trong collection `listening_history`" (A9) |
| `@Id private String id` | MongoDB tự sinh ObjectId; Spring đổi sang chuỗi 24 ký tự |
| `userId`, `songId` là số, không phải `User` / `Song` | Không nối thẳng được MongoDB với MySQL (A9.3) |
| `@CompoundIndex` | Chỉ mục (userId tăng, playedAt giảm) cho truy vấn "lịch sử của tôi, mới nhất trước" |
| `@Indexed(expireAfter = "90d")` | TTL: MongoDB tự xóa lượt nghe cũ hơn 90 ngày (A9.4) |
| Constructor rỗng `ListeningHistory() {}` | Spring Data cần để tạo object khi đọc từ MongoDB lên |
| Constructor 3 tham số | Cho code tạo nhanh 1 lượt nghe mới: `new ListeningHistory(userId, songId, LocalDateTime.now())` |

---

### C5. `repository/SongRepository.java` — mọi truy vấn bài hát

#### C5.1. Hai điều kiện dùng chung

```java
public interface SongRepository extends JpaRepository<Song, Long> {

    String PUBLISHED_CONDITION =
            "s.status = com.winhmm.myspotify.enums.SongStatus.APPROVED "
                    + "AND s.releaseAt <= :now "
                    + "AND s.artist.accountStatus = com.winhmm.myspotify.enums.AccountStatus.ACTIVE "
                    + "AND s.artist.role = com.winhmm.myspotify.enums.Role.ARTIST";

    String ACTIVE_FEATURED_CONDITION =
            "f.accountStatus = com.winhmm.myspotify.enums.AccountStatus.ACTIVE "
                    + "AND f.role = com.winhmm.myspotify.enums.Role.ARTIST";
```

- Biến khai báo trong interface tự động là `public static final` (hằng số), dù không ghi.
- `PUBLISHED_CONDITION` = 4 điều kiện "đã phát hành" (mục 8.4): đã duyệt, đã tới giờ, nghệ sĩ chính còn hoạt động, còn là ARTIST. Bí danh của bài phải là `s`.
- `ACTIVE_FEATURED_CONDITION`: nghệ sĩ feat còn hoạt động và còn là ARTIST. Bí danh của nghệ sĩ feat phải là `f`.

#### C5.2. Truy vấn cho người nghe

```java
    @Query("SELECT s FROM Song s WHERE " + PUBLISHED_CONDITION)
    Page<Song> findPublished(@Param("now") LocalDateTime now, Pageable pageable);

    @Query("SELECT s FROM Song s WHERE s.genre.id = :genreId AND " + PUBLISHED_CONDITION)
    Page<Song> findPublishedByGenre(@Param("genreId") Long genreId,
                                    @Param("now") LocalDateTime now,
                                    Pageable pageable);

    @Query("SELECT s FROM Song s WHERE s.id = :songId AND " + PUBLISHED_CONDITION)
    Optional<Song> findPublishedById(@Param("songId") Long songId,
                                     @Param("now") LocalDateTime now);

    @Query("SELECT s FROM Song s WHERE s.id IN :songIds AND " + PUBLISHED_CONDITION)
    List<Song> findPublishedByIds(@Param("songIds") Collection<Long> songIds,
                                  @Param("now") LocalDateTime now);
```

| Method | Dùng cho | Ghi chú |
|---|---|---|
| `findPublished` | Trang chủ, danh sách bài; bể ứng viên "bài phổ biến" của gợi ý | Có `Pageable` → phân trang + sắp xếp (A5) |
| `findPublishedByGenre` | Lọc theo thể loại; gợi ý theo thể loại | `s.genre.id` = đi từ bài sang thể loại, lấy id |
| `findPublishedById` | Chi tiết bài, ghi lượt nghe, xem lời, làm "bài gốc" của gợi ý | Bài chưa phát hành → `Optional` rỗng → `Song does not exist`. Người nghe không phân biệt được "không tồn tại" với "chưa phát hành" |
| `findPublishedByIds` | Lịch sử nghe, gợi ý từ Python | Lấy nhiều bài trong 1 câu (`IN`), thay vì gọi từng bài |

Tham số `now` do Service truyền vào (`LocalDateTime.now()`), không viết `CURRENT_TIMESTAMP` trong câu truy vấn. Lợi ích: test được bằng cách truyền 1 thời điểm giả, và giờ lấy đúng theo máy chủ Java (mục 20).

#### C5.3. Tìm kiếm và trang nghệ sĩ (có `JOIN` + `DISTINCT` + `countQuery`)

```java
    @Query(value = "SELECT DISTINCT s FROM Song s LEFT JOIN s.featuredArtists f "
            + "WHERE " + PUBLISHED_CONDITION + " AND ("
            + "LOWER(s.title) LIKE LOWER(CONCAT('%', :keyword, '%')) "
            + "OR LOWER(s.artist.artistName) LIKE LOWER(CONCAT('%', :keyword, '%')) "
            + "OR (LOWER(f.artistName) LIKE LOWER(CONCAT('%', :keyword, '%')) AND " + ACTIVE_FEATURED_CONDITION + "))",
            countQuery = "SELECT COUNT(DISTINCT s) FROM Song s LEFT JOIN s.featuredArtists f "
                    + "WHERE " + PUBLISHED_CONDITION + " AND ("
                    + "LOWER(s.title) LIKE LOWER(CONCAT('%', :keyword, '%')) "
                    + "OR LOWER(s.artist.artistName) LIKE LOWER(CONCAT('%', :keyword, '%')) "
                    + "OR (LOWER(f.artistName) LIKE LOWER(CONCAT('%', :keyword, '%')) AND " + ACTIVE_FEATURED_CONDITION + "))")
    Page<Song> searchPublished(@Param("keyword") String keyword,
                               @Param("now") LocalDateTime now,
                               Pageable pageable);
```

Đọc từng phần:

```text
SELECT DISTINCT s                                   lấy các bài, bỏ trùng
FROM Song s LEFT JOIN s.featuredArtists f           nối thêm feat (bài không feat vẫn giữ)
WHERE <đã phát hành>
  AND (   tên bài chứa từ khóa
       OR nghệ danh nghệ sĩ chính chứa từ khóa
       OR (nghệ danh 1 người feat chứa từ khóa AND người feat đó còn hoạt động) )
```

- Vì sao `DISTINCT`? Bài có 3 feat → `JOIN` ra 3 dòng; nếu cả 3 cùng khớp thì bài xuất hiện 3 lần. `DISTINCT` gộp lại.
- Vì sao điều kiện feat phải kèm `ACTIVE_FEATURED_CONDITION`? Người feat bị khóa thì không hiện trong bài (C9), nên tìm theo tên họ cũng không được ra bài đó.
- Vì sao tự viết `countQuery`? Spring tự sinh câu đếm từ câu chính, nhưng với `DISTINCT` + `JOIN` dễ đếm sai (đếm cả dòng trùng) → tổng số trang sai. Tự viết `COUNT(DISTINCT s)` cho chắc.

```java
    @Query(value = "SELECT DISTINCT s FROM Song s LEFT JOIN s.featuredArtists f "
            + "WHERE " + PUBLISHED_CONDITION
            + " AND (s.artist.id = :artistId OR f.id = :artistId)",
            countQuery = "SELECT COUNT(DISTINCT s) FROM Song s LEFT JOIN s.featuredArtists f "
                    + "WHERE " + PUBLISHED_CONDITION
                    + " AND (s.artist.id = :artistId OR f.id = :artistId)")
    Page<Song> findPublishedByArtist(@Param("artistId") Long artistId,
                                     @Param("now") LocalDateTime now,
                                     Pageable pageable);
```

Trang nghệ sĩ: bài người đó hát chính (`s.artist.id`) hoặc được feat (`f.id`). Chú ý chuỗi bắt đầu bằng `" AND ("` có dấu cách ở đầu (A4.2).

#### C5.4. Cộng lượt nghe

```java
    @Modifying
    @Transactional
    @Query("UPDATE Song s SET s.playCount = s.playCount + 1 WHERE s.id = :songId")
    int incrementPlayCount(@Param("songId") Long songId);
```

Đã giải thích ở A6.

#### C5.5. Truy vấn sinh từ tên method (cho Artist và Admin)

```java
    List<Song> findByArtistIdAndStatusNotOrderByCreatedAtDesc(Long artistId, SongStatus status);
    Optional<Song> findByIdAndArtistId(Long id, Long artistId);
    Page<Song> findByStatusNot(SongStatus status, Pageable pageable);
    Page<Song> findByStatus(SongStatus status, Pageable pageable);
}
```

| Method | SQL tương đương (gọn) | Dùng cho |
|---|---|---|
| `findByArtistIdAndStatusNotOrderByCreatedAtDesc(id, DELETED)` | `WHERE artist_id = ? AND status <> 'DELETED' ORDER BY created_at DESC` | "Bài hát của tôi" (không phân trang) |
| `findByIdAndArtistId(songId, artistId)` | `WHERE id = ? AND artist_id = ?` | Chốt bảo mật: Artist chỉ lấy được bài của chính mình. Đoán id bài người khác → không tìm thấy → `Song does not exist` |
| `findByStatusNot(DELETED, pageable)` | `WHERE status <> 'DELETED'` + phân trang | Admin xem mọi bài (không lọc trạng thái) |
| `findByStatus(status, pageable)` | `WHERE status = ?` + phân trang | Admin lọc theo 1 trạng thái |

`ArtistId` trong tên method: Spring hiểu là `artist.id` (đi từ field `artist` sang `id` của nó). `StatusNot` = "khác".

---

### C6. Ba repository còn lại

```java
public interface GenreRepository extends JpaRepository<Genre, Long> {
    List<Genre> findAllByOrderByNameAsc();
}
```

`findAll` + `OrderByNameAsc` = lấy hết, sắp theo tên A → Z. Chữ `By` đứng 1 mình (không có điều kiện) là bắt buộc trong cú pháp.

```java
public interface SongLyricsRepository extends JpaRepository<SongLyrics, Long> {
    Optional<SongLyrics> findBySongId(Long songId);
}
```

Tìm lời theo id bài (`song.id`).

```java
public interface ListeningHistoryRepository extends MongoRepository<ListeningHistory, String> {
    List<ListeningHistory> findTop100ByUserIdOrderByPlayedAtDesc(Long userId);
}
```

- Kế thừa `MongoRepository` (không phải `JpaRepository`) → làm việc với MongoDB. Khóa chính kiểu `String`.
- Lấy 100 lượt nghe gần nhất (không phải 10). Lý do: 1 bài nghe nhiều lần chiếm nhiều lượt; lấy dư rồi gộp trùng mới đủ 10 bài khác nhau (C12).

---

### C7. DTO request — dữ liệu nhận vào

#### C7.1. `UploadSongRequest` — đăng bài (form-data)

```java
public class UploadSongRequest {

    @NotBlank(message = "Title is required")
    @Size(max = 150, message = "Title must not exceed 150 characters")
    private String title;

    @NotNull(message = "Genre is required")
    private Long genreId;

    @NotNull(message = "Audio file is required")
    private MultipartFile audio;

    private MultipartFile cover;

    @Size(max = 5, message = "Maximum 5 featured artists")
    private List<Long> featuredArtistIds = new ArrayList<>();

    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME)
    private LocalDateTime releaseAt;

    public void setFeaturedArtistIds(List<Long> featuredArtistIds) {
        this.featuredArtistIds = (featuredArtistIds != null) ? featuredArtistIds : new ArrayList<>();
    }

    // ... các getter, setter khác
}
```

| Code | Giải thích |
|---|---|
| Nhận bằng `@ModelAttribute` (không phải `@RequestBody`) | Vì có file (A11.1) |
| `MultipartFile audio` + `@NotNull` | Bắt buộc có file nhạc. `@NotNull` chỉ chặn "không gửi ngăn `audio`"; gửi ngăn rỗng thì `FileStorageService` chặn tiếp (`Audio file is required`) |
| `cover` không có nhãn | Ảnh bìa tùy chọn |
| `@Size(max = 5)` trên `List` | Với danh sách, `@Size` đếm số phần tử |
| `= new ArrayList<>()` + setter đặc biệt | Không gửi feat → danh sách rỗng, không bao giờ `null`. Setter cũng đổi `null` thành danh sách rỗng, phòng khi Spring gọi setter với `null` |
| `@DateTimeFormat(iso = DATE_TIME)` | Đổi chữ `2026-12-24T20:00:00` thành `LocalDateTime` (A11.3). Chỉ form-data cần nhãn này; JSON do Jackson tự hiểu |
| Không có `@Future` cho `releaseAt` | Kiểm tra "phải ở tương lai" nằm trong Service (`checkFutureTime`, C13) |

#### C7.2. Các DTO request khác

| DTO | Kiểu body | Field và luật | Dùng cho |
|---|---|---|---|
| `UpdateSongRequest` | JSON | `title` không trống, ≤ 150; `featuredArtistIds` tối đa 5 (setter đổi `null` thành rỗng) | Sửa tên + thay toàn bộ danh sách feat |
| `UpdateReleaseRequest` | JSON | `releaseAt` (được `null` = bỏ lịch) | Đổi lịch phát hành |
| `RejectSongRequest` | JSON | `reason` không trống, ≤ 255 | Admin từ chối và gỡ bài (dùng chung) |
| `LyricsRequest` | JSON | `content` không trống, ≤ 10.000 ký tự | Lưu lời bài hát |

`UpdateReleaseRequest` không có nhãn kiểm tra nào, và Controller nhận nó không có `@Valid`: `releaseAt = null` là hợp lệ ("bỏ hẹn giờ"). Gửi sai định dạng ngày → Jackson không đọc được → 400 `Invalid request data`.

---

### C8. DTO response — dữ liệu trả ra

#### C8.1. `SongResponse` (cho người nghe) và Builder viết tay

```java
public class SongResponse {
    private Long id;
    private String title;
    private String audioUrl;
    private String coverUrl;
    private String canvasUrl;
    private Integer durationSeconds;
    private Long playCount;
    private LocalDateTime releaseAt;
    private Long artistId;
    private String artistName;
    private List<ArtistSummary> featuredArtists;
    private Long genreId;
    private String genreName;

    private SongResponse(Builder builder) {          // ①
        this.id = builder.id;
        this.title = builder.title;
        // ... gán đủ 13 field từ builder
    }

    public static Builder builder() {                // ②
        return new Builder();
    }

    // ... 13 getter (không có setter)

    public static class Builder {                    // ③
        private Long id;
        private String title;
        // ... đủ 13 field giống hệt bên ngoài

        public Builder id(Long id) { this.id = id; return this; }           // ④
        public Builder title(String title) { this.title = title; return this; }
        // ... mỗi field 1 method như trên

        public SongResponse build() {                // ⑤
            return new SongResponse(this);
        }
    }
}
```

| Bước | Giải thích |
|---|---|
| ① Constructor `private` | Bên ngoài không `new SongResponse(...)` được, bắt buộc đi qua Builder |
| ② `builder()` | Cửa vào: `SongResponse.builder()` trả về 1 Builder rỗng |
| ③ `static class Builder` nằm trong | Class con, `static` = không cần object `SongResponse` có sẵn mới tạo được Builder |
| ④ `return this` | Trả lại chính Builder → viết nối `.id(...).title(...)...` (A16.1) |
| ⑤ `build()` | Đưa toàn bộ giá trị vào constructor private → tạo `SongResponse` hoàn chỉnh |
| Không có setter | Object trả ra rồi thì không ai sửa được (an toàn khi truyền qua lại) |

So với `SongManageResponse`: có thêm `status`, `released`, `rejectReason`, `createdAt`, `updatedAt` (thông tin chỉ Artist / Admin cần). `boolean released` có getter tên `isReleased()` → JSON trường `released`.

| Response | Trả cho | Vì sao tách 2 loại |
|---|---|---|
| `SongResponse` | Người nghe | Không lộ trạng thái nội bộ, lý do bị từ chối, ngày tạo... |
| `SongManageResponse` | Artist (bài của mình), Admin | Cần đủ thông tin để quản lý |

#### C8.2. Các DTO response nhỏ

| DTO | Field | Ghi chú |
|---|---|---|
| `ArtistSummary` | `id`, `artistName` | Thông tin gọn 1 nghệ sĩ feat; cũng là kết quả "tìm nghệ sĩ để feat" |
| `GenreResponse` | `id`, `name` | |
| `PageResponse<T>` | `content`, `page`, `size`, `totalElements`, `totalPages` | Generic (A16.2), mục 21 |
| `ArtistSongsResponse` | `artistId`, `artistName`, `bio`, `avatarUrl`, `songs` (là `PageResponse<SongResponse>`) | Trang nghệ sĩ: thông tin người + 1 trang bài |
| `ListeningHistoryResponse` | `song` (`SongResponse`), `playedAt` | 1 dòng lịch sử nghe |
| `LyricLine` | `timeMs` (`null` nếu lời thường), `text` | 1 dòng lời. Field `final`: tạo xong không đổi |
| `LyricsResponse` | `songId`, `synced`, `content`, `lines`, `updatedAt` | `synced = true` khi lời có mốc thời gian |
| `RecommendApiResponse` | `recommendedIds` / `recommendations` | Không trả cho frontend: đây là JSON Python trả về cho Java (A14.4) |

`RecommendApiResponse.getSongIds()`:

```java
public List<Long> getSongIds() {
    if (recommendedIds != null) {
        return recommendedIds;
    }
    if (recommendations != null) {
        return recommendations;
    }
    return List.of();
}
```

Chấp nhận cả 2 tên trường mà service Python có thể dùng; không có cái nào → danh sách rỗng (không bao giờ `null`).

---

### C9. `mapper/SongMapper.java` — Entity → DTO

```java
public class SongMapper {

    private SongMapper() {}

    public static ArtistSummary toArtistSummary(User user) {
        return new ArtistSummary(user.getId(), user.getArtistName());
    }

    public static GenreResponse toGenreResponse(Genre genre) {
        return new GenreResponse(genre.getId(), genre.getName());
    }

    private static Long genreId(Song song) {
        Genre genre = song.getGenre();
        return genre != null ? genre.getId() : null;
    }

    private static String genreName(Song song) {
        Genre genre = song.getGenre();
        return genre != null ? genre.getName() : null;
    }

    private static List<ArtistSummary> activeFeaturedArtists(Song song) {
        List<ArtistSummary> result = new ArrayList<>();
        for(User user : song.getFeaturedArtists()) {
            if(user.getAccountStatus() == AccountStatus.ACTIVE && user.getRole() == Role.ARTIST) {
                result.add(toArtistSummary(user));
            }
        }
        result.sort(Comparator.comparing(ArtistSummary::getId));
        return result;
    }
```

| Code | Giải thích |
|---|---|
| `private SongMapper() {}` + mọi method `static` | "Hộp đựng hàm", không cần object, không phải bean (giống `UserMapper`) |
| `genreId`, `genreName` | Bài cũ có thể không có thể loại → trả `null`, không lỗi |
| `activeFeaturedArtists` | Lọc nghệ sĩ feat: chỉ giữ người còn ACTIVE và còn là ARTIST. Người feat bị khóa / xóa / hạ role thì biến khỏi bài, nhưng dòng trong bảng trung gian vẫn còn: được mở khóa lại là tự hiện lại |
| `result.sort(Comparator.comparing(ArtistSummary::getId))` | Sắp theo id tăng dần. `Set` không có thứ tự cố định; không sắp thì mỗi lần gọi API thứ tự feat có thể khác nhau, giao diện bị "nhảy" |
| `song.getFeaturedArtists()`, `song.getGenre()`, `song.getArtist()` | Đều là quan hệ LAZY → chạy thêm SQL ở đây, nhờ "giữ phiên tới hết request" (A3) |

```java
    public static SongResponse toSongResponse(Song song) {
        return SongResponse.builder()
                .id(song.getId())
                .title(song.getTitle())
                // ... audioUrl, coverUrl, canvasUrl, durationSeconds, playCount, releaseAt
                .artistId(song.getArtist().getId())
                .artistName(song.getArtist().getArtistName())
                .featuredArtists(activeFeaturedArtists(song))
                .genreId(genreId(song))
                .genreName(genreName(song))
                .build();
    }

    public static SongManageResponse toManageResponse(Song song) {
        boolean released = song.getStatus() == SongStatus.APPROVED
                && song.getReleaseAt() != null
                && !song.getReleaseAt().isAfter(LocalDateTime.now());
        return SongManageResponse.builder()
                // ... như trên, thêm status, released, rejectReason, createdAt, updatedAt
                .build();
    }
```

`released` tính tại thời điểm gọi API: đã duyệt + có giờ phát hành + giờ đó không ở sau bây giờ (A17). Không xét trạng thái nghệ sĩ (mục 8.5 giải thích vì sao).

```java
    public static <T> PageResponse<T> toPageResponse(Page<Song> page, Function<Song, T> converter) {
        List<T> content = new ArrayList<>();
        for(Song song : page.getContent()) {
            content.add(converter.apply(song));
        }
        return new PageResponse<>(
                content,
                page.getNumber(),
                page.getSize(),
                page.getTotalElements(),
                page.getTotalPages()
        );
    }
}
```

- `<T>` đứng trước kiểu trả về = method generic (A16.2).
- Đổi từng `Song` trong trang bằng hàm được truyền vào (A16.3), rồi chép 4 con số phân trang từ `Page` sang `PageResponse`.

---

### C10. `service/FileStorageService.java` — phần nhạc và video

File dùng chung với module User (ảnh đại diện) và Playlist (ảnh bìa playlist). Phần ảnh (`saveImage`, chữ ký đầu file, `saveFile`, `delete`) đã giải thích kỹ ở `docs/user.md` C20. Ở đây chỉ đọc phần nhạc và video.

#### C10.1. Hằng số

```java
    private static final long MAX_MP3_SIZE = 20L * 1024 * 1024;     // 20 MB
    private static final long MAX_WAV_SIZE = 100L * 1024 * 1024;    // 100 MB
    private static final long MAX_IMAGE_SIZE = 2L * 1024 * 1024;    // 2 MB
    private static final long MAX_VIDEO_SIZE = 50L * 1024 * 1024;   // 50 MB
    private static final String URL_PREFIX = "/uploads/";
    private static final String AUDIO_FOLDER = "songs/audio";
```

Nhạc luôn vào `songs/audio` (cố định). Ảnh và video do nơi gọi truyền thư mục vào (`songs/covers`, `songs/canvas`, `avatars`, `playlists`).

#### C10.2. `saveAudio` — lưu file nhạc

```java
    public String saveAudio(MultipartFile file) {
        if(file == null || file.isEmpty()) {
            throw new IllegalArgumentException("Audio file is required");
        }
        String extension = getExtension(file.getOriginalFilename());
        if(".mp3".equals(extension)) {
            if(file.getSize() > MAX_MP3_SIZE) {
                throw new IllegalArgumentException("MP3 file must not exceed 20MB");
            }
        } else if(".wav".equals(extension)) {
            if(file.getSize() > MAX_WAV_SIZE) {
                throw new IllegalArgumentException("WAV file must not exceed 100MB");
            }
        } else {
            throw new IllegalArgumentException("Only MP3 or WAV files are allowed");
        }
        return saveFile(file, AUDIO_FOLDER, extension);
    }

    private String getExtension(String fileName) {
        if(fileName == null || !fileName.contains(".")) {
            return "";
        }
        return fileName.substring(fileName.lastIndexOf(".")).toLowerCase();
    }
```

| Code | Giải thích |
|---|---|
| `getExtension` | Lấy phần đuôi từ dấu chấm cuối cùng: `bai.hat.MP3` → `.mp3` (`toLowerCase` đổi về chữ thường, nên `.MP3` cũng nhận) |
| Phân loại theo đuôi tên file | Khác với ảnh (xem loại file + chữ ký đầu file). Với nhạc, lớp kiểm tra "thật hay giả" là bước đo thời lượng ngay sau đó: file giả không đo được → báo lỗi và bị xóa (C13) |
| Mỗi loại 1 giới hạn | WAV không nén nên nặng gấp ~10 lần MP3 cùng độ dài |

#### C10.3. `getAudioDuration` — đo thời lượng nhạc

```java
    public int getAudioDuration(String audioUrl) {
        Path path = toPath(audioUrl);
        int seconds;
        try {
            if(audioUrl.endsWith(".mp3")) {
                seconds = getMp3Duration(path);
            } else {
                seconds = getWavDuration(path);
            }
        } catch(Exception e) {
            throw new IllegalArgumentException("Invalid or corrupted audio file");
        }
        if(seconds <= 0) {
            throw new IllegalArgumentException("Invalid or corrupted audio file");
        }
        return seconds;
    }

    private int getMp3Duration(Path path) throws Exception {
        Mp3File mp3File = new Mp3File(path.toString());
        return (int) mp3File.getLengthInSeconds();
    }

    private int getWavDuration(Path path) throws Exception {
        try(AudioInputStream stream = AudioSystem.getAudioInputStream(path.toFile())) {
            AudioFormat format = stream.getFormat();
            long frames = stream.getFrameLength();
            return (int) (frames / format.getFrameRate());
        }
    }

    private Path toPath(String url) {
        return Paths.get(uploadDir, url.substring(URL_PREFIX.length()));
    }
```

| Code | Giải thích |
|---|---|
| Nhận `audioUrl` (đường dẫn đã lưu) chứ không nhận `MultipartFile` | Đo trên file đã nằm trên ổ đĩa. Thư viện đọc MP3 cần đường dẫn file thật |
| `toPath` | `"/uploads/songs/audio/abc.mp3"` → bỏ `"/uploads/"` → ghép với thư mục upload → đường dẫn thật trên ổ đĩa |
| `catch(Exception e)` | Mọi kiểu hỏng (không phải MP3 thật, header sai...) → 1 câu lỗi chung |
| `seconds <= 0` | File "đọc được" nhưng dài 0 giây cũng coi là hỏng |
| `try(AudioInputStream stream = ...)` | try-with-resources: tự đóng file khi xong, kể cả khi có lỗi. Quên đóng file → Windows không cho xóa file đó |
| `(int) (...)` | Ép về số nguyên, bỏ phần lẻ giây |

#### C10.4. `saveVideo` và `getVideoDurationMs` — canvas

```java
    public String saveVideo(MultipartFile file, String folder) {
        if(file == null || file.isEmpty()) {
            throw new IllegalArgumentException("Video file is required");
        }
        if(file.getSize() > MAX_VIDEO_SIZE) {
            throw new IllegalArgumentException("Video must not exceed 50MB");
        }
        if(!"video/mp4".equals(file.getContentType())) {
            throw new IllegalArgumentException("Only MP4 videos are allowed");
        }
        if(!isRealMp4(file)) {
            throw new IllegalArgumentException("Invalid or corrupted video file");
        }
        return saveFile(file, folder, ".mp4");
    }

    private boolean isRealMp4(MultipartFile file) {
        try(InputStream in = file.getInputStream()) {
            byte[] head = in.readNBytes(8);
            return head.length >= 8
                    && head[4] == 'f' && head[5] == 't' && head[6] == 'y' && head[7] == 'p';
        } catch(IOException e) {
            return false;
        }
    }
```

Giống hệt khuôn của ảnh: rỗng? quá cỡ? đúng loại khai báo? chữ ký đầu file thật (`ftyp` ở byte 4–7, A13.1)? rồi mới lưu.

```java
    public long getVideoDurationMs(String videoUrl) {
        try(RandomAccessFile file = new RandomAccessFile(toPath(videoUrl).toFile(), "r")) {
            long[] moov = findBox(file, 0, file.length(), "moov");               // ①
            if(moov == null) {
                throw new IllegalArgumentException("Invalid or corrupted video file");
            }
            long[] mvhd = findBox(file, moov[0], moov[1], "mvhd");               // ②
            if(mvhd == null) {
                throw new IllegalArgumentException("Invalid or corrupted video file");
            }
            file.seek(mvhd[0]);                                                  // ③
            int version = file.readUnsignedByte();
            file.skipBytes(3);
            long timescale;
            long duration;
            if(version == 1) {
                file.skipBytes(16);
                timescale = file.readInt() & 0xFFFFFFFFL;
                duration = file.readLong();
            } else {
                file.skipBytes(8);
                timescale = file.readInt() & 0xFFFFFFFFL;
                duration = file.readInt() & 0xFFFFFFFFL;
            }
            if(timescale == 0 || duration <= 0) {
                throw new IllegalArgumentException("Invalid or corrupted video file");
            }
            return duration * 1000 / timescale;                                  // ④
        } catch(IOException e) {
            throw new IllegalArgumentException("Invalid or corrupted video file");
        }
    }
```

| Bước | Giải thích |
|---|---|
| `RandomAccessFile(..., "r")` | Mở file chỉ để đọc, cho phép nhảy tới vị trí bất kỳ (`seek`) thay vì đọc tuần tự từ đầu. File 50MB mà chỉ cần vài chục byte thì nhảy là nhanh nhất |
| ① | Tìm hộp `moov` trong cả file. Trả về `[vị trí bắt đầu nội dung, vị trí kết thúc]` |
| ② | Tìm hộp `mvhd` bên trong khoảng của `moov` |
| ③ | Nhảy tới nội dung `mvhd`, đọc 1 byte phiên bản, bỏ 3 byte cờ, bỏ qua 2 mốc thời gian tạo / sửa (8 byte ở bản 0, 16 byte ở bản 1), rồi đọc `timescale` và `duration` (A13.3) |
| `& 0xFFFFFFFFL` | `readInt()` của Java đọc số có dấu (có thể ra số âm). Phép này đổi về số không dấu đúng như file MP4 lưu. Mẹo kỹ thuật, không cần nhớ |
| ④ | Đổi ra mili giây: `duration × 1000 ÷ timescale` |

```java
    private long[] findBox(RandomAccessFile file, long start, long end, String wantedType) throws IOException {
        long position = start;
        while(position + 8 <= end) {
            file.seek(position);
            long size = file.readInt() & 0xFFFFFFFFL;
            byte[] typeBytes = new byte[4];
            file.readFully(typeBytes);
            String type = new String(typeBytes, StandardCharsets.US_ASCII);
            long headerSize = 8;
            if(size == 1) {
                size = file.readLong();
                headerSize = 16;
            } else if(size == 0) {
                size = end - position;
            }
            if(size < headerSize || position + size > end) {
                return null;
            }
            if(type.equals(wantedType)) {
                return new long[] { position + headerSize, position + size };
            }
            position += size;
        }
        return null;
    }
```

Vòng lặp "đọc tên hộp → đúng thì trả về, sai thì nhảy qua cả hộp":

- `size == 1`: hộp quá lớn, kích thước thật nằm ở 8 byte tiếp theo.
- `size == 0`: hộp kéo dài tới hết vùng đang tìm.
- `size < headerSize || position + size > end`: số liệu vô lý (file hỏng) → dừng, trả `null`, tránh vòng lặp chạy mãi.

---

### C11. `service/SongService.java` — chức năng của người nghe

```java
@Service
public class SongService {

    private static final int MAX_PAGE_SIZE = 50;
    private static final Duration PLAY_COOLDOWN = Duration.ofSeconds(30);

    private final SongRepository songRepository;
    private final UserRepository userRepository;
    private final GenreRepository genreRepository;
    private final StringRedisTemplate redisTemplate;
    private final ListeningHistoryService listeningHistoryService;

    // ... constructor nhận 5 bean trên
```

#### C11.1. Danh sách, thể loại, tìm kiếm, chi tiết

```java
    public Page<Song> getPublishedSongs(Long genreId, int page, int size) {
        if(genreId == null) {
            return songRepository.findPublished(LocalDateTime.now(), pageable(page, size));
        }
        return songRepository.findPublishedByGenre(genreId, LocalDateTime.now(), pageable(page, size));
    }

    public List<Genre> getGenres() {
        return genreRepository.findAllByOrderByNameAsc();
    }

    public Page<Song> searchSongs(String keyword, int page, int size) {
        if(keyword == null || keyword.isBlank()) {
            return getPublishedSongs(null, page, size);
        }
        return songRepository.searchPublished(keyword.trim(), LocalDateTime.now(), pageable(page, size));
    }

    public Song getPublishedSong(Long songId) {
        return songRepository.findPublishedById(songId, LocalDateTime.now())
                .orElseThrow(() -> new IllegalArgumentException("Song does not exist"));
    }

    private Pageable pageable(int page, int size) {
        int safePage = Math.max(page, 0);
        int safeSize = Math.min(Math.max(size, 1), MAX_PAGE_SIZE);
        return PageRequest.of(safePage, safeSize, Sort.by(Sort.Direction.DESC, "releaseAt"));
    }
```

- Không truyền `genreId` → mọi bài; có → lọc theo thể loại. 1 API phục vụ cả 2.
- Từ khóa rỗng / toàn dấu cách → trả danh sách thường, không báo lỗi. `trim()` bỏ dấu cách 2 đầu (`"  son  "` → `"son"`).
- `pageable`: kẹp tham số (A5.4), luôn sắp mới phát hành trước.
- `getPublishedSong` là `public` vì `LyricsService` cũng dùng (lời của bài chưa phát hành thì người nghe không được xem).

#### C11.2. `play` — ghi nhận 1 lượt nghe

```java
    public void play(Long songId, String email) {
        getPublishedSong(songId);                                              // ①

        boolean shouldCount;
        try {
            Boolean firstTime = redisTemplate.opsForValue()
                    .setIfAbsent("play:" + songId + ":" + email, "1", PLAY_COOLDOWN);   // ②
            shouldCount = Boolean.TRUE.equals(firstTime);
        } catch (Exception e) {
            shouldCount = true;                                                // ③
        }

        if(shouldCount) {
            songRepository.incrementPlayCount(songId);                         // ④
            userRepository.findByEmail(email)
                    .ifPresent(user -> listeningHistoryService.record(user.getId(), songId));  // ⑤
        }
    }
```

| Bước | Giải thích |
|---|---|
| ① | Bài phải đang phát hành; không thì 400. Kết quả trả về không dùng, chỉ để kiểm tra |
| ② | Chống đếm trùng trong 30 giây (A18). Khóa gồm id bài + email: mỗi người, mỗi bài 1 khóa riêng |
| `Boolean.TRUE.equals(firstTime)` | `setIfAbsent` trả `Boolean` (object, có thể `null`). Viết kiểu này an toàn với `null` (`null` → `false`), khác với `if (firstTime)` sẽ lỗi khi `null` |
| ③ | Redis lỗi → vẫn đếm (thà đếm dư hơn là để API nghe nhạc lỗi). Ngược với rate limit chỗ khác nhưng cùng tinh thần: Redis hỏng không làm sập tính năng chính |
| ④ | Cộng 1 bằng câu `UPDATE` nguyên tử (A6) |
| ⑤ | Tìm user theo email rồi ghi lịch sử chạy nền (A10). `ifPresent(...)` = "có thì làm, không có thì thôi" |
| Bị chặn bởi cooldown | Không cộng, không ghi lịch sử, nhưng API vẫn trả 200 `Play recorded`: người nghe không cần biết |

#### C11.3. Trang nghệ sĩ

```java
    public User getArtist(Long artistId) {
        User artist = userRepository.findById(artistId)
                .orElseThrow(() -> new IllegalArgumentException("Artist does not exist"));
        if(artist.getRole() != Role.ARTIST || artist.getAccountStatus() != AccountStatus.ACTIVE) {
            throw new IllegalArgumentException("Artist does not exist");
        }
        return artist;
    }

    public Page<Song> getArtistSongs(Long artistId, int page, int size) {
        return songRepository.findPublishedByArtist(artistId, LocalDateTime.now(), pageable(page, size));
    }
```

Id không tồn tại, hoặc là user thường / Admin, hoặc nghệ sĩ bị khóa → cùng 1 câu `Artist does not exist`: không lộ "id này là 1 tài khoản thường".

---

### C12. `service/ListeningHistoryService.java` — lịch sử nghe

```java
@Service
public class ListeningHistoryService {

    private static final Logger log = LoggerFactory.getLogger(ListeningHistoryService.class);
    private static final int RECENT_SONG_LIMIT = 10;

    private final ListeningHistoryRepository historyRepository;
    private final SongRepository songRepository;

    // ... constructor

    @Async
    public void record(Long userId, Long songId) {
        try {
            historyRepository.save(new ListeningHistory(userId, songId, LocalDateTime.now()));
        } catch (Exception e) {
            log.warn("Could not save listening history (user {}, song {}): {}",
                    userId, songId, e.getMessage());
        }
    }
```

- `@Async` → chạy ở luồng nền (A10).
- `save` vào MongoDB. Lỗi (MongoDB tắt, sai mật khẩu, IP chưa được Atlas cho phép...) → chỉ ghi log `WARN`. Lượt nghe trong MySQL vẫn đã được cộng ở bước trước.

```java
    public List<ListeningHistoryResponse> getRecentSongs(Long userId) {
        List<ListeningHistory> recentPlays = historyRepository.findTop100ByUserIdOrderByPlayedAtDesc(userId); // ①

        Map<Long, LocalDateTime> lastPlayedAt = new LinkedHashMap<>();                                      // ②
        for(ListeningHistory play : recentPlays) {
            lastPlayedAt.putIfAbsent(play.getSongId(), play.getPlayedAt());
        }
        if(lastPlayedAt.isEmpty()) {
            return List.of();
        }

        Map<Long, Song> songsById = new HashMap<>();                                                        // ③
        for(Song song : songRepository.findPublishedByIds(lastPlayedAt.keySet(), LocalDateTime.now())) {
            songsById.put(song.getId(), song);
        }

        List<ListeningHistoryResponse> result = new ArrayList<>();                                          // ④
        for(Map.Entry<Long, LocalDateTime> entry : lastPlayedAt.entrySet()) {
            Song song = songsById.get(entry.getKey());
            if(song != null) {
                result.add(new ListeningHistoryResponse(SongMapper.toSongResponse(song), entry.getValue()));
                if(result.size() == RECENT_SONG_LIMIT) {
                    break;
                }
            }
        }
        return result;
    }
}
```

| Bước | Giải thích |
|---|---|
| ① | 100 lượt nghe gần nhất từ MongoDB, mới nhất trước |
| ② `LinkedHashMap` + `putIfAbsent` | Gộp trùng, giữ lần nghe mới nhất. `putIfAbsent` = "chỉ thêm nếu chưa có khóa này". Duyệt từ mới tới cũ nên lần đầu gặp 1 bài chính là lần nghe gần nhất. `LinkedHashMap` (khác `HashMap`) giữ thứ tự thêm vào → thứ tự "mới nhất trước" không bị xáo |
| ③ | Lấy cùng lúc mọi bài từ MySQL bằng 1 câu `IN` (A9.5), chỉ lấy bài đang phát hành. Cho vào `HashMap` để tra theo id cho nhanh |
| ④ | Duyệt theo thứ tự ở ②; bài nào không còn phát hành (bị ẩn, gỡ, xóa, nghệ sĩ bị khóa) thì không có trong ③ → bỏ qua. Đủ 10 bài thì dừng |

Ví dụ: 100 lượt nghe gần nhất của Lan là bài `12, 12, 7, 12, 30, 7, 5...` → sau ② còn `12, 7, 30, 5...` (theo thứ tự lần nghe gần nhất). Bài 30 vừa bị Artist ẩn → kết quả `12, 7, 5...`.

---

### C13. `service/ArtistSongService.java` — nghệ sĩ quản lý bài

```java
@Service
public class ArtistSongService {

    private static final int MAX_FEATURED_ARTISTS = 5;
    private static final String COVER_FOLDER = "songs/covers";
    private static final String CANVAS_FOLDER = "songs/canvas";
    private static final double MIN_CANVAS_SECONDS = 7;
    private static final double MAX_CANVAS_SECONDS = 10;

    private final SongRepository songRepository;
    private final UserRepository userRepository;
    private final GenreRepository genreRepository;
    private final FileStorageService fileStorageService;

    // ... constructor nhận 4 bean trên
```

Đọc các hàm phụ trợ trước (cuối file), vì method nào cũng dùng chúng.

#### C13.1. Hàm phụ trợ

```java
    private User getArtist(Long artistId) {
        User artist = userRepository.findById(artistId)
                .orElseThrow(() -> new IllegalArgumentException("User does not exist"));
        if(artist.getRole() != Role.ARTIST || artist.getAccountStatus() != AccountStatus.ACTIVE) {
            throw new IllegalArgumentException("Only active artists can manage songs");
        }
        return artist;
    }

    private Song getMySong(Long artistId, Long songId) {
        Song song = songRepository.findByIdAndArtistId(songId, artistId)
                .orElseThrow(() -> new IllegalArgumentException("Song does not exist"));
        if(song.getStatus() == SongStatus.DELETED) {
            throw new IllegalArgumentException("Song does not exist");
        }
        return song;
    }
```

- `getArtist`: mở đầu mọi thao tác. `@PreAuthorize("hasRole('ARTIST')")` ở Controller đã chặn trước, đây là **lớp thứ 2** (mục 9.0).
- `getMySong`: chốt bảo mật quan trọng nhất của file. Tìm theo cả id bài và id nghệ sĩ (C5.5). Artist A gửi id bài của Artist B → không tìm thấy → `Song does not exist` (không phải 403: không cho biết bài đó có tồn tại). Bài đã xóa cũng coi như không tồn tại.

```java
    private Genre getGenre(Long genreId) {
        if(genreId == null) {
            throw new IllegalArgumentException("Genre is required");
        }
        return genreRepository.findById(genreId)
                .orElseThrow(() -> new IllegalArgumentException("Genre does not exist"));
    }

    private void checkFutureTime(LocalDateTime releaseAt) {
        if(releaseAt != null && !releaseAt.isAfter(LocalDateTime.now())) {
            throw new IllegalArgumentException("Release time must be in the future");
        }
    }
```

`checkFutureTime`: `null` (không hẹn giờ) thì cho qua; có giờ thì giờ đó phải ở sau bây giờ.

```java
    private Set<User> loadFeaturedArtists(Long artistId, List<Long> ids) {
        Set<User> result = new HashSet<>();
        if(ids == null || ids.isEmpty()) {
            return result;                                                            // ①
        }
        Set<Long> uniqueIds = new HashSet<>(ids);                                     // ②
        uniqueIds.remove(null);
        if(uniqueIds.size() > MAX_FEATURED_ARTISTS) {
            throw new IllegalArgumentException("Maximum " + MAX_FEATURED_ARTISTS + " featured artists");
        }
        if(uniqueIds.contains(artistId)) {
            throw new IllegalArgumentException("You cannot feature yourself");        // ③
        }
        for (User user : userRepository.findAllById(uniqueIds)) {                     // ④
            if(user.getRole() != Role.ARTIST || user.getAccountStatus() != AccountStatus.ACTIVE) {
                throw new IllegalArgumentException("Featured artist is not available: " + user.getId());
            }
            result.add(user);
        }
        if(result.size() != uniqueIds.size()) {
            throw new IllegalArgumentException("Some featured artists do not exist"); // ⑤
        }
        return result;
    }
```

| Bước | Giải thích |
|---|---|
| ① | Không feat ai → tập rỗng |
| ② | `new HashSet<>(ids)` tự bỏ trùng (`[5, 5, 9]` → `{5, 9}`); bỏ luôn ô `null`. Đếm lại sau khi bỏ trùng |
| ③ | Không tự feat chính mình |
| ④ | `findAllById`: lấy nhiều user trong 1 câu `WHERE id IN (...)`. Mỗi người phải là ARTIST đang hoạt động |
| ⑤ | Gửi 3 id mà database chỉ có 2 → có id không tồn tại |

```java
    private boolean wasApproved(Song song) {
        return song.getStatus() == SongStatus.APPROVED
                || song.getStatus() == SongStatus.HIDDEN;
    }

    private boolean isReleased(Song song) {
        return wasApproved(song)
                && song.getReleaseAt() != null
                && !song.getReleaseAt().isAfter(LocalDateTime.now());
    }

    private void resubmitIfRejected(Song song) {
        if(song.getStatus() == SongStatus.REJECTED) {
            song.setStatus(SongStatus.PENDING);
            song.setRejectReason(null);
        }
    }

    private void checkCanvasDuration(String canvasUrl) {
        long durationMs = fileStorageService.getVideoDurationMs(canvasUrl);
        double seconds = Math.round(durationMs / 100.0) / 10.0;
        if(seconds < MIN_CANVAS_SECONDS || seconds > MAX_CANVAS_SECONDS) {
            throw new IllegalArgumentException(
                    "Canvas video must be between 7 and 10 seconds (current: " + seconds + "s)");
        }
    }
```

| Hàm | Giải thích |
|---|---|
| `wasApproved` | Bài từng được duyệt: đang `APPROVED`, hoặc `HIDDEN` (chỉ bài đã duyệt mới ẩn được) |
| `isReleased` | Từng được duyệt và đã tới giờ phát hành. Khác `released` của mapper (C9) ở chỗ tính cả bài đang ẩn: bài đã phát hành rồi bị ẩn thì cũng không được đổi lịch nữa |
| `resubmitIfRejected` | Bài bị từ chối mà Artist sửa nội dung (tên, feat, ảnh, canvas) → tự gửi duyệt lại: về `PENDING`, xóa lý do cũ |
| `checkCanvasDuration` | Đổi mili giây ra giây, làm tròn 1 chữ số lẻ: `durationMs / 100.0` ra đơn vị 0,1 giây → `Math.round` làm tròn → `/ 10.0` về giây. 10.040 ms → 10,0 giây (qua); 10.060 ms → 10,1 giây (trượt). Làm tròn để video dài 10,04 giây (do phần mềm dựng video thêm vài khung) không bị từ chối oan |

#### C13.2. `uploadSong` — đăng bài

```java
    public Song uploadSong(Long artistId, String title, Long genreId, MultipartFile audioFile,
                           MultipartFile coverFile, List<Long> featuredArtistIds,
                           LocalDateTime releaseAt) {
        // GIAI ĐOẠN 1: kiểm tra mọi thứ KHÔNG cần file
        User artist = getArtist(artistId);
        checkFutureTime(releaseAt);
        Set<User> featuredArtists = loadFeaturedArtists(artistId, featuredArtistIds);
        Genre genre = getGenre(genreId);

        // GIAI ĐOẠN 2: lưu file nhạc
        String audioUrl = fileStorageService.saveAudio(audioFile);
        String coverUrl = null;

        try {
            // GIAI ĐOẠN 3: đo thời lượng, lưu ảnh, lưu database
            int duration = fileStorageService.getAudioDuration(audioUrl);
            if(coverFile != null && !coverFile.isEmpty()) {
                coverUrl = fileStorageService.saveImage(coverFile, COVER_FOLDER);
            }
            Song song = new Song();
            song.setArtist(artist);
            song.setTitle(title.trim());
            song.setGenre(genre);
            song.setAudioUrl(audioUrl);
            song.setCoverUrl(coverUrl);
            song.setDurationSeconds(duration);
            song.setFeaturedArtists(featuredArtists);
            song.setReleaseAt(releaseAt);
            song.setStatus(SongStatus.PENDING);
            return songRepository.save(song);
        } catch(RuntimeException exception) {
            // GIAI ĐOẠN 4: có lỗi → dọn file đã lưu
            fileStorageService.delete(audioUrl);
            fileStorageService.delete(coverUrl);
            throw exception;
        }
    }
```

| Giai đoạn | Giải thích |
|---|---|
| 1 | Mọi kiểm tra rẻ (chỉ đọc database) làm trước. Sai thì báo lỗi ngay, chưa tốn công ghi file chục MB xuống ổ đĩa |
| 2 | Lưu file nhạc. Sai đuôi / quá cỡ → lỗi ngay (chưa có gì để dọn) |
| 3 | Đo thời lượng (file hỏng → lỗi), lưu ảnh bìa nếu có, tạo `Song` rồi `save` → `INSERT` vào `songs` và các dòng trong `song_featured_artists` |
| 4 | Bất kỳ lỗi nào ở giai đoạn 3 → xóa file nhạc và ảnh vừa lưu, rồi ném lại lỗi (`throw exception`) cho `GlobalExceptionHandler`. Không để lại file "mồ côi" trên ổ đĩa. `delete(null)` an toàn (khi chưa kịp lưu ảnh) |
| `title.trim()` | Bỏ dấu cách thừa 2 đầu tên bài |
| `setStatus(PENDING)` | Thật ra trùng giá trị mặc định (C2), viết lại cho rõ ý |

Không có `@Transactional`: chỉ có 1 lần ghi database (`save`) ở cuối, ổ đĩa thì tự dọn bằng `try / catch`.

#### C13.3. Bài của tôi, tìm nghệ sĩ để feat

```java
    public List<Song> getMySongs(Long artistId) {
        return songRepository.findByArtistIdAndStatusNotOrderByCreatedAtDesc(artistId, SongStatus.DELETED);
    }

    public List<User> searchArtists(Long artistId, String keyword) {
        if(keyword == null || keyword.isBlank()) {
            return List.of();
        }
        return userRepository.findTop10ByRoleAndAccountStatusAndArtistNameContainingIgnoreCaseAndIdNot(
                Role.ARTIST, AccountStatus.ACTIVE, keyword.trim(), artistId);
    }
```

- Bài của tôi: mọi bài trừ đã xóa, mới tạo trước.
- Tìm nghệ sĩ: tối đa 10 người, đang hoạt động, nghệ danh chứa từ khóa, trừ chính mình (`IdNot`). Câu truy vấn nằm trong `UserRepository` (`docs/user.md` C5).

#### C13.4. Sửa tên + feat, đổi ảnh bìa

```java
    public Song updateSong(Long artistId, Long songId, String title, List<Long> featuredArtistIds) {
        getArtist(artistId);
        Song song = getMySong(artistId, songId);
        song.setTitle(title.trim());
        song.setFeaturedArtists(loadFeaturedArtists(artistId, featuredArtistIds));
        resubmitIfRejected(song);
        return songRepository.save(song);
    }

    public Song updateCover(Long artistId, Long songId, MultipartFile coverFile) {
        getArtist(artistId);
        Song song = getMySong(artistId, songId);
        String oldCoverUrl = song.getCoverUrl();
        String newCoverUrl = fileStorageService.saveImage(coverFile, COVER_FOLDER);
        try {
            song.setCoverUrl(newCoverUrl);
            resubmitIfRejected(song);
            Song saved = songRepository.save(song);
            fileStorageService.delete(oldCoverUrl);
            return saved;
        } catch(RuntimeException exception) {
            fileStorageService.delete(newCoverUrl);
            throw exception;
        }
    }
```

- `updateSong`: thay toàn bộ danh sách feat bằng danh sách mới (gửi `[]` = bỏ hết feat). Hibernate tự thêm / xóa dòng ở bảng trung gian.
- `updateCover`: đúng khuôn "lưu mới → ghi database → xóa cũ; lỗi thì xóa mới" như đổi ảnh đại diện (`docs/user.md` C18.3). Lỗi ở `save` có thể là 409 do khóa lạc quan (A7) → ảnh mới vừa lưu được dọn sạch.
- **Không** có API đổi file nhạc. Thể loại cũng không đổi được sau khi đăng (mục 9.4).

#### C13.5. Canvas

```java
    public Song updateCanvas(Long artistId, Long songId, MultipartFile videoFile) {
        getArtist(artistId);
        Song song = getMySong(artistId, songId);
        String oldCanvasUrl = song.getCanvasUrl();
        String newCanvasUrl = fileStorageService.saveVideo(videoFile, CANVAS_FOLDER);
        try {
            checkCanvasDuration(newCanvasUrl);
            song.setCanvasUrl(newCanvasUrl);
            resubmitIfRejected(song);
            Song saved = songRepository.save(song);
            fileStorageService.delete(oldCanvasUrl);
            return saved;
        } catch(RuntimeException exception) {
            fileStorageService.delete(newCanvasUrl);
            throw exception;
        }
    }

    public Song removeCanvas(Long artistId, Long songId) {
        getArtist(artistId);
        Song song = getMySong(artistId, songId);
        String oldCanvasUrl = song.getCanvasUrl();
        if(oldCanvasUrl == null) {
            throw new IllegalArgumentException("Song has no canvas video");
        }
        song.setCanvasUrl(null);
        Song saved = songRepository.save(song);
        fileStorageService.delete(oldCanvasUrl);
        return saved;
    }
```

- Thời lượng chỉ đo được **sau khi lưu** (cần file thật trên ổ đĩa), nên `checkCanvasDuration` nằm trong `try`: video 15 giây → lỗi → file vừa lưu bị xóa.
- Gỡ canvas không gọi `resubmitIfRejected`: bỏ bớt nội dung thì không cần duyệt lại.

#### C13.6. Đổi lịch phát hành

```java
    public Song updateReleaseSchedule(Long artistId, Long songId, LocalDateTime releaseAt) {
        getArtist(artistId);
        Song song = getMySong(artistId, songId);
        if(isReleased(song)) {
            throw new IllegalArgumentException("Cannot change the schedule of a released song");   // ①
        }
        checkFutureTime(releaseAt);                                                                 // ②
        if(releaseAt == null && wasApproved(song)) {
            song.setReleaseAt(LocalDateTime.now());                                                 // ③
        } else {
            song.setReleaseAt(releaseAt);                                                           // ④
        }
        return songRepository.save(song);
    }
```

| Bước | Giải thích |
|---|---|
| ① | Bài đã phát hành rồi thì không đổi lịch được (không thể "thu hồi" bài đã ra mắt bằng cách dời lịch; muốn thì dùng ẩn) |
| ② | Giờ mới phải ở tương lai (hoặc `null`) |
| ③ | Bỏ lịch (`null`) cho bài đã duyệt (đang chờ tới giờ) = phát hành ngay: gán giờ hiện tại |
| ④ | Còn lại: đặt giờ mới. Bài `PENDING` mà gửi `null` thì giữ `null` = "phát hành ngay khi được duyệt" (C14) |

Không gọi `resubmitIfRejected`: đổi lịch không phải đổi nội dung.

#### C13.7. Ẩn, hiện, xóa

```java
    public Song hideSong(Long artistId, Long songId) {
        getArtist(artistId);
        Song song = getMySong(artistId, songId);
        if(song.getStatus() != SongStatus.APPROVED) {
            throw new IllegalArgumentException("Only approved songs can be hidden");
        }
        song.setStatus(SongStatus.HIDDEN);
        return songRepository.save(song);
    }

    public Song showSong(Long artistId, Long songId) {
        // ... ngược lại: chỉ HIDDEN → APPROVED, sai thì "Only hidden songs can be shown again"
    }

    public void deleteSong(Long artistId, Long songId) {
        getArtist(artistId);
        Song song = getMySong(artistId, songId);
        song.setStatus(SongStatus.DELETED);
        songRepository.save(song);
        fileStorageService.delete(song.getAudioUrl());
        fileStorageService.delete(song.getCoverUrl());
        fileStorageService.delete(song.getCanvasUrl());
    }
```

- Ẩn / hiện: chỉ đổi trạng thái, giữ nguyên lượt nghe, lịch phát hành.
- Xóa: **xóa mềm** (giữ dòng, đổi `DELETED`, mục 8.7) nhưng xóa thật cả 3 file trên ổ đĩa để giải phóng chỗ. Thứ tự: lưu database trước, xóa file sau. Nếu `save` lỗi (ví dụ 409) thì file còn nguyên, bài vẫn nghe được bình thường.

---

### C14. `service/AdminSongService.java` — duyệt, từ chối, gỡ bài

```java
@Service
public class AdminSongService {

    private static final int MAX_PAGE_SIZE = 50;
    private final SongRepository songRepository;

    // ... constructor

    public Page<Song> getSongs(SongStatus status, int page, int size) {
        int safePage = Math.max(page, 0);
        int safeSize = Math.min(Math.max(size, 1), MAX_PAGE_SIZE);
        Pageable pageable = PageRequest.of(safePage, safeSize, Sort.by(Sort.Direction.DESC, "createdAt"));
        if(status == null) {
            return songRepository.findByStatusNot(SongStatus.DELETED, pageable);
        }
        return songRepository.findByStatus(status, pageable);
    }
```

- Sắp theo ngày tạo mới nhất (Admin quan tâm bài mới gửi lên), khác người nghe sắp theo ngày phát hành.
- Không lọc → mọi bài trừ `DELETED`. Lọc `?status=DELETED` thì vẫn xem được bài đã xóa (để tra cứu).

```java
    public Song approveSong(Long songId) {
        Song song = getSong(songId);
        if(song.getStatus() != SongStatus.PENDING) {
            throw new IllegalArgumentException("Only pending songs can be approved");
        }
        User artist = song.getArtist();
        if(artist.getAccountStatus() != AccountStatus.ACTIVE || artist.getRole() != Role.ARTIST) {
            throw new IllegalArgumentException("Artist account is not active");
        }
        if(song.getReleaseAt() == null) {
            song.setReleaseAt(LocalDateTime.now());
        }
        song.setRejectReason(null);
        song.setStatus(SongStatus.APPROVED);
        return songRepository.save(song);
    }
```

| Dòng | Giải thích |
|---|---|
| Chỉ duyệt bài `PENDING` | |
| `song.getArtist()` | Quan hệ LAZY → chạy thêm 1 câu SQL ở đây (A3). Nghệ sĩ bị khóa / hạ role thì không duyệt |
| `releaseAt == null` → gán bây giờ | Bài không hẹn giờ → phát hành ngay lúc duyệt. Có hẹn giờ thì giữ nguyên, tới giờ tự phát hành (không cần ai làm gì: điều kiện `releaseAt <= :now` trong truy vấn tự đúng khi tới giờ) |
| `setRejectReason(null)` | Xóa lý do từ chối cũ (nếu bài từng bị từ chối rồi gửi lại) |

```java
    public Song rejectSong(Long songId, String reason) {
        Song song = getSong(songId);
        if(song.getStatus() != SongStatus.PENDING) {
            throw new IllegalArgumentException("Only pending songs can be rejected");
        }
        song.setStatus(SongStatus.REJECTED);
        song.setRejectReason(reason.trim());
        return songRepository.save(song);
    }

    public Song removeSong(Long songId, String reason) {
        Song song = getSong(songId);
        if(song.getStatus() != SongStatus.APPROVED && song.getStatus() != SongStatus.HIDDEN) {
            throw new IllegalArgumentException("Only approved songs can be removed");
        }
        song.setStatus(SongStatus.REJECTED);
        song.setRejectReason(reason.trim());
        return songRepository.save(song);
    }

    private Song getSong(Long songId) {
        Song song = songRepository.findById(songId)
                .orElseThrow(() -> new IllegalArgumentException("Song does not exist"));
        if(song.getStatus() == SongStatus.DELETED) {
            throw new IllegalArgumentException("Song does not exist");
        }
        return song;
    }
}
```

- **Từ chối** (bài chờ) và **gỡ** (bài đã duyệt / đang ẩn) cùng đưa bài về `REJECTED` kèm lý do, chỉ khác điều kiện đầu vào. Vì sao gỡ không dùng `DELETED`: mục 8.6.
- Admin dùng `findById` thường (không có `AndArtistId` như Artist): Admin được thao tác bài của mọi người. Bảo vệ "chỉ Admin" nằm ở `@PreAuthorize` của Controller (C20).

---

### C15. `service/LyricsService.java` — lời bài hát

#### C15.1. Hằng số và regex

```java
    private static final int MAX_LINES = 300;
    private static final int MAX_LINE_LENGTH = 200;
    private static final Pattern TIMED_LINE =
            Pattern.compile("^\\[(\\d{1,3}):(\\d{2})(?:[.:](\\d{1,3}))?\\](.*)$");
    private static final Pattern TAG_LINE = Pattern.compile("^\\[[a-zA-Z#]+:.*\\]$");
```

- `TIMED_LINE`: dòng có mốc thời gian (mổ xẻ ở A15.2).
- `TAG_LINE`: dòng thẻ thông tin kiểu `[ti:Hẹn Hò]`, `[ar:Mây Chiều]`, `[length:03:30]`: `[` + **chữ cái** (hoặc `#`) + `:` + gì cũng được + `]`. Dòng `[00:12.50]...` bắt đầu bằng số nên không khớp mẫu này.

Constructor nhận 4 bean: `SongLyricsRepository`, `SongRepository`, `UserRepository`, `SongService`.

#### C15.2. Các method public

```java
    public LyricsResponse getPublishedLyrics(Long songId) {
        Song song = songService.getPublishedSong(songId);
        return toResponse(song);
    }

    public LyricsResponse getMyLyrics(Long artistId, Long songId) {
        Song song = getMySong(artistId, songId);
        return toResponse(song);
    }

    public LyricsResponse saveLyrics(Long artistId, Long songId, String content) {
        getArtist(artistId);
        Song song = getMySong(artistId, songId);
        List<LyricLine> lines = parseLyrics(content, song);                             // ①
        SongLyrics lyrics = songLyricsRepository.findBySongId(songId).orElse(new SongLyrics()); // ②
        lyrics.setSong(song);
        lyrics.setContent(toContent(lines));                                             // ③
        SongLyrics saved = songLyricsRepository.save(lyrics);
        return toResponse(song, saved);
    }

    public void deleteLyrics(Long artistId, Long songId) {
        getArtist(artistId);
        getMySong(artistId, songId);
        SongLyrics lyrics = songLyricsRepository.findBySongId(songId)
                .orElseThrow(() -> new IllegalArgumentException("Song has no lyrics"));
        songLyricsRepository.delete(lyrics);
    }
```

| Điểm | Giải thích |
|---|---|
| Người nghe: `getPublishedLyrics` | Chỉ xem được lời của bài đang phát hành (dùng lại `SongService.getPublishedSong`) |
| Artist: `getMyLyrics` | Xem lời bài của mình ở mọi trạng thái (trừ đã xóa) |
| `getMySong`, `getArtist` | Viết lại riêng trong file này, giống hệt bản trong `ArtistSongService` (C13.1) |
| ① | Kiểm tra từng dòng (C15.3). Sai → 400, chưa ghi gì |
| ② `orElse(new SongLyrics())` | "Có thì sửa, chưa có thì tạo" (upsert). Đã có lời → lấy dòng cũ lên sửa (`save` → `UPDATE`); chưa có → tạo object mới (`save` → `INSERT`). Nhờ vậy 1 API `PUT` dùng cho cả thêm lẫn sửa |
| ③ | Lưu bản đã chuẩn hóa (C15.4), không lưu nguyên văn |
| `deleteLyrics` | Xóa thật dòng lời (`DELETE`), không phải xóa mềm: lời không có giá trị lịch sử cần giữ |
| Lưu / xóa lời không đổi trạng thái bài | Không gửi duyệt lại, kể cả bài đang `REJECTED` (mục 15.6) |

#### C15.3. `parseLyrics` — kiểm tra và tách từng dòng

```java
    private List<LyricLine> parseLyrics(String content, Song song) {
        long maxTimeMs = (song.getDurationSeconds() + 1) * 1000L;                      // ①
        List<LyricLine> lines = new ArrayList<>();
        int timedCount = 0;
        Long previousTimeMs = null;
        String[] rows = content.split("\\r?\\n");                                      // ②

        for(int i = 0; i < rows.length; i++) {
            int rowNumber = i + 1;                                                     // ③
            String row = rows[i].trim();
            if(row.isEmpty() || TAG_LINE.matcher(row).matches()) {
                continue;                                                              // ④
            }

            Matcher matcher = TIMED_LINE.matcher(row);
            Long timeMs = null;
            String text = row;
            if(matcher.matches()) {                                                    // ⑤
                int minutes = Integer.parseInt(matcher.group(1));
                int seconds = Integer.parseInt(matcher.group(2));
                String fraction = matcher.group(3) == null ? "" : matcher.group(3);
                int centiseconds = Integer.parseInt((fraction + "00").substring(0, 2));
                if(seconds >= 60) {
                    throw new IllegalArgumentException("Line " + rowNumber + ": invalid time, seconds must be 00 - 59");
                }
                timeMs = (minutes * 60L + seconds) * 1000 + centiseconds * 10L;
                text = matcher.group(4).trim();
                if(timeMs > maxTimeMs) {
                    throw new IllegalArgumentException("Line " + rowNumber + ": time is longer than the song");
                }
                if(previousTimeMs != null && timeMs <= previousTimeMs) {
                    throw new IllegalArgumentException(
                            "Line " + rowNumber + ": time must be greater than the previous line");
                }
                previousTimeMs = timeMs;
                timedCount++;
            }

            if(text.length() > MAX_LINE_LENGTH) {
                throw new IllegalArgumentException(
                        "Line " + rowNumber + ": must not exceed " + MAX_LINE_LENGTH + " characters");
            }
            lines.add(new LyricLine(timeMs, text));
        }

        if(lines.isEmpty()) {
            throw new IllegalArgumentException("Lyrics must not be empty");                         // ⑥
        }
        if(lines.size() > MAX_LINES) {
            throw new IllegalArgumentException("Lyrics must not exceed " + MAX_LINES + " lines");
        }
        if(timedCount > 0 && timedCount < lines.size()) {
            throw new IllegalArgumentException("Only " + timedCount + "/" + lines.size()
                    + " lines have a time. Either all lines must have a time or none");             // ⑦
        }
        return lines;
    }
```

| Bước | Giải thích |
|---|---|
| ① | Mốc thời gian lớn nhất cho phép = thời lượng bài + 1 giây (dư 1 giây cho sai số làm tròn) |
| ② `split("\\r?\\n")` | Tách thành từng dòng. `\r?\n` khớp cả kiểu xuống dòng Windows (`\r\n`) lẫn Linux / Mac (`\n`) |
| ③ `rowNumber` | Số dòng tính cả dòng trống và dòng thẻ → khớp đúng số dòng người dùng thấy trong ô soạn thảo, báo lỗi "Line 7" là họ tìm được ngay |
| ④ | Bỏ qua dòng trống và dòng thẻ thông tin |
| ⑤ | Dòng có mốc thời gian: tách phút, giây, phần lẻ. Phần lẻ chuẩn hóa về 2 chữ số (phần trăm giây): `"5"` → `"500"` → `"50"` (= 0,50 giây); `"123"` → `"12"`. Rồi tính ra mili giây. Kiểm tra: giây < 60, không vượt thời lượng bài, tăng dần so với dòng trước |
| Dòng không có mốc | `timeMs` giữ `null`, `text` là cả dòng |
| `text` rỗng được phép | Dòng `[01:30.00]` không chữ = đoạn nhạc không lời |
| ⑥ | Toàn dòng trống / dòng thẻ → không còn gì → lỗi |
| ⑦ | Hoặc tất cả dòng có mốc, hoặc không dòng nào. Lẫn lộn → báo rõ bao nhiêu dòng có mốc |

Ví dụ tính: `[01:02.5]Điệp khúc` → phút 1, giây 2, phần lẻ `"5"` → 50 phần trăm giây → (1 × 60 + 2) × 1000 + 50 × 10 = 62.500 ms.

#### C15.4. Chuẩn hóa và trả về

```java
    private String toContent(List<LyricLine> lines) {
        StringBuilder builder = new StringBuilder();
        for(LyricLine line : lines) {
            if(builder.length() > 0) {
                builder.append("\n");
            }
            if(line.getTimeMs() != null) {
                builder.append(formatTime(line.getTimeMs()));
                if(!line.getText().isEmpty()) {
                    builder.append(" ");
                }
            }
            builder.append(line.getText());
        }
        return builder.toString();
    }

    private String formatTime(long timeMs) {
        long minutes = timeMs / 60000;
        long seconds = (timeMs / 1000) % 60;
        long centiseconds = (timeMs % 1000) / 10;
        return String.format("[%02d:%02d.%02d]", minutes, seconds, centiseconds);
    }
```

- `StringBuilder`: ghép chuỗi nhiều lần cho nhanh (cộng chuỗi bằng `+` trong vòng lặp tạo ra rất nhiều chuỗi tạm).
- Ghép lại thành dạng chuẩn: mỗi dòng `[mm:ss.cc] chữ`, ngăn bằng `\n`, đã bỏ dòng trống và dòng thẻ.
- `formatTime(62500)` → phút `62500 / 60000 = 1`, giây `62 % 60 = 2`, phần trăm giây `500 / 10 = 50` → `[01:02.50]`. `%` là phép lấy dư; `%02d` = số nguyên đủ 2 chữ số, thiếu thêm 0.

```java
    private LyricsResponse toResponse(Song song) {
        SongLyrics lyrics = songLyricsRepository.findBySongId(song.getId()).orElse(null);
        return toResponse(song, lyrics);
    }

    private LyricsResponse toResponse(Song song, SongLyrics lyrics) {
        if(lyrics == null) {
            return new LyricsResponse(song.getId(), false, "", new ArrayList<>(), null);
        }
        List<LyricLine> lines = parseLyrics(lyrics.getContent(), song);
        boolean synced = lines.get(0).getTimeMs() != null;
        return new LyricsResponse(song.getId(), synced, lyrics.getContent(), lines, lyrics.getUpdatedAt());
    }
```

- Bài chưa có lời → 200 với `content = ""`, `lines = []` (không phải lỗi 404): frontend chỉ cần ẩn ô lời.
- Đọc ra thì tách lại từ chữ đã lưu bằng chính `parseLyrics`. `synced` = dòng đầu có mốc thời gian không (luật ⑦ đảm bảo dòng đầu đại diện được cho tất cả).

---

### C16. `client/RecommendClient.java` — gọi sang service Python

Package `client/` = các class **gọi ra ngoài** (ngược với `controller/` là nơi nhận vào).

```java
@Component
public class RecommendClient {

    private final RestClient restClient;

    public RecommendClient(@Value("${app.recommend.base-url:http://127.0.0.1:8000}") String baseUrl,
                           @Value("${app.recommend.timeout-ms:3000}") long timeoutMs) {
        SimpleClientHttpRequestFactory requestFactory = new SimpleClientHttpRequestFactory();
        requestFactory.setConnectTimeout(Duration.ofMillis(timeoutMs));
        requestFactory.setReadTimeout(Duration.ofMillis(timeoutMs));
        this.restClient = RestClient.builder()
                .baseUrl(baseUrl)
                .requestFactory(requestFactory)
                .build();
    }

    public List<Long> similarSongs(Long songId, int topN) {
        return post("/recommend", Map.of("song_id", songId, "top_n", topN));
    }

    public List<Long> artistSongs(Long songId, int topN) {
        return post("/recommend/artist", Map.of("song_id", songId, "top_n", topN));
    }

    public List<Long> genreSongs(List<Long> genreIds, int topN) {
        return post("/recommend/genres", Map.of("genre_ids", genreIds, "top_n", topN));
    }

    public List<Long> playlistSongs(List<Long> songIds, int topN) {
        return post("/recommend/playlist", Map.of("song_ids", songIds, "top_n", topN));
    }

    private List<Long> post(String path, Map<String, Object> body) {
        RecommendApiResponse response = restClient.post()
                .uri(path)
                .contentType(MediaType.APPLICATION_JSON)
                .body(body)
                .retrieve()
                .body(RecommendApiResponse.class);
        if (response == null) {
            return List.of();
        }
        return response.getSongIds();
    }
}
```

| Code | Giải thích |
|---|---|
| `${app.recommend.base-url:http://127.0.0.1:8000}` | Cú pháp `${khóa:giá trị mặc định}`: file cấu hình không có khóa này thì dùng giá trị sau dấu `:`. Nhờ vậy thiếu khóa vẫn khởi động được (khác `app.jwt.secret` không có mặc định) |
| `SimpleClientHttpRequestFactory` + 2 timeout | Kết nối quá 3 giây, hoặc kết nối được nhưng chờ trả lời quá 3 giây → bỏ cuộc, ném lỗi (A14.3) |
| `RestClient.builder()...build()` | Tạo 1 lần trong constructor, dùng lại cho mọi lần gọi |
| 4 method public | Mỗi method = 1 API của service Python. Hiện chỉ `genreSongs` được dùng; 3 cái còn lại để dành (mục 16.5) |
| `Map.of("genre_ids", ..., "top_n", ...)` | Body JSON, tên khóa kiểu Python (A14.4) |
| `post(...)` | Gửi và nhận (A14.2). Python trả body rỗng → `null` → đổi thành danh sách rỗng |
| Không tự bắt lỗi ở đây | Lỗi mạng / timeout / 5xx bay lên cho `RecommendationService` quyết định cách xử lý (C17). Client chỉ lo gọi, không lo nghiệp vụ |

---

### C17. `service/RecommendationService.java` — 3 kiểu gợi ý

#### C17.1. Hằng số và hàm phụ trợ

```java
    private static final int MAX_LIMIT = 20;
    private static final int MAX_GENRES = 10;
    private static final int SAME_ARTIST_LIMIT = 3;
    private static final int CANDIDATE_POOL = 50;

    private int safeLimit(int limit) {
        return Math.min(Math.max(limit, 1), MAX_LIMIT);
    }

    private Pageable topByPlayCount(int size) {
        return PageRequest.of(0, size, Sort.by(Sort.Order.desc("playCount"), Sort.Order.desc("id")));
    }

    private Song findPublishedSong(Long songId) {
        return songRepository.findPublishedById(songId, LocalDateTime.now())
                .orElseThrow(() -> new IllegalArgumentException("Song does not exist"));
    }
```

- `topByPlayCount`: mẹo "top N" bằng phân trang (A5.5).
- `CANDIDATE_POOL = 50`: mỗi bước lấy bể ứng viên 50 bài phổ biến nhất rồi mới lọc trong Java (mục 16.1).

```java
    private void addSongs(List<Song> result, List<Song> candidates, Set<Long> skipIds,
                          Long skipArtistId, int maxSize) {
        for (Song candidate : candidates) {
            if (result.size() >= maxSize) {
                break;                                           // đủ rồi → dừng
            }
            if (skipIds.contains(candidate.getId())) {
                continue;                                        // bài cần bỏ qua → xét bài sau
            }
            if (candidate.getArtist().getId().equals(skipArtistId)) {
                continue;                                        // bài của nghệ sĩ cần tránh
            }
            result.add(candidate);
            skipIds.add(candidate.getId());                      // đã lấy → lần sau không lấy lại
        }
    }

    private List<Song> sameGenreFirst(List<Song> songs, Song seed) {
        List<Song> sameGenre = new ArrayList<>();
        List<Song> otherGenre = new ArrayList<>();
        for (Song song : songs) {
            if (isSameGenre(song, seed)) {
                sameGenre.add(song);
            } else {
                otherGenre.add(song);
            }
        }
        sameGenre.addAll(otherGenre);
        return sameGenre;
    }
```

- `addSongs`: "thêm ứng viên vào kết quả cho tới khi đủ `maxSize`, bỏ qua bài trong `skipIds` và bài của `skipArtistId`". `break` = thoát hẳn vòng lặp; `continue` = bỏ qua phần tử này, sang phần tử kế.
- `skipArtistId` truyền `null` → `.equals(null)` luôn `false` → không tránh nghệ sĩ nào.
- `sameGenreFirst`: chia 2 rổ (cùng thể loại / khác), nối rổ 2 vào sau rổ 1. Thứ tự lượt nghe trong mỗi rổ được giữ nguyên.
- `isSameGenre`: bài nào không có thể loại thì coi như khác thể loại.

#### C17.2. `getSimilarSongs` — gợi ý phát tiếp

```java
    public List<SongResponse> getSimilarSongs(Long songId, int limit, List<Long> excludeIds) {
        Song song = findPublishedSong(songId);
        int safeLimit = safeLimit(limit);
        LocalDateTime now = LocalDateTime.now();
        Long artistId = song.getArtist().getId();

        Set<Long> skipIds = new HashSet<>();
        skipIds.add(songId);
        if (excludeIds != null) {
            for (Long excludeId : excludeIds) {
                if (excludeId != null) {
                    skipIds.add(excludeId);
                }
            }
        }

        List<Song> result = new ArrayList<>();

        // BƯỚC 1: cùng nghệ sĩ, tối đa 3 bài
        List<Song> artistSongs = songRepository.findPublishedByArtist(
                artistId, now, topByPlayCount(CANDIDATE_POOL)).getContent();
        int sameArtistLimit = Math.min(SAME_ARTIST_LIMIT, safeLimit);
        addSongs(result, sameGenreFirst(artistSongs, song), skipIds, null, sameArtistLimit);
        for (Song artistSong : artistSongs) {
            skipIds.add(artistSong.getId());
        }

        // BƯỚC 2: cùng thể loại, nghệ sĩ khác
        if (result.size() < safeLimit && song.getGenre() != null) {
            List<Song> genreSongs = songRepository.findPublishedByGenre(
                    song.getGenre().getId(), now, topByPlayCount(CANDIDATE_POOL)).getContent();
            addSongs(result, genreSongs, skipIds, artistId, safeLimit);
        }

        // BƯỚC 3: bài phổ biến bất kỳ
        if (result.size() < safeLimit) {
            List<Song> popularSongs = songRepository.findPublished(
                    now, topByPlayCount(CANDIDATE_POOL)).getContent();
            addSongs(result, popularSongs, skipIds, artistId, safeLimit);
        }

        return toResponses(result);
    }
```

Thuật toán và ví dụ cụ thể: mục 16.2. Điểm code đáng chú ý:

- `skipIds` là `Set` (tra "có trong tập không" rất nhanh) và lớn dần qua từng bước: bài gốc + `excludeIds` → bài đã chọn → mọi bài của nghệ sĩ gốc (sau bước 1) → ...
- Sau bước 1, mọi bài trong `artistSongs` bị đưa vào `skipIds` (kể cả bài không được chọn), để bước 2, 3 không "lọt" thêm bài của nghệ sĩ này. Bước 2, 3 còn truyền thêm `skipArtistId = artistId` để chặn cả bài của nghệ sĩ này nằm ngoài bể 50 bài.
- `findPublishedByArtist` lấy cả bài nghệ sĩ được feat (C5.3), nên "cùng nghệ sĩ" gồm cả bài họ góp giọng.

#### C17.3. `getArtistSongs` — thêm từ nghệ sĩ này

```java
    public List<SongResponse> getArtistSongs(Long songId, int limit) {
        Song song = findPublishedSong(songId);
        int safeLimit = safeLimit(limit);
        List<Song> artistSongs = songRepository.findPublishedByArtist(
                song.getArtist().getId(), LocalDateTime.now(), topByPlayCount(CANDIDATE_POOL)).getContent();
        Set<Long> skipIds = new HashSet<>();
        skipIds.add(songId);
        List<Song> result = new ArrayList<>();
        addSongs(result, sameGenreFirst(artistSongs, song), skipIds, null, safeLimit);
        if (result.isEmpty()) {
            result = topSongsSameGenre(song, safeLimit);
        }
        return toResponses(result);
    }

    private List<Song> topSongsSameGenre(Song song, int limit) {
        Pageable top = topByPlayCount(limit + 1);
        LocalDateTime now = LocalDateTime.now();
        List<Song> candidates;
        if (song.getGenre() != null) {
            candidates = songRepository.findPublishedByGenre(song.getGenre().getId(), now, top).getContent();
        } else {
            candidates = songRepository.findPublished(now, top).getContent();
        }
        return excludeAndLimit(candidates, song.getId(), limit);
    }

    private List<Song> excludeAndLimit(List<Song> songs, Long excludeId, int limit) {
        return songs.stream()
                .filter(song -> !song.getId().equals(excludeId))
                .limit(limit)
                .toList();
    }
```

- Nghệ sĩ không còn bài nào khác → dự phòng bằng bài phổ biến cùng thể loại (mục 16.3).
- `limit + 1`: lấy dư 1 bài, phòng trường hợp chính bài gốc nằm trong danh sách và bị loại → vẫn đủ `limit`.
- `stream().filter(...).limit(...).toList()`: "băng chuyền" (`docs/user.md` A5.11): lọc bỏ bài gốc → cắt còn tối đa `limit` → gom lại thành danh sách.

#### C17.4. `getGenreSongs` — gợi ý theo thể loại (có gọi Python)

```java
    public List<SongResponse> getGenreSongs(List<Long> genreIds, int limit) {
        if (genreIds == null || genreIds.isEmpty()) {
            throw new IllegalArgumentException("Genre ids are required");
        }
        List<Long> cleanGenreIds = genreIds.stream()
                .filter(Objects::nonNull)
                .distinct()
                .toList();
        if (cleanGenreIds.isEmpty()) {
            throw new IllegalArgumentException("Genre ids are required");
        }
        if (cleanGenreIds.size() > MAX_GENRES) {
            throw new IllegalArgumentException("At most " + MAX_GENRES + " genres are allowed");
        }
        int safeLimit = safeLimit(limit);
        int askCount = safeLimit * 2;
        List<Long> ids = askPython("genres", () -> recommendClient.genreSongs(cleanGenreIds, askCount)); // ①
        List<Song> songs = loadPublishedInOrder(ids, null, safeLimit);                                  // ②
        if (songs.isEmpty()) {
            songs = topSongsInGenres(cleanGenreIds, safeLimit);                                          // ③
        }
        return toResponses(songs);
    }

    private List<Long> askPython(String apiName, Supplier<List<Long>> call) {
        try {
            return call.get();
        } catch (RestClientException e) {
            log.warn("Recommend service error ({}): {}", apiName, e.getMessage());
            return List.of();
        }
    }
```

| Phần | Giải thích |
|---|---|
| `filter(Objects::nonNull).distinct()` | Bỏ ô `null`, bỏ trùng (`[5, 5, 24]` → `[5, 24]`) |
| `askCount = safeLimit * 2` | Xin Python gấp đôi: 1 số id Python trả có thể là bài đã bị ẩn / gỡ |
| ① `askPython(..., () -> ...)` | Truyền cả việc gọi vào dưới dạng lambda. `Supplier<List<Long>>` = "1 hàm không tham số, trả về `List<Long>`"; `call.get()` mới thật sự chạy nó. Viết vậy để bọc `try / catch` dùng chung cho mọi lần gọi Python sau này |
| `catch (RestClientException e)` | Mọi lỗi gọi HTTP → log `WARN` + danh sách rỗng (A14.3) |
| ② | Lọc id Python trả: chỉ giữ bài đang phát hành, giữ đúng thứ tự Python xếp |
| ③ | Không còn bài nào → dự phòng: bài phổ biến nhất trong các thể loại đó |

```java
    private List<Song> loadPublishedInOrder(List<Long> ids, Long excludeId, int limit) {
        if (ids.isEmpty()) {
            return List.of();
        }
        Map<Long, Song> songsById = new HashMap<>();
        for (Song song : songRepository.findPublishedByIds(ids, LocalDateTime.now())) {
            songsById.put(song.getId(), song);
        }
        List<Song> result = new ArrayList<>();
        for (Long id : new LinkedHashSet<>(ids)) {
            if (id.equals(excludeId)) {
                continue;
            }
            Song song = songsById.get(id);
            if (song == null) {
                continue;
            }
            result.add(song);
            if (result.size() == limit) {
                break;
            }
        }
        return result;
    }

    private List<Song> topSongsInGenres(List<Long> genreIds, int limit) {
        LocalDateTime now = LocalDateTime.now();
        List<Song> candidates = new ArrayList<>();
        for (Long genreId : genreIds) {
            candidates.addAll(songRepository.findPublishedByGenre(genreId, now, topByPlayCount(limit)).getContent());
        }
        candidates.sort(Comparator.comparing(Song::getPlayCount).reversed());
        return excludeAndLimit(candidates, null, limit);
    }
```

- `loadPublishedInOrder`: cùng kỹ thuật với lịch sử nghe (C12): lấy 1 lần bằng `IN`, tra bằng `HashMap`, duyệt theo thứ tự gốc. `LinkedHashSet` = tập hợp bỏ trùng mà vẫn giữ thứ tự (Python lỡ trả trùng id thì chỉ lấy 1).
- `topSongsInGenres`: mỗi thể loại lấy top `limit` bài, gộp lại, sắp lại theo lượt nghe giảm dần (`reversed()`), cắt còn `limit`.

```java
    private List<SongResponse> toResponses(List<Song> songs) {
        return songs.stream()
                .map(SongMapper::toSongResponse)
                .toList();
    }
```

Service này trả thẳng **DTO** (`List<SongResponse>`), khác các service khác trả Entity rồi để Controller đổi. Lý do: kết quả gợi ý luôn chỉ có 1 dạng cho người nghe.

---

### C18. `SongController` và `GenreController` — cửa ngõ của người nghe

```java
@RestController
@RequestMapping("/api/songs")
public class SongController {

    private final SongService songService;

    // ... constructor

    @GetMapping
    public ResponseEntity<PageResponse<SongResponse>> getSongs(
            @RequestParam(required = false) Long genreId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        return ResponseEntity.ok(SongMapper.toPageResponse(
                songService.getPublishedSongs(genreId, page, size), SongMapper::toSongResponse));
    }

    @GetMapping("/search")
    public ResponseEntity<PageResponse<SongResponse>> searchSongs(
            @RequestParam(defaultValue = "") String keyword,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        return ResponseEntity.ok(SongMapper.toPageResponse(
                songService.searchSongs(keyword, page, size), SongMapper::toSongResponse));
    }

    @GetMapping("/{songId}")
    public ResponseEntity<SongResponse> getSong(@PathVariable Long songId) {
        return ResponseEntity.ok(SongMapper.toSongResponse(songService.getPublishedSong(songId)));
    }

    @PostMapping("/{songId}/play")
    public ResponseEntity<Map<String, String>> play(Authentication authentication,
                                                    @PathVariable Long songId) {
        songService.play(songId, authentication.getName());
        return ResponseEntity.ok(Map.of("message", "Play recorded"));
    }

    @GetMapping("/artists/{artistId}")
    public ResponseEntity<ArtistSongsResponse> getArtistPage(
            @PathVariable Long artistId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        User artist = songService.getArtist(artistId);
        PageResponse<SongResponse> songs = SongMapper.toPageResponse(
                songService.getArtistSongs(artistId, page, size), SongMapper::toSongResponse);
        return ResponseEntity.ok(new ArtistSongsResponse(
                artist.getId(), artist.getArtistName(), artist.getBio(), artist.getAvatarUrl(), songs));
    }
}
```

| Code | Giải thích |
|---|---|
| `@GetMapping` (không có đường dẫn) | Xử lý đúng `GET /api/songs` |
| `@RequestParam(required = false) Long genreId` | Lấy tham số sau dấu `?`: `/api/songs?genreId=7`. `required = false` = được bỏ trống → `null` |
| `@RequestParam(defaultValue = "0") int page` | Không gửi → dùng mặc định. Viết `"0"` (chuỗi) vì mọi thứ trên URL đều là chữ, Spring tự đổi sang `int`. Gửi `page=abc` → 400 `Invalid parameter: page` |
| `@RequestParam` khác `@PathVariable` | `@PathVariable`: nằm trong đường dẫn (`/api/songs/12`). `@RequestParam`: nằm sau dấu `?` (`/api/songs?page=2`) |
| `SongMapper.toPageResponse(..., SongMapper::toSongResponse)` | Đổi `Page<Song>` thành `PageResponse<SongResponse>` (C9) |
| `/{songId}` và `/search` cùng là `GET /api/songs/<gì đó>` | Spring ưu tiên đường dẫn viết cố định (`/search`) hơn đường dẫn có biến (`/{songId}`), nên `/api/songs/search` không bị hiểu nhầm là bài có id "search" |
| `play` cần `Authentication` | Lấy email người nghe để chống đếm trùng và ghi lịch sử |
| `getArtistPage` | Controller tự ghép 2 kết quả (thông tin nghệ sĩ + 1 trang bài) thành `ArtistSongsResponse`. `getArtist` chạy trước: nghệ sĩ không hợp lệ thì 400, không tốn công lấy bài |

Mọi API dưới `/api/songs` **phải đăng nhập** (mọi role, mục 18.1): `SecurityConfig` chỉ mở `/api/auth/**` và `/uploads/**`.

```java
@RestController
@RequestMapping("/api/genres")
public class GenreController {

    private final SongService songService;

    // ... constructor

    @GetMapping
    public ResponseEntity<List<GenreResponse>> getGenres() {
        List<GenreResponse> result = songService.getGenres()
                .stream()
                .map(SongMapper::toGenreResponse)
                .toList();
        return ResponseEntity.ok(result);
    }
}
```

Controller riêng cho đường dẫn `/api/genres`, nhưng dùng lại `SongService` (không tạo `GenreService` riêng chỉ để chứa 1 dòng). `.toList()` là cách viết gọn của `.collect(Collectors.toList())` (Java 16+).

---

### C19. `controller/ArtistSongController.java` — cửa ngõ của nghệ sĩ

```java
@PreAuthorize("hasRole('ARTIST')")
@RestController
@RequestMapping("/api/artist")
@Validated
public class ArtistSongController {

    private final ArtistSongService artistSongService;
    private final UserService userService;

    // ... constructor

    private Long me(Authentication authentication) {
        return userService.getByEmail(authentication.getName()).getId();
    }

    @PostMapping(value = "/songs", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<SongManageResponse> uploadSong(Authentication authentication,
                                                         @Valid @ModelAttribute UploadSongRequest request) {
        Song song = artistSongService.uploadSong(
                me(authentication),
                request.getTitle(),
                request.getGenreId(),
                request.getAudio(),
                request.getCover(),
                request.getFeaturedArtistIds(),
                request.getReleaseAt());
        return ResponseEntity.ok(SongMapper.toManageResponse(song));
    }

    @PutMapping(value = "/songs/{songId}/cover", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<SongManageResponse> updateCover(Authentication authentication,
                                                          @PathVariable Long songId,
                                                          @RequestParam("cover") MultipartFile cover) {
        Song song = artistSongService.updateCover(me(authentication), songId, cover);
        return ResponseEntity.ok(SongMapper.toManageResponse(song));
    }

    @PutMapping("/songs/{songId}/release")
    public ResponseEntity<SongManageResponse> updateRelease(Authentication authentication,
                                                            @PathVariable Long songId,
                                                            @RequestBody UpdateReleaseRequest request) {
        Song song = artistSongService.updateReleaseSchedule(
                me(authentication), songId, request.getReleaseAt());
        return ResponseEntity.ok(SongMapper.toManageResponse(song));
    }

    // ... getMySongs, searchArtists, updateSong, updateCanvas, removeCanvas,
    //     hideSong, showSong, deleteSong: cùng 1 khuôn
}
```

| Code | Giải thích |
|---|---|
| `@PreAuthorize("hasRole('ARTIST')")` trên class | Chỉ ARTIST. USER và cả ADMIN đều bị 403 (Admin không đăng bài được, mục 18.1) |
| `@Validated` | Bật kiểm tra nhãn đặt thẳng lên tham số (ví dụ `@RequestParam @NotBlank String keyword`). Hiện chưa tham số nào dùng kiểu đó nên chưa có tác dụng; giữ lại cho sau này. Khác `@Valid` (kiểm tra bên trong 1 DTO) |
| `me(authentication)` | Email trong token → id nghệ sĩ. Không bao giờ lấy id nghệ sĩ từ request: không ai giả làm nghệ sĩ khác được |
| `@Valid @ModelAttribute UploadSongRequest` | Nhận form-data có file (A11) |
| `request.getXxx()` truyền từng giá trị vào Service | Service không phụ thuộc DTO của tầng web (dễ gọi lại từ chỗ khác, dễ test) |
| `@RequestParam("cover") MultipartFile cover` | Đổi ảnh bìa: form-data chỉ 1 ngăn tên `cover` (canvas là ngăn `canvas`). Thiếu ngăn → 400 `File is required` |
| `@RequestBody UpdateReleaseRequest` không có `@Valid` | DTO không có nhãn kiểm tra nào, `null` là hợp lệ (C7.2) |
| Mọi API trả `SongManageResponse` | Artist thấy đủ trạng thái, lý do bị từ chối... của bài mình |

Bảng 11 API (tiền tố `/api/artist`):

| API | Gọi | Body |
|---|---|---|
| `POST /songs` | `uploadSong` | form-data |
| `GET /songs` | `getMySongs` | |
| `GET /search-artists?keyword=` | `searchArtists` | |
| `PUT /songs/{songId}` | `updateSong` | JSON `UpdateSongRequest` |
| `PUT /songs/{songId}/cover` | `updateCover` | form-data `cover` |
| `PUT /songs/{songId}/canvas` | `updateCanvas` | form-data `canvas` |
| `DELETE /songs/{songId}/canvas` | `removeCanvas` | |
| `PUT /songs/{songId}/release` | `updateReleaseSchedule` | JSON `UpdateReleaseRequest` |
| `PUT /songs/{songId}/hide` | `hideSong` | |
| `PUT /songs/{songId}/show` | `showSong` | |
| `DELETE /songs/{songId}` | `deleteSong` | |

Lời bài hát của Artist nằm ở `LyricsController` (C21), không ở đây.

---

### C20. `controller/AdminSongController.java` — cửa ngõ của Admin

```java
@PreAuthorize("hasRole('ADMIN')")
@RestController
@RequestMapping("/api/admin/songs")
public class AdminSongController {

    private final AdminSongService adminSongService;

    // ... constructor

    @GetMapping
    public ResponseEntity<PageResponse<SongManageResponse>> getSongs(
            @RequestParam(required = false) SongStatus status,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        return ResponseEntity.ok(SongMapper.toPageResponse(
                adminSongService.getSongs(status, page, size),
                SongMapper::toManageResponse));
    }

    @PutMapping("/{songId}/approve")
    public ResponseEntity<SongManageResponse> approveSong(@PathVariable Long songId) {
        return ResponseEntity.ok(SongMapper.toManageResponse(adminSongService.approveSong(songId)));
    }

    @PutMapping("/{songId}/reject")
    public ResponseEntity<SongManageResponse> rejectSong(@PathVariable Long songId,
                                                         @Valid @RequestBody RejectSongRequest request) {
        return ResponseEntity.ok(SongMapper.toManageResponse(
                adminSongService.rejectSong(songId, request.getReason())));
    }

    @PutMapping("/{songId}/remove")
    public ResponseEntity<SongManageResponse> removeSong(@PathVariable Long songId,
                                                         @Valid @RequestBody RejectSongRequest request) {
        return ResponseEntity.ok(SongMapper.toManageResponse(
                adminSongService.removeSong(songId, request.getReason())));
    }
}
```

- `@RequestParam(required = false) SongStatus status`: Spring tự đổi chữ `PENDING` thành enum. Viết thường (`pending`) hoặc sai → 400 `Invalid parameter: status`.
- Cùng 1 DTO `RejectSongRequest` cho cả từ chối và gỡ (đều cần lý do).
- `toPageResponse(..., SongMapper::toManageResponse)`: cùng method phân trang với người nghe, chỉ khác hàm đổi (A16.3).

---

### C21. `LyricsController`, `RecommendationController`, `ListeningHistoryController`

Ba Controller này không có `@RequestMapping` trên class: đường dẫn đầy đủ ghi trên từng method, vì các API của chúng nằm rải ở nhiều tiền tố khác nhau.

#### C21.1. `LyricsController`

```java
@RestController
public class LyricsController {

    // ... field LyricsService, UserService + constructor + hàm me(authentication)

    @GetMapping("/api/songs/{songId}/lyrics")
    public ResponseEntity<LyricsResponse> getLyrics(@PathVariable Long songId) {
        return ResponseEntity.ok(lyricsService.getPublishedLyrics(songId));
    }

    @PreAuthorize("hasRole('ARTIST')")
    @GetMapping("/api/artist/songs/{songId}/lyrics")
    public ResponseEntity<LyricsResponse> getMyLyrics(Authentication authentication,
                                                      @PathVariable Long songId) {
        return ResponseEntity.ok(lyricsService.getMyLyrics(me(authentication), songId));
    }

    @PreAuthorize("hasRole('ARTIST')")
    @PutMapping("/api/artist/songs/{songId}/lyrics")
    public ResponseEntity<LyricsResponse> saveLyrics(Authentication authentication,
                                                     @PathVariable Long songId,
                                                     @Valid @RequestBody LyricsRequest request) {
        LyricsResponse response = lyricsService.saveLyrics(me(authentication), songId, request.getContent());
        return ResponseEntity.ok(response);
    }

    @PreAuthorize("hasRole('ARTIST')")
    @DeleteMapping("/api/artist/songs/{songId}/lyrics")
    public ResponseEntity<Map<String, String>> deleteLyrics(Authentication authentication,
                                                            @PathVariable Long songId) {
        lyricsService.deleteLyrics(me(authentication), songId);
        return ResponseEntity.ok(Map.of("message", "Lyrics have been deleted"));
    }
}
```

`@PreAuthorize` đặt **trên từng method** (không phải trên class): API xem lời của người nghe thì ai đăng nhập cũng gọi được, 3 API còn lại chỉ ARTIST. Gom vào 1 Controller vì cùng 1 chủ đề (lời bài hát).

#### C21.2. `RecommendationController`

```java
@RestController
public class RecommendationController {

    // ... field RecommendationService + constructor

    @GetMapping("/api/songs/{songId}/recommendations")
    public ResponseEntity<List<SongResponse>> getSimilarSongs(@PathVariable Long songId,
                                                              @RequestParam(defaultValue = "5") int limit,
                                                              @RequestParam(required = false) List<Long> excludeIds) {
        return ResponseEntity.ok(recommendationService.getSimilarSongs(songId, limit, excludeIds));
    }

    @GetMapping("/api/songs/{songId}/recommendations/artist")
    public ResponseEntity<List<SongResponse>> getArtistSongs(@PathVariable Long songId,
                                                             @RequestParam(defaultValue = "5") int limit) {
        return ResponseEntity.ok(recommendationService.getArtistSongs(songId, limit));
    }

    @GetMapping("/api/recommendations/genres")
    public ResponseEntity<List<SongResponse>> getGenreSongs(@RequestParam(required = false) List<Long> genreIds,
                                                            @RequestParam(defaultValue = "10") int limit) {
        return ResponseEntity.ok(recommendationService.getGenreSongs(genreIds, limit));
    }
}
```

- `@RequestParam List<Long> excludeIds`: nhận danh sách trên URL, viết lặp (`?excludeIds=1&excludeIds=2`) hoặc dấu phẩy (`?excludeIds=1,2`).
- `genreIds` để `required = false` để **Service tự báo lỗi** bằng câu dễ hiểu `Genre ids are required`, thay vì lỗi mặc định khó hiểu của Spring khi thiếu tham số bắt buộc.

#### C21.3. `ListeningHistoryController`

```java
@RestController
@RequestMapping("/api/users/me/history")
public class ListeningHistoryController {

    // ... field ListeningHistoryService, UserService + constructor

    @GetMapping
    public ResponseEntity<List<ListeningHistoryResponse>> getMyHistory(Authentication authentication) {
        Long userId = userService.getByEmail(authentication.getName()).getId();
        return ResponseEntity.ok(listeningHistoryService.getRecentSongs(userId));
    }
}
```

Đường dẫn nằm dưới `/api/users/me/...` (giống các API "của tôi" trong module User), nhưng code thuộc module Song.

---

### C22. Theo dấu: đăng bài → duyệt → nghe

Ghép mọi thứ lại qua 1 câu chuyện, mỗi bước chỉ ra code nào chạy, câu SQL / lệnh Redis / MongoDB nào được gửi đi. (Phần "đi qua các filter" giống hệt `docs/user.md` C25, ở đây viết gọn.)

#### Bước 1 — Mây Chiều (ARTIST, id 3) đăng bài

```http
POST /api/artist/songs
Authorization: Bearer <token của Mây>
Content-Type: multipart/form-data; boundary=...

title = Chiều Mưa
genreId = 5
audio = chieu-mua.mp3        (4,8 MB)
cover = bia.jpg              (300 KB)
featuredArtistIds = 9
releaseAt = 2026-12-24T20:00:00
```

```text
① Tomcat đọc form-data, lưu tạm các file (file > 100 MB → dừng ở đây, 413)
② JwtAuthenticationFilter: token hợp lệ → "mây@... , ROLE_ARTIST"
   RateLimitFilter: Redis INCR rate:user:may@gmail.com
③ AuthorizationFilter: /api/artist/** cần đăng nhập ✔
④ @PreAuthorize("hasRole('ARTIST')") ✔
⑤ Spring điền UploadSongRequest qua setter (A11.1), @Valid: title ✔, genreId ✔, audio ✔, 1 feat ✔
⑥ me(): SELECT * FROM users WHERE email = 'may@gmail.com'                       → id 3
⑦ ArtistSongService.uploadSong (C13.2)
   getArtist(3):            SELECT * FROM users WHERE id = 3                   → ARTIST, ACTIVE ✔
   checkFutureTime:         24/12 20:00 sau bây giờ ✔
   loadFeaturedArtists:     SELECT * FROM users WHERE id IN (9)                → ARTIST, ACTIVE ✔
   getGenre(5):             SELECT * FROM genres WHERE id = 5                  → Ballad ✔
   saveAudio:               ghi uploads/songs/audio/7b1e...c4.mp3
   getAudioDuration:        mp3agic đọc file → 214 giây
   saveImage:               kiểm tra chữ ký JPG → ghi uploads/songs/covers/a90f...11.jpg
   save(song):
     INSERT INTO songs (artist_id, genre_id, title, audio_url, cover_url, duration_seconds,
                        play_count, status, release_at, created_at, updated_at, version, ...)
            VALUES (3, 5, 'Chiều Mưa', '/uploads/songs/audio/7b1e...c4.mp3', '/uploads/songs/covers/a90f...11.jpg',
                    214, 0, 'PENDING', '2026-12-24 20:00:00', <bây giờ>, <bây giờ>, 0, ...)   → id 40
     INSERT INTO song_featured_artists (song_id, artist_id) VALUES (40, 9)
⑧ SongMapper.toManageResponse: đọc nghệ sĩ, feat, thể loại (đã có sẵn trong bộ nhớ của request)
⑨ 200 + JSON SongManageResponse: status "PENDING", released false, ...
```

#### Bước 2 — Admin duyệt

```http
PUT /api/admin/songs/40/approve
Authorization: Bearer <token Admin>
```

```text
@PreAuthorize("hasRole('ADMIN')") ✔
AdminSongService.approveSong(40) (C14)
  SELECT * FROM songs WHERE id = 40                                           → PENDING, version 0
  song.getArtist() (LAZY): SELECT * FROM users WHERE id = 3                   → ACTIVE, ARTIST ✔
  releaseAt đã có (24/12 20:00) → giữ nguyên
  UPDATE songs SET status = 'APPROVED', reject_reason = NULL, updated_at = <bây giờ>, version = 1, ...
         WHERE id = 40 AND version = 0                                        (A7)
         (không có play_count trong câu UPDATE: updatable = false, A6)
200 + SongManageResponse: status "APPROVED", released false (chưa tới 20:00)
```

#### Bước 3 — 20:00 ngày 24/12

**Không có code nào chạy.** Không có "bộ hẹn giờ" nào bật bài lên. Chỉ đơn giản: từ thời điểm này, điều kiện `s.releaseAt <= :now` trong mọi câu truy vấn của người nghe bắt đầu đúng với bài 40 → bài tự xuất hiện.

#### Bước 4 — Lan (USER, id 7) mở trang chủ

```http
GET /api/songs?page=0&size=20
```

```text
SongService.getPublishedSongs(null, 0, 20) (C11.1)
  SELECT s.* FROM songs s JOIN users a ON a.id = s.artist_id
  WHERE s.status = 'APPROVED' AND s.release_at <= <bây giờ>
    AND a.account_status = 'ACTIVE' AND a.role = 'ARTIST'
  ORDER BY s.release_at DESC LIMIT 20 OFFSET 0
  + SELECT COUNT(...) (cùng điều kiện)                                        (A5.2)
SongMapper.toSongResponse cho từng bài → đọc thêm nghệ sĩ, feat, thể loại (A3.3)
200 + PageResponse { content: [ {id: 40, title: "Chiều Mưa", ...}, ... ], page: 0, size: 20, ... }
```

#### Bước 5 — Lan bấm phát

Frontend làm 2 việc song song:

(a) Gắn file vào trình phát: `<audio src="http://<server>:8080/uploads/songs/audio/7b1e...c4.mp3">`

```text
GET /uploads/songs/audio/7b1e...c4.mp3        Range: bytes=0-
  → Không qua Controller, không cần token, không tính rate limit
  → 206 Partial Content (A12)
```

(b) Báo đã nghe:

```http
POST /api/songs/40/play
Authorization: Bearer <token của Lan>
```

```text
SongService.play(40, "lan@gmail.com") (C11.2)
  findPublishedById(40)                                                       → đang phát hành ✔
  Redis: SET play:40:lan@gmail.com 1 NX EX 30                                 → OK (lần đầu)
  MySQL: UPDATE songs SET play_count = play_count + 1 WHERE id = 40           (A6, không tăng version)
  MySQL: SELECT * FROM users WHERE email = 'lan@gmail.com'                    → id 7
  listeningHistoryService.record(7, 40)                                       → chuyển sang luồng nền (A10)
200 {"message": "Play recorded"}                       ← trả ngay, không chờ MongoDB

  (luồng nền) MongoDB: insert { userId: 7, songId: 40, playedAt: <bây giờ> } vào listening_history
```

#### Bước 6 — Lan xem "Nghe gần đây"

```http
GET /api/users/me/history
```

```text
ListeningHistoryService.getRecentSongs(7) (C12)
  MongoDB: find({userId: 7}).sort({playedAt: -1}).limit(100)
  Gộp trùng → [40, 12, 7, ...]
  MySQL: SELECT ... FROM songs WHERE id IN (40, 12, 7, ...) AND <đã phát hành>
  Ghép theo thứ tự, tối đa 10 bài
200 + [ { song: {id: 40, ...}, playedAt: "2026-12-24T20:05:13" }, ... ]
```

---

### C23. Ví dụ luyện tập: tự thêm 1 API mới

> **Cẩn thận:** Đây là bài tập, code dưới đây không có trong dự án.

**Yêu cầu giả định:** trang chủ có mục "Top bài nghe nhiều nhất".
API: `GET /api/songs/top?limit=10`.

**Bước 1 — Có cần truy vấn mới không?** Không. `findPublished(now, pageable)` đã có sẵn; chỉ cần truyền `Pageable` sắp theo lượt nghe (mẹo A5.5).

**Bước 2 — Service** (`SongService.java`, thêm method):

```java
public List<Song> getTopSongs(int limit) {
    int safeLimit = Math.min(Math.max(limit, 1), MAX_PAGE_SIZE);
    Pageable top = PageRequest.of(0, safeLimit,
            Sort.by(Sort.Order.desc("playCount"), Sort.Order.desc("id")));
    return songRepository.findPublished(LocalDateTime.now(), top).getContent();
}
```

**Bước 3 — Controller** (`SongController.java`, thêm method):

```java
@GetMapping("/top")
public ResponseEntity<List<SongResponse>> getTopSongs(@RequestParam(defaultValue = "10") int limit) {
    List<SongResponse> result = songService.getTopSongs(limit)
            .stream()
            .map(SongMapper::toSongResponse)
            .toList();
    return ResponseEntity.ok(result);
}
```

`/top` không đụng `/{songId}` vì đường dẫn cố định được ưu tiên (C18).

**Bước 4 — Database?** Không đổi gì, không cần `ALTER TABLE`.

**Bước 5 — Test bằng Postman** (token bất kỳ role nào):

| Thử | Mong đợi |
|---|---|
| `/api/songs/top` | 200, tối đa 10 bài, lượt nghe giảm dần |
| `?limit=3` | 3 bài |
| `?limit=1000` | Tối đa 50 bài |
| `?limit=abc` | 400 `Invalid parameter: limit` |
| Không token | 401 |
| Ẩn 1 bài top đầu bằng tài khoản Artist rồi gọi lại | Bài đó biến mất khỏi danh sách |

**Bước 6 — Git**: nhánh riêng → commit → push → Pull Request vào `main` (`docs/user.md` C26).

**Tự làm thêm** (không có đáp án): API "Top bài theo thể loại" `GET /api/songs/top?genreId=5`: gợi ý dùng `findPublishedByGenre` khi có `genreId`.

---

### C24. Bài tập tự kiểm tra (có đáp án)

1. `SongMapper` chạy ở Controller, sau khi Service đã xong, mà vẫn đọc được `song.getArtist().getArtistName()` (quan hệ LAZY). Vì sao?
2. Bài "Chiều Mưa" feat nghệ sĩ C. Admin khóa tài khoản C. JSON bài "Chiều Mưa" hiện gì ở `featuredArtists`? Mở khóa C thì sao?
3. Lan bấm phát 1 bài 5 lần trong 10 giây. `playCount` tăng bao nhiêu?
4. Vì sao không cộng lượt nghe bằng `song.setPlayCount(song.getPlayCount() + 1)` rồi `save(song)`? (2 lý do)
5. Artist A gửi `PUT /api/artist/songs/99` mà bài 99 là của Artist B. Kết quả?
6. Artist mở trang sửa bài, Admin duyệt bài đó, rồi Artist mới bấm lưu tên mới. Kết quả?
7. Đăng bài: file nhạc hợp lệ, ảnh bìa 3 MB. File nhạc đã ghi xuống ổ đĩa có bị bỏ lại không?
8. Canvas dài 10,04 giây có được nhận không? 10,06 giây thì sao?
9. Lời bài 10 dòng, 9 dòng có mốc thời gian. Kết quả?
10. Service Python đang tắt. Gọi `GET /api/recommendations/genres?genreIds=5`. Kết quả?
11. MongoDB đang hỏng. Lan bấm phát bài. API trả gì? Lượt nghe có tăng không? Lịch sử có ghi không?
12. Vì sao lấy 100 bản ghi lịch sử từ MongoDB mà chỉ trả 10 bài?
13. Gọi `GET /api/songs?size=1000`. Nhận bao nhiêu bài mỗi trang?
14. Sửa `PUBLISHED_CONDITION`, lỡ xóa dấu cách cuối `"... APPROVED "` thành `"... APPROVED"`. Chuyện gì xảy ra?
15. Bài hẹn giờ 20:00 đã được duyệt. Đúng 20:00, code nào chạy để bài hiện ra?
16. Admin gọi `POST /api/artist/songs`. Mã gì?

**Đáp án**

1. Spring Boot mặc định bật `spring.jpa.open-in-view=true`: phiên database mở suốt cả request, nên quan hệ LAZY vẫn tải được trong Controller (A3.2).
2. C biến khỏi danh sách `featuredArtists` (mapper chỉ giữ feat ACTIVE + ARTIST). Dòng trong bảng trung gian vẫn còn, nên mở khóa C thì C tự hiện lại (C9).
3. **1**. Lần đầu ghi được khóa Redis `play:<id>:lan@...` sống 30 giây, 4 lần sau `setIfAbsent` trả `false` → không cộng (A18, C11.2).
4. (a) 2 người nghe cùng lúc cùng đọc 1 số cũ → mất lượt (A6). (b) Cột `play_count` có `updatable = false` → `save` không bao giờ ghi cột này, số mới bị bỏ qua.
5. **400 `Song does not exist`**: `findByIdAndArtistId(99, A)` không tìm thấy (C5.5, C13.1).
6. **409** `This data was changed by someone else, please reload and try again`: `version` đã tăng lúc Admin duyệt, câu `UPDATE ... WHERE version = <cũ>` không khớp (A7).
7. **Không.** Lỗi ảnh xảy ra trong `try` của `uploadSong` → `catch` xóa file nhạc (và ảnh nếu có) rồi ném lỗi → 400 `Image must not exceed 2MB` (C13.2).
8. 10,04 giây → làm tròn 10,0 → được. 10,06 giây → 10,1 → bị từ chối (C13.1).
9. **400** `Only 9/10 lines have a time. Either all lines must have a time or none` (C15.3 bước ⑦).
10. **200** kèm danh sách gợi ý **dự phòng** (bài nhiều lượt nghe nhất của thể loại 5). Log có dòng `Recommend service error (genres)` (A14.3, C17.4).
11. **200** `Play recorded`; lượt nghe trong MySQL có tăng; lịch sử không ghi được, chỉ có dòng log `WARN` (A10, C12).
12. 1 bài nghe nhiều lần chiếm nhiều bản ghi. Lấy dư rồi gộp trùng, bỏ bài không còn phát hành, mới đủ 10 bài khác nhau (C6, C12).
13. **50** (bị kẹp bởi `MAX_PAGE_SIZE`, A5.4).
14. `"...APPROVED" + "AND ..."` dính thành `APPROVEDAND` → câu JPQL sai cú pháp → ứng dụng không khởi động được (A4.2).
15. **Không code nào.** Điều kiện `releaseAt <= :now` trong các truy vấn tự đúng từ thời điểm đó (C22 bước 3).
16. **403**: `ArtistSongController` chỉ cho `hasRole('ARTIST')`, Admin không có quyền này (C19).

---

## PHẦN D — FRONTEND, CẤU HÌNH VÀ PHỤ LỤC

---

## 23. TÓM TẮT CHO FRONTEND (WEB VÀ MOBILE)

Từ bản 16/11/2026, hướng dẫn frontend đầy đủ nằm ở 3 phần riêng: Phần W (web React), Phần M (mobile React Native) và Phần E (từng API). Mục 23 còn lại là bản tóm tắt: 8 việc frontend nào cũng phải làm đúng, mỗi việc chỉ tới chỗ đọc chi tiết.

### 23.1. Đường dẫn file và giá trị `null`

- `audioUrl`, `coverUrl`, `canvasUrl`, `avatarUrl` là đường dẫn tương đối (`/uploads/...`). Luôn ghép với địa chỉ server trước khi dùng (hàm `mediaUrl`, W4). File ở `/uploads/**` mở được không cần token (E0.8).
- `coverUrl` là `null`: hiện ảnh bìa mặc định. `canvasUrl` là `null`: hiện ảnh bìa thay cho video. `genreName` là `null` (bài cũ chưa có thể loại): ẩn nhãn thể loại. `bio`, `avatarUrl` của nghệ sĩ có thể `null`.
- Web chạy `https` trên Vercel: file `http` cũng bị trình duyệt chặn như API (W1.3).

### 23.2. Phát nhạc và ghi lượt nghe

- 1 trình phát dùng chung cho cả ứng dụng, đặt ngoài phần chuyển trang để đổi trang không tắt nhạc (web: W6.3, mobile: M4).
- Gọi E4 (`POST /api/songs/{songId}/play`) đúng 1 lần mỗi khi 1 bài bắt đầu phát. Không gọi khi tạm dừng, phát tiếp, tua. Lỗi của E4 thì bỏ qua, không được làm dừng nhạc. Chống đếm trùng do server lo (mục 11.5).
- Hết bài: xin bài tiếp theo bằng E9, gửi kèm `excludeIds` là các bài vừa phát (mục 16.2).
- Mobile: muốn nghe khi tắt màn hình thì phải khai báo phát nền và build lại app (M2.2).

### 23.3. Màn "Đang phát"

| Thành phần | Nguồn dữ liệu | Hướng dẫn |
|---|---|---|
| Video canvas chạy nền (tắt tiếng, lặp lại) | `song.canvasUrl`, `null` thì hiện ảnh bìa | W6.6, M5, mục 14.5 |
| Lời bài hát chạy theo nhạc | E8, gọi mỗi khi đổi bài | W6.4, M6, mục 15.7 |
| Tự phát tiếp khi hết bài | E9 | W6.3, M4, mục 16.2 |
| Mục "Thêm từ nghệ sĩ này" | E10 | W6.5, mục 16.3 |
| Nút "Thêm vào playlist" | `docs/playlist.md` mục 11.9 | |
| Nhãn thể loại | `song.genreName`, `song.genreId` | W6.1 |

Khi chuyển sang bài mới: đổi nhạc, đổi canvas (hoặc ảnh bìa), tải lại lời, gọi E4.

### 23.4. Danh sách có phân trang

- E1, E2, E26 trả `PageResponse` (`content`, `page`, `size`, `totalElements`, `totalPages`). E5 trả thông tin nghệ sĩ, danh sách bài nằm trong trường `songs` (cũng là `PageResponse`). Trang đánh số từ 0, mỗi trang mặc định 20, tối đa 50 (mục 21).
- Web: nút "Tải thêm" (W6.1). Mobile: `FlatList` tự tải khi cuộn gần cuối (M7). Gộp trang thì bỏ bài trùng `id`.
- Tìm kiếm (E2): chờ người dùng ngừng gõ 300ms rồi mới gọi (W6.2).

### 23.5. Đăng bài và các file gửi lên

- Gửi `FormData`, đúng tên key: `title`, `genreId`, `audio`, `cover`, `featuredArtistIds` (lặp key, mỗi lần 1 id), `releaseAt`. Đổi ảnh bìa: key `cover`. Đổi canvas: key `canvas`. Không tự đặt header `Content-Type` (E0.2).
- Kiểm tra trước khi gửi, để đỡ phải tải file lớn lên rồi mới biết sai: nhạc `.mp3` tối đa 20MB hoặc `.wav` tối đa 100MB (xét đuôi tên file), ảnh JPG / PNG / WEBP tối đa 2MB, canvas MP4 tối đa 50MB dài 7–10 giây, tối đa 5 người feat, đã chọn thể loại (web: W6.8, W6.6; mobile: M8, M5).
- Có thanh tiến trình và tắt giới hạn thời gian chờ cho request tải file (W3.2, M2.3).
- Thể loại lấy từ E6, không viết cứng id. Thể loại và file nhạc không đổi được sau khi đăng.
- Canvas và lời bài hát không nằm trong form đăng bài: đăng xong chuyển sang trang sửa bài.

### 23.6. Giờ giấc

- Mọi thời gian (`releaseAt`, `playedAt`, `createdAt`...) là giờ Việt Nam, dạng `2026-12-24T20:00:00`, không có múi giờ. Dùng thẳng, không cộng trừ 7 tiếng (E0.6).
- Gửi `releaseAt`: ô chọn ngày giờ cho `2026-12-24T20:00` thì thêm `:00`. Không dùng `toISOString()` (lệch 7 tiếng). Hàm `toServerDateTime`: W4, M8.
- "15 phút trước": giờ hiện tại của máy trừ `playedAt`.
- `durationSeconds = 215` hiện thành `3:35` (hàm `formatDuration`, W4). Lời bài hát: `timeMs` tính bằng mili giây, vị trí trình phát tính bằng giây, nhân 1000 trước khi so.

### 23.7. Trang "Bài hát của tôi" và trang sửa bài

- Nhãn trạng thái: `PENDING` "Chờ duyệt"; `APPROVED` "Đã lên lịch" hoặc "Đã phát hành" (theo `released`); `REJECTED` "Bị từ chối" kèm `rejectReason`; `HIDDEN` "Đã ẩn" (hàm `songStatusLabel`, W4).
- Nút nào hiện ở trạng thái nào: bảng W6.9 (dựa trên mục 8.3).
- Sửa bài luôn gửi đủ danh sách `featuredArtistIds` hiện tại, vì danh sách gửi lên thay thế hoàn toàn danh sách cũ.
- Bài `REJECTED` sửa tên / feat, đổi ảnh bìa hoặc canvas xong tự thành `PENDING`: báo "Bài đã được gửi duyệt lại".
- Mỗi API sửa thành công đều trả bài mới nhất: dùng luôn để cập nhật màn hình.

### 23.8. Lỗi

- Xử lý lỗi chung giống module User (401, 403, 429, lỗi mạng: `docs/user.md` W5.2). Module Song thêm 409 `This data was changed by someone else, please reload and try again`: tải lại bài rồi cho làm lại, và 413 khi file vượt giới hạn của server.
- Câu tiếng Việt cho mọi message của module Song, kể cả message có số (`Line N`, `current: Xs`, `Only X/Y`): bảng W5.3, code dịch ở W5.1.
- `Song does not exist` dùng chung cho nhiều trường hợp (không tồn tại, chưa phát hành, bị ẩn, bị gỡ, đã xóa, không phải bài của bạn): đừng cố đoán, chỉ báo "Bài hát không còn khả dụng" và tải lại.
- Lỗi hay gặp: W7 (web), M9 (mobile).

---

## 24. CẤU HÌNH, MÔI TRƯỜNG VÀ DEPLOY

### 24.1. Hai môi trường

| | Local (máy cá nhân) | Production (VPS) |
|---|---|---|
| File cấu hình | `application.properties` | `application-prod.properties` (chạy với `-Dspring.profiles.active=prod`) |
| MySQL | `localhost`, user root | `localhost` trên VPS, user `myspotify` |
| `ddl-auto` | `update` (tự sửa bảng) | `validate` (chỉ kiểm tra, không tự sửa) |
| MongoDB database | `myspotify_db` | `myspotify_prod` |
| Thư mục upload | `uploads` | `/home/myspotify/uploads` |
| Múi giờ | Theo máy (Việt Nam) | Phải đặt `Asia/Ho_Chi_Minh` |

> **Cẩn thận:** Cả 2 file cấu hình không đưa lên GitHub (có trong `.gitignore`) vì chứa mật khẩu database, chuỗi kết nối MongoDB, khóa bí mật JWT. Thành viên mới xin file mẫu từ trưởng nhóm.

### 24.2. Các khóa cấu hình liên quan module Song

```properties
# Thư mục lưu file
app.upload-dir=uploads

# Giới hạn upload tổng
spring.servlet.multipart.max-file-size=100MB
spring.servlet.multipart.max-request-size=110MB

# MongoDB (Spring Boot 4 dùng spring.mongodb.uri, KHÔNG phải spring.data.mongodb.uri)
spring.mongodb.uri=mongodb+srv://<user>:<password>@<cluster>/<database>?retryWrites=true&w=majority&appName=<app>
spring.data.mongodb.auto-index-creation=true

# Rate limit
app.rate-limit.window-seconds=60
app.rate-limit.user-requests=100
app.rate-limit.auth-requests=10

# Service AI Python (MỚI) — không khai báo thì dùng đúng 2 giá trị mặc định dưới đây
# (Lưu ý: file .properties không cho ghi chú ở cuối dòng, ghi chú phải nằm trên 1 dòng riêng)
app.recommend.base-url=http://127.0.0.1:8000
app.recommend.timeout-ms=3000
```

Chuỗi kết nối MongoDB phải có tên database giữa `.mongodb.net/` và `?`. Thiếu → lỗi khởi động `Database name must not be empty`.

### 24.2a. Dữ liệu cần có sẵn trong MySQL

| Dữ liệu | Cách tạo | Ghi chú |
|---|---|---|
| Bảng `genres` + 25 thể loại | Bảng do Hibernate tạo (local) hoặc tạo tay (VPS); 25 dòng thêm bằng `INSERT` chạy tay | Thiếu thể loại → không đăng bài được (`Genre does not exist`) |
| Bảng `song_lyrics` | Hibernate tạo (local) hoặc tạo tay (VPS) | |
| Cột `songs.genre_id`, `songs.canvas_url` | Hibernate thêm (local) hoặc `ALTER TABLE` (VPS) | |
| Tài khoản được vào web | `UPDATE users SET access_status = 'ACCEPT' WHERE email = '...';` | Tài khoản mới đăng ký mặc định `REFUSE` |

Câu `INSERT` 25 thể loại (chạy 1 lần trên database mới):

```sql
INSERT INTO genres (name) VALUES
('Pop'), ('V-Pop'), ('K-Pop'), ('US-UK'), ('Ballad'), ('Rap'), ('Hip-hop'), ('R&B'), ('Soul'),
('Rock'), ('Metal'), ('Indie'), ('Folk'), ('Country'), ('Blues'), ('Jazz'), ('Acoustic'),
('Bolero'), ('Classical'), ('EDM'), ('Dance'), ('Remix'), ('Lo-fi'), ('Chill'), ('OST');
```

### 24.3. Chạy test

```bash
./mvnw clean test        # Windows: .\mvnw clean test
```

Test cần kết nối được MySQL, Redis và MongoDB Atlas (IP máy phải nằm trong Network Access của Atlas).

Các test tự động hiện có: `SongOptimisticLockTest` (2 người cùng sửa 1 bài), `FileStorageServiceTest` (kiểm tra file), `OtpRaceConditionTest`, `RateLimitServiceTest`, `SessionServiceTest`, `MyspotifyApplicationTests`.

### 24.4. Deploy lên VPS: tự động bằng GitHub Actions

1. Làm tính năng trên 1 nhánh riêng (VD: git checkout -b ten-tinh-nang)
2. git push → lên GitHub tạo Pull Request vào main
3. GitHub Actions chạy bước CI: build bằng Maven (./mvnw -B package -DskipTests)
4. Merge Pull Request vào main → GitHub Actions SSH vào VPS và chạy `deploy.sh`
   - `deploy.sh`: kéo code → build Maven → tắt bản cũ → chạy bản mới (profile prod) → kiểm tra sức khỏe
5. Xem log trên VPS: `tail -f /home/myspotify/app.log`
- **Không** push thẳng lên `main`: mọi thứ lên `main` đều được deploy ngay.
- CI hiện **chưa chạy test** (bỏ qua bằng `-DskipTests`), test chạy ở máy local.
- Khi thay đổi enum `SongStatus` hoặc cấu trúc bảng (thêm cột, thêm bảng): vì VPS dùng `ddl-auto=validate`, phải tự chạy `ALTER TABLE` / `CREATE TABLE` trên VPS trước khi merge, nếu không bản mới sẽ không khởi động được.

### 24.5. Thử toàn bộ luồng Song trên máy của bạn

Điều kiện: đã chạy được backend trên máy theo `docs/user.md` mục 21.7 (MySQL, Redis, file cấu hình, có cả `spring.mongodb.uri`). Service AI Python không bắt buộc: thiếu nó thì gợi ý theo thể loại tự dùng phương án dự phòng.

**Bước 1 — Thêm 25 thể loại** (1 lần, database mới): chạy câu `INSERT INTO genres ...` ở mục 24.2a.

**Bước 2 — Tạo 3 tài khoản** (Postman, theo `docs/user.md` mục 20): `artist@...`, `admin@...`, `listener@...`. Mỗi tài khoản đăng ký + nhập OTP. Rồi trong MySQL:

```sql
UPDATE users SET access_status = 'ACCEPT'
WHERE email IN ('artist@gmail.com', 'admin@gmail.com', 'listener@gmail.com');

UPDATE users SET role = 'ADMIN' WHERE email = 'admin@gmail.com';
```

**Bước 3 — Biến `artist@...` thành nghệ sĩ** bằng đúng luồng thật:

1. Đăng nhập `artist@...` → `POST /api/users/me/artist-request` với `{"artistName": "Mây Chiều", "bio": "Thử nghiệm"}`.
2. Đăng nhập `admin@...` → `GET /api/admin/artist-requests` lấy id → `PUT /api/admin/artist-requests/{id}/approve`.

**Bước 4 — Đăng bài** (token `artist@...`): `POST /api/artist/songs`, Body → form-data:

| Key | Kiểu | Giá trị |
|---|---|---|
| `title` | Text | `Bài thử` |
| `genreId` | Text | `1` (hoặc id lấy từ `GET /api/genres`) |
| `audio` | File | 1 file `.mp3` thật, ≤ 20 MB |
| `cover` | File | (tùy chọn) 1 ảnh JPG/PNG ≤ 2 MB |

→ 200, `status: "PENDING"`. Ghi lại `id` bài.

**Bước 5 — Duyệt** (token `admin@...`): `PUT /api/admin/songs/{id}/approve` → `status: "APPROVED"`, `released: true` (không hẹn giờ nên phát hành ngay).

**Bước 6 — Nghe** (token `listener@...`):

1. `GET /api/songs` → thấy bài vừa đăng.
2. Mở trình duyệt: `http://localhost:8080` + `audioUrl` của bài → nghe được, kéo thanh thời gian được (A12).
3. `POST /api/songs/{id}/play` 2 lần liên tiếp → `GET /api/songs/{id}` → `playCount` chỉ tăng 1 (A18).
4. `GET /api/users/me/history` → có bài vừa nghe (nếu MongoDB kết nối được).

**Bước 7 — Nhìn vào dữ liệu** để hiểu chuyện gì đã xảy ra:

```sql
SELECT id, title, status, release_at, play_count, version FROM songs;
SELECT * FROM song_featured_artists;
```

```text
redis-cli
KEYS play:*                     ← khóa chống đếm trùng (biến mất sau 30 giây)
TTL play:1:listener@gmail.com
```

MongoDB: mở **MongoDB Compass** (hoặc trang Atlas) → database trong `spring.mongodb.uri` → collection `listening_history`.

Làm thêm: đổi lịch, ẩn / hiện, thêm lời bài hát có mốc thời gian, thêm canvas (video MP4 7–10 giây), gọi 3 API gợi ý... rồi mỗi lần nhìn lại bảng `songs` xem `status`, `version`, `updated_at` đổi ra sao.

---

## 25. GIỚI HẠN ĐÃ BIẾT VÀ HƯỚNG PHÁT TRIỂN

### 25.1. Giới hạn hiện tại (chấp nhận được trong phạm vi dự án)

| # | Giới hạn | Ảnh hưởng | Hướng cải thiện |
|---|---|---|---|
| 1 | Tìm kiếm không xử lý ký tự `%` và `_` (ký tự đặc biệt của LIKE) | Tìm `%` ra mọi bài | Escape 2 ký tự này trước khi truy vấn |
| 2 | Tìm kiếm bằng `LIKE '%...%'` không dùng được index | Chậm khi có hàng trăm nghìn bài | Full-text index MySQL hoặc Elasticsearch |
| 3 | Sửa tên / đổi ảnh / đổi canvas / sửa lời bài APPROVED không cần duyệt lại | Artist có thể đổi thành nội dung xấu sau khi được duyệt | Chuyển về PENDING, hoặc tách "bản nháp chờ duyệt" |
| 4 | Lấy danh sách có thể phát sinh nhiều truy vấn phụ (N+1) khi đọc Artist và feat của từng bài | Chậm hơn khi trang lớn | `JOIN FETCH` / `@EntityGraph` |
| 5 | `/uploads/**` công khai | Ai có link đều tải được file | URL có chữ ký + thời hạn |
| 6 | File lưu trên ổ đĩa VPS | Ổ đĩa đầy, không nhân bản được khi có nhiều server | Object storage (S3, Cloudflare R2) |
| 7 | Phân trang theo offset | Có bài mới chen vào giữa lúc chuyển trang → trùng/thiếu 1 bài | Phân trang theo con trỏ (cursor) |
| 8 | Lịch sử lấy 100 lượt thô | Người nghe 1 bài hơn 100 lần liên tiếp có thể thấy < 10 bài | Dùng aggregation `$group` của MongoDB |
| 9 | `released` trong API quản trị không xét Artist bị khóa | Admin thấy `released = true` cho bài người nghe không thấy | Thêm điều kiện vào `SongMapper` |
| 10 | Thời gian không kèm múi giờ | Phụ thuộc cấu hình múi giờ server | Dùng `OffsetDateTime` / `Instant` |
| 11 | Không đổi được thể loại sau khi đăng | Chọn nhầm thể loại phải xóa bài đăng lại (mất lượt nghe) | API đổi thể loại kèm gửi duyệt lại |
| 12 | Bài cũ có `genre = null` | Không nằm ở trang Genres, không được ưu tiên "cùng thể loại" khi gợi ý | Gán thể loại cho bài cũ bằng SQL |
| 13 | Xóa bài (xóa mềm) không xóa dòng `song_lyrics` | Dữ liệu thừa trong database (không ai đọc được) | Xóa lời cùng lúc xóa bài |
| 14 | Lời bài hát không có cột `version` | 2 tab cùng sửa lời → lần lưu sau ghi đè lần trước | `@Version` |
| 15 | Gợi ý chỉ xét "bể" 50 bài nhiều lượt nghe nhất mỗi bước | Bài mới, ít lượt nghe khó được gợi ý | Trộn thêm bài mới phát hành |
| 16 | Gợi ý phát tiếp chưa dùng lịch sử nghe của từng người | Mọi người nghe cùng 1 bài nhận cùng 1 gợi ý | Kết hợp `listening_history` hoặc service AI |
| 17 | Service AI Python lỗi thì im lặng dùng dự phòng | Khó phát hiện AI đang tắt nếu không xem log | Health check riêng cho service Python |
| 18 | Canvas không kiểm tra độ phân giải, tỷ lệ khung hình | Video ngang/dọc lộn xộn trên giao diện | Kiểm tra tỷ lệ 9:16 như Spotify |
| 19 | `/uploads/songs/canvas/**` cũng công khai như file nhạc | Ai có link đều tải được video | Như dòng 5 |
| 20 | Máy chủ chỉ chạy `http`, chưa có `https` | Web chạy `https` trên Vercel bị trình duyệt chặn khi gọi API và mở file nhạc, ảnh, video (W1.3); app mobile bản build thật phải khai báo cho phép `http` (`docs/user.md` M3) | Gắn tên miền, đặt Nginx + chứng chỉ Let's Encrypt trước cổng 8080, rồi chuyển mọi địa chỉ sang `https` |
| 21 | Chưa ai thử đăng file lớn và tua nhạc qua proxy của Vercel | Có thể đăng bài lỗi trên bản Vercel dù chạy được trên máy; tua nhạc có thể không đúng chỗ | Thử ngay sau khi deploy (W1.3). Không được thì chuyển sang cho backend chạy `https` (dòng 20) |
| 22 | Danh sách bài chỉ sắp theo "mới phát hành"; không có API "bảng xếp hạng" | Không làm được mục "Nghe nhiều nhất" ở trang chủ bằng API sẵn có (sơ đồ UC20 có ghi, mục 4.1) | Thêm API theo bài luyện tập C23, hoặc thêm tham số `sort` cho E1 |

### 25.2. Việc còn lại cần kiểm tra

- [x] ~~Handler cho `ObjectOptimisticLockingFailureException` trả 409~~ — **đã có** (mục 19.1).
- [ ] Cập nhật sơ đồ use case (thêm thể loại, canvas, lời bài hát, gợi ý; sửa các chỗ khác code ở mục 4.1), ERD (thêm `genres`, `song_lyrics`, `playlists`, `playlist_songs`, `listening_history`), sơ đồ class theo code hiện tại.
- [ ] Đánh mã UC cho các chức năng mới (mục 4).
- [ ] Bổ sung test case Postman cho thể loại, canvas, lời bài hát, gợi ý vào `postman_test/song.md`.
- [ ] Viết bộ test case Excel từ `postman_test/song.md`.

### 25.3. Ý tưởng mở rộng

- **Đã làm:** playlist (`docs/playlist.md`), thể loại, canvas, lời bài hát, gợi ý phát tiếp, gợi ý theo thể loại bằng AI.
- **Chưa làm:** thích bài hát, album, bảng xếp hạng theo tuần (dựa trên `listening_history`), gợi ý theo lịch sử nghe của từng người, gợi ý bài để thêm vào playlist (đã có sẵn hàm `RecommendClient.playlistSongs`), thông báo cho Artist khi bài được duyệt / từ chối, đếm lượt nghe chỉ khi nghe đủ 30 giây, đổi thể loại có kiểm duyệt.

---

## 26. CÂU HỎI THƯỜNG GẶP

**H: Mình chưa học Spring Boot, nên đọc từ đâu?**
Đ: Đọc Phần A của `docs/user.md` (kiến thức chung) → Phần A của tài liệu này (A1 → A18) → theo lộ trình thứ 2 ở mục 1.2. Rồi tự đi hết 1 vòng "đăng bài → duyệt → nghe" trên máy (24.5).

**H: Lúc khởi động, log có dòng `WARN ... spring.jpa.open-in-view is enabled by default`. Có lỗi gì không?**
Đ: Không. Đó là lời nhắc của Spring Boot về chế độ "giữ phiên tới hết request". Dự án đang dựa vào chế độ này để `SongMapper` đọc được nghệ sĩ, thể loại, feat (A3.2). Đừng tắt nó nếu chưa sửa lại cách truy vấn.

**H: Sửa 1 câu `@Query` trong `SongRepository` xong thì ứng dụng không chạy nữa?**
Đ: Hibernate kiểm tra cú pháp mọi `@Query` lúc khởi động. Hay gặp nhất: thiếu dấu cách khi ghép chuỗi (A4.2), gõ sai tên field (JPQL dùng tên field Java `releaseAt`, không phải tên cột `release_at`, A4.1). Đọc dòng lỗi trong log, thường có ghi rõ chỗ sai.

**H: Code `SongService` không có `@Transactional` mà vẫn ghi database được?**
Đ: Mỗi lần gọi `save(...)` của repository tự chạy trong 1 transaction riêng. `@Transactional` chỉ cần khi muốn gom nhiều thao tác thành 1 khối "tất cả hoặc không gì cả" (`docs/user.md` A9.7). Riêng câu `@Modifying` tự khai báo `@Transactional` ngay trên repository (A6).

**H: Tôi đăng bài rồi mà tìm không thấy?**
Đ: Bài cần Admin duyệt. Kiểm tra `GET /api/artist/songs`: `PENDING` = chờ duyệt; `APPROVED` + `released: false` = chưa tới lịch.

**H: Admin duyệt rồi mà người nghe vẫn không thấy?**
Đ: Kiểm tra 3 điều kiện mục 8.4: đã tới `releaseAt` chưa? Artist có bị khóa không? Server có đúng múi giờ không?

**H: Bấm play nhiều lần mà `playCount` không tăng?**
Đ: Đúng thiết kế. 1 tài khoản + 1 bài chỉ tính 1 lượt mỗi 30 giây.

**H: Sao API trả "Song does not exist" trong khi bài rõ ràng có trong database?**
Đ: Message này dùng chung cho: không tồn tại, chưa phát hành, bị ẩn, bị gỡ, đã xóa, không phải bài của bạn. Mở `GET /api/admin/songs` bằng Admin để xem trạng thái thật.

**H: Sửa bài xong mất hết người feat?**
Đ: `featuredArtistIds` gửi lên thay thế toàn bộ danh sách cũ. Phải gửi lại đủ id muốn giữ.

**H: Gỡ bài có xóa file không?**
Đ: Không. Gỡ = REJECTED + lý do, file giữ nguyên để Artist sửa và gửi lại. Chỉ Artist xóa bài mới xóa file.

**H: Admin có xóa được bài không?**
Đ: Không có API xóa cho Admin. Admin dùng **gỡ** (remove). Chỉ chủ bài mới xóa được.

**H: Lịch sử nghe trống dù tôi đã nghe nhạc?**
Đ: Kiểm tra log server (`app.log`) có dòng `Could not save listening history` không. Lỗi ghi MongoDB không hiện ra ở API `/play` (luôn 200). Nguyên nhân hay gặp: IP server chưa được thêm vào Network Access của Atlas, sai mật khẩu trong `spring.mongodb.uri`.

**H: Thời gian trong MongoDB Atlas lệch 7 tiếng?**
Đ: MongoDB lưu theo UTC. Đọc qua API sẽ đúng giờ Việt Nam. Không phải lỗi.

**H: Thêm trạng thái mới vào `SongStatus` thì lưu bài bị lỗi `Data truncated`?**
Đ: Cột `status` là ENUM của MySQL. Phải chạy `ALTER TABLE` liệt kê đủ mọi giá trị (mục 7.1), trên cả local và VPS.

**H: Tại sao không gửi `artistId` khi đăng bài?**
Đ: Server lấy id từ token. Nếu nhận từ body, ai cũng có thể đăng bài dưới tên người khác.

**H: Sao ảnh bìa cũ vẫn hiện sau khi đổi?**
Đ: Trình duyệt cache 1 giờ. `coverUrl` mới là đường dẫn khác hẳn nên chỉ cần frontend dùng `coverUrl` mới trả về. Canvas cũng vậy.

**H: Đăng bài bị báo `Genre is required` dù đã chọn thể loại?**
Đ: Kiểm tra tên key trong form-data phải đúng `genreId` (phân biệt hoa thường), giá trị là **id** (số) chứ không phải tên thể loại.

**H: Bài cũ không có thể loại, không thấy ở trang Genres?**
Đ: Bài đăng trước khi có tính năng thể loại có `genre_id = NULL`. Gán bằng SQL: `UPDATE songs SET genre_id = <id> WHERE id = <songId>;`.

**H: Upload canvas bị báo sai độ dài dù video đúng 10 giây?**
Đ: Server làm tròn tới 0,1 giây theo thông tin trong file. Video xuất ra có thể dài 10,04 giây → làm tròn 10,0 là được, nhưng 10,06 → 10,1 bị từ chối. Cắt video ngắn hơn một chút (VD 9,5 giây). Message có ghi độ dài server đo được (`current: ...s`).

**H: Upload canvas bị `Only MP4 videos are allowed` dù file đuôi .mp4?**
Đ: Server kiểm tra `Content-Type` trình duyệt gửi lên phải là `video/mp4`. File `.mov` đổi đuôi, hoặc trình duyệt nhận diện sai, sẽ bị chặn. Xuất lại video đúng định dạng MP4 (H.264).

**H: Lời bài hát lưu xong bị khác chữ đã gõ?**
Đ: Server chuẩn hóa: bỏ dòng trống, dòng thẻ `[ar:...]`, viết lại mốc thời gian dạng `[mm:ss.xx]` (mục 15.5). Nội dung chữ không đổi.

**H: Người nghe không xem được lời dù Artist đã thêm?**
Đ: Lời chỉ hiện với bài đã phát hành. Bài đang chờ duyệt / chưa tới lịch / bị ẩn → `Song does not exist`.

**H: Tự phát tiếp cứ lặp lại mấy bài cũ?**
Đ: Frontend chưa gửi `excludeIds` (các bài đã phát). Xem mục 16.2.

**H: Gợi ý theo thể loại lúc nào cũng ra mấy bài nhiều lượt nghe nhất?**
Đ: Có thể service AI Python đang tắt hoặc lỗi → server dùng phương án dự phòng. Xem log VPS có dòng `Recommend service error (genres)` không.

**H: Vừa nghe xong, mở "Nghe gần đây" chưa thấy bài?**
Đ: Lịch sử được ghi bất đồng bộ (`@Async`), có thể trễ dưới 1 giây. Tải lại là thấy. Nếu vẫn không thấy → xem log `Could not save listening history`.

**H: Đăng nhập báo `Account has not been approved yet`?**
Đ: Tài khoản chưa được chủ dự án cho phép vào web (`access_status = REFUSE`). Liên hệ chủ dự án để đổi sang `ACCEPT`.

**Câu hỏi của bạn làm frontend web và mobile**

**H: Người chưa đăng nhập có xem được danh sách bài, nghe thử được không?**
Đ: Không. Mọi API của module Song đều cần token, chưa đăng nhập thì nhận 401 (mục 4.1, chỗ khác biệt số 1). Chỉ file `/uploads/**` mở được không cần token, nhưng phải có sẵn đường dẫn. Trang chủ cho khách chỉ nên có nút "Đăng nhập" / "Đăng ký".

**H: Trình phát có cần gửi token khi mở file nhạc không?**
Đ: Không. `/uploads/**` công khai (mục 17). Chỉ cần `BASE_URL + audioUrl`. Thẻ `<audio>` của web cũng không gửi được header `Authorization`, nên nếu cần token thì đã không phát được.

**H: Bấm phát mà trình duyệt báo lỗi `NotAllowedError`?**
Đ: Trình duyệt chỉ cho phát âm thanh sau khi người dùng đã bấm vào trang ít nhất 1 lần. Đừng tự phát lúc vừa mở trang; lần phát đầu phải do người dùng bấm (W6.3).

**H: Có API "bài tiếp theo" / "bài trước" không?**
Đ: Không có hàng chờ lưu trên server. Hàng chờ do frontend tự giữ (mảng các bài). "Bài trước": lấy lại bài trong mảng các bài vừa phát. "Bài tiếp theo" khi hết hàng chờ: gọi E9 (mục 16.2).

**H: Tua nhạc có làm tăng lượt nghe không?**
Đ: Không, nếu frontend chỉ gọi E4 lúc bắt đầu 1 bài. Tua là trình phát tự xin đoạn khác của file (mục A12), không đi qua API nào của module Song.

**H: Mục "Nghe gần đây" cần gọi lại lúc nào?**
Đ: Mỗi lần mở trang chủ. Vừa nghe xong muốn thấy ngay thì gọi lại sau khoảng 1 giây (lịch sử ghi chạy nền, mục 12.3). Chỉ có 10 bài gần nhất, không phân trang.

**H: Có API lấy danh sách nghệ sĩ, hay trang "Nghệ sĩ nổi bật" không?**
Đ: Không. Chỉ có trang 1 nghệ sĩ (E5) khi đã biết `artistId` (lấy từ bài hát), và tìm nghệ sĩ để feat (E14, chỉ `ARTIST` gọi được).

**H: Upload bài báo 413 / bị ngắt giữa chừng?**
Đ: 413 là file vượt giới hạn của server (tổng request tối đa 110MB). Bị ngắt giữa chừng thường do giới hạn thời gian chờ của frontend: tắt nó cho request tải file (W3.2, M2.3). Chạy trên Vercel mà bị ngắt còn có thể do proxy (W1.3).

**H: Sao `released` không có trong bài của người nghe?**
Đ: Người nghe chỉ nhận được bài đã phát hành, nên `SongResponse` không cần trường này. `released` chỉ có trong `SongManageResponse` (trang của nghệ sĩ và Admin, mục 8.5).

**H: Bạn làm web và bạn làm mobile nên test cùng 1 bài hát không?**
Đ: Được, nhưng đừng cùng sửa 1 bài cùng lúc: người đến sau nhận 409 (mục 19). Và mỗi người 1 tài khoản riêng, vì 1 tài khoản chỉ có 1 phiên đăng nhập (`docs/user.md` mục 9.2).

---

## 27. PHỤ LỤC

### 27.1. Bảng tổng hợp API

| # | Method | URL | Role | Body | Trả về | UC |
|---|---|---|---|---|---|---|
| 1 | GET | `/api/songs?page&size` | Đăng nhập | — | `PageResponse<SongResponse>` | UC20 |
| 2 | GET | `/api/songs/search?keyword&page&size` | Đăng nhập | — | `PageResponse<SongResponse>` | UC21 |
| 3 | GET | `/api/songs/{songId}` | Đăng nhập | — | `SongResponse` | UC22 |
| 4 | GET | `/uploads/songs/audio/{file}` | Công khai | — | File nhạc | UC23 |
| 5 | POST | `/api/songs/{songId}/play` | Đăng nhập | — | `{message}` | UC24 |
| 6 | GET | `/api/songs/artists/{artistId}?page&size` | Đăng nhập | — | `ArtistSongsResponse` | UC25 |
| 7 | POST | `/api/artist/songs` | ARTIST | form-data | `SongManageResponse` | UC26 |
| 8 | GET | `/api/artist/songs` | ARTIST | — | `SongManageResponse[]` | UC28 |
| 9 | PUT | `/api/artist/songs/{songId}` | ARTIST | JSON `title`, `featuredArtistIds` | `SongManageResponse` | UC29 |
| 10 | PUT | `/api/artist/songs/{songId}/cover` | ARTIST | form-data `cover` | `SongManageResponse` | UC30 |
| 11 | PUT | `/api/artist/songs/{songId}/release` | ARTIST | JSON `releaseAt` | `SongManageResponse` | UC31 |
| 12 | PUT | `/api/artist/songs/{songId}/hide` | ARTIST | — | `SongManageResponse` | UC32 |
| 13 | PUT | `/api/artist/songs/{songId}/show` | ARTIST | — | `SongManageResponse` | UC32 |
| 14 | DELETE | `/api/artist/songs/{songId}` | ARTIST | — | `{message}` | UC33 |
| 15 | GET | `/api/admin/songs?status&page&size` | ADMIN | — | `PageResponse<SongManageResponse>` | UC34 |
| 16 | PUT | `/api/admin/songs/{songId}/approve` | ADMIN | — | `SongManageResponse` | UC35 |
| 17 | PUT | `/api/admin/songs/{songId}/reject` | ADMIN | JSON `reason` | `SongManageResponse` | UC35 |
| 18 | PUT | `/api/admin/songs/{songId}/remove` | ADMIN | JSON `reason` | `SongManageResponse` | UC36 |
| 19 | GET | `/api/artist/search-artists?keyword` | ARTIST | — | `ArtistSummary[]` | UC37 |
| 20 | GET | `/api/users/me/history` | Đăng nhập | — | `ListeningHistoryResponse[]` | Lịch sử |
| 21 | GET | `/api/genres` | Đăng nhập | — | `GenreResponse[]` | Thể loại (mục 13) |
| 22 | PUT | `/api/artist/songs/{songId}/canvas` | ARTIST | form-data `canvas` | `SongManageResponse` | Canvas (mục 14) |
| 23 | DELETE | `/api/artist/songs/{songId}/canvas` | ARTIST | — | `SongManageResponse` | Canvas (mục 14) |
| 24 | GET | `/api/songs/{songId}/lyrics` | Đăng nhập | — | `LyricsResponse` | Lời (mục 15) |
| 25 | GET | `/api/artist/songs/{songId}/lyrics` | ARTIST | — | `LyricsResponse` | Lời (mục 15) |
| 26 | PUT | `/api/artist/songs/{songId}/lyrics` | ARTIST | JSON `content` | `LyricsResponse` | Lời (mục 15) |
| 27 | DELETE | `/api/artist/songs/{songId}/lyrics` | ARTIST | — | `{message}` | Lời (mục 15) |
| 28 | GET | `/api/songs/{songId}/recommendations?limit&excludeIds` | Đăng nhập | — | `SongResponse[]` | Gợi ý (mục 16.2) |
| 29 | GET | `/api/songs/{songId}/recommendations/artist?limit` | Đăng nhập | — | `SongResponse[]` | Gợi ý (mục 16.3) |
| 30 | GET | `/api/recommendations/genres?genreIds&limit` | Đăng nhập | — | `SongResponse[]` | Gợi ý (mục 16.4) |

(Dòng 4 là file tĩnh, không phải API → tổng cộng 29 API. Đăng bài số 7 có thêm key `genreId` bắt buộc; `GET /api/songs` số 1 có thêm `genreId` tùy chọn.)

### 27.2. Bảng message lỗi nghiệp vụ

| Message | Ném ở | Nghĩa |
|---|---|---|
| `Song does not exist` | Mọi service | Không tìm thấy bài (hoặc không được phép thấy) |
| `Artist does not exist` | `SongService.getArtist` | Trang nghệ sĩ không hợp lệ |
| `User does not exist` | `ArtistSongService.getArtist` | Không tìm thấy tài khoản của chính người gọi |
| `Only active artists can manage songs` | `ArtistSongService.getArtist` | Người gọi không còn là Artist hoạt động |
| `Release time must be in the future` | `checkFutureTime` | Lịch ở quá khứ |
| `Cannot change the schedule of a released song` | `updateReleaseSchedule` | Bài đã phát hành |
| `Maximum 5 featured artists` | DTO + `loadFeaturedArtists` | Quá 5 người feat |
| `You cannot feature yourself` | `loadFeaturedArtists` | Tự feat |
| `Featured artist is not available: <id>` | `loadFeaturedArtists` | Người feat không phải Artist hoạt động |
| `Some featured artists do not exist` | `loadFeaturedArtists` | Id feat không tồn tại |
| `Only approved songs can be hidden` | `hideSong` | |
| `Only hidden songs can be shown again` | `showSong` | |
| `Only pending songs can be approved` | `approveSong` | |
| `Artist account is not active` | `approveSong` | Artist bị khóa |
| `Only pending songs can be rejected` | `rejectSong` | |
| `Only approved songs can be removed` | `removeSong` | |
| `Audio file is required` | DTO + `saveAudio` | |
| `Only MP3 or WAV files are allowed` | `saveAudio` | |
| `MP3 file must not exceed 20MB` | `saveAudio` | |
| `WAV file must not exceed 100MB` | `saveAudio` | |
| `Invalid or corrupted audio file` | `getAudioDuration` | |
| `Image file is required` | `saveImage` | |
| `Image must not exceed 2MB` | `saveImage` | |
| `Only JPG, PNG or WEBP images are allowed` | `saveImage` | |
| `Invalid or corrupted image file` | `saveImage` | |
| `Title is required` | DTO | |
| `Title must not exceed 150 characters` | DTO | |
| `Reason is required` | DTO | |
| `Reason must not exceed 255 characters` | DTO | |
| `Genre is required` | `UploadSongRequest` + `ArtistSongService.getGenre` | Thiếu thể loại khi đăng bài |
| `Genre does not exist` | `ArtistSongService.getGenre` | Id thể loại không tồn tại |
| `Video file is required` | `saveVideo` | |
| `Video must not exceed 50MB` | `saveVideo` | |
| `Only MP4 videos are allowed` | `saveVideo` | |
| `Invalid or corrupted video file` | `saveVideo`, `getVideoDurationMs` | |
| `Canvas video must be between 7 and 10 seconds (current: Xs)` | `ArtistSongService.checkCanvasDuration` | |
| `Song has no canvas video` | `ArtistSongService.removeCanvas` | |
| `Lyrics must not be empty` | `LyricsRequest` + `LyricsService.parseLyrics` | |
| `Lyrics must not exceed 10000 characters` | `LyricsRequest` | |
| `Lyrics must not exceed 300 lines` | `parseLyrics` | |
| `Line N: invalid time, seconds must be 00 - 59` | `parseLyrics` | |
| `Line N: time is longer than the song` | `parseLyrics` | |
| `Line N: time must be greater than the previous line` | `parseLyrics` | |
| `Line N: must not exceed 200 characters` | `parseLyrics` | |
| `Only X/Y lines have a time. Either all lines must have a time or none` | `parseLyrics` | Trộn lời thường và lời có mốc |
| `Song has no lyrics` | `LyricsService.deleteLyrics` | |
| `Genre ids are required` | `RecommendationService.getGenreSongs` | |
| `At most 10 genres are allowed` | `RecommendationService.getGenreSongs` | |
| `Account has not been approved yet` | `AuthService.login` | Chưa được cho phép vào web (module User) |

### 27.3. Bản đồ "muốn sửa X thì mở file nào"

| Muốn thay đổi | Mở file |
|---|---|
| Thêm / sửa API, đường dẫn | `controller/*SongController.java` |
| Điều kiện ẩn, duyệt, xóa... | `service/ArtistSongService.java`, `service/AdminSongService.java` |
| Điều kiện "đã phát hành" | `SongRepository.PUBLISHED_CONDITION` (+ `SongMapper` nếu đổi `released`) |
| Giới hạn dung lượng, định dạng file | `service/FileStorageService.java` (+ `application.properties` nếu vượt 100MB) |
| Thời gian chống spam lượt nghe | `SongService.PLAY_COOLDOWN` |
| Số bài trong lịch sử | `ListeningHistoryService.RECENT_SONG_LIMIT` |
| Thời gian giữ lịch sử | `ListeningHistory.playedAt` (`expireAfter = "90d"`) |
| Số feat tối đa | `ArtistSongService.MAX_FEATURED_ARTISTS` và `@Size(max = 5)` ở 2 DTO |
| Số phần tử tối đa mỗi trang | `MAX_PAGE_SIZE` trong `SongService`, `AdminSongService` |
| Trường JSON trả về | `dto/song/*Response.java` + `mapper/SongMapper.java` |
| Thông báo lỗi chung | `exception/GlobalExceptionHandler.java` |
| Thêm trạng thái bài | `enums/SongStatus.java` + `ALTER TABLE` local và VPS |
| Thêm thể loại | Không sửa code — chạy `INSERT INTO genres (name) VALUES ('...')` trên local và VPS |
| Giới hạn canvas (dung lượng, định dạng) | `FileStorageService.saveVideo` (`MAX_VIDEO_SIZE`) |
| Độ dài canvas (7–10 giây) | `ArtistSongService.MIN_CANVAS_SECONDS`, `MAX_CANVAS_SECONDS` |
| Quy tắc lời bài hát (số dòng, độ dài dòng, định dạng thời gian) | `LyricsService` (`MAX_LINES`, `MAX_LINE_LENGTH`, `TIMED_LINE`, `TAG_LINE`) + `LyricsRequest` (10.000 ký tự) |
| Số bài cùng nghệ sĩ khi phát tiếp | `RecommendationService.SAME_ARTIST_LIMIT` |
| Kích thước bể ứng viên gợi ý | `RecommendationService.CANDIDATE_POOL` |
| Giới hạn `limit`, số thể loại khi gợi ý | `RecommendationService.MAX_LIMIT`, `MAX_GENRES` |
| Địa chỉ, thời gian chờ service AI Python | `app.recommend.base-url`, `app.recommend.timeout-ms` (file cấu hình) |
| Đường dẫn API gọi sang Python | `client/RecommendClient.java` |

### 27.4. Tài liệu liên quan

- `docs/user.md`: tài khoản, đăng nhập, quyền vào web, xin làm nghệ sĩ. Phần N, Phần A là kiến thức chung; Phần W, Phần M là phần nền của hướng dẫn frontend.
- `docs/playlist.md`: module Playlist (dùng lại bài hát của module này).
- `postman_test/song.md`: hướng dẫn test bằng Postman (khoảng 300 test case; chưa có phần thể loại, canvas, lời bài hát, gợi ý).
- Hướng dẫn frontend phần thể loại (trước đây là file `GENRE_FRONTEND.md`) đã gộp vào Phần W, M của tài liệu này (mục 13.6).
- Swagger: `http://157.66.100.87:8080/swagger-ui.html`, thử API trực tiếp trên trình duyệt.
- Comment trong từng file code: giải thích chi tiết từng dòng.

### 27.5. Bản đồ file → mục giải thích

| File | Nghiệp vụ (Phần B) | Giải thích code (Phần C) |
|---|---|---|
| `enums/SongStatus.java` | 8 | C1 |
| `entity/Song.java` | 7.1, 7.2, 19.1 | C2, A2, A6, A7, A8 |
| `entity/Genre.java` | 7.2a, 13 | C3.1 |
| `entity/SongLyrics.java` | 7.2b, 15 | C3.2 |
| `document/ListeningHistory.java` | 7.4, 12 | C4, A9 |
| `repository/SongRepository.java` | 8.4, 11 | C5, A4, A5, A6 |
| `repository/GenreRepository.java`, `SongLyricsRepository.java`, `ListeningHistoryRepository.java` | | C6 |
| `dto/song/UploadSongRequest.java` và các DTO request khác | 9.1, W6.8 | C7, A11 |
| `dto/song/SongResponse.java`, `SongManageResponse.java`, `PageResponse.java`... | 8.5, 21 | C8, A16 |
| `mapper/SongMapper.java` | 8.5 | C9, A3 |
| `service/FileStorageService.java` (nhạc, video) | 17 | C10, A13 |
| `service/SongService.java` | 11 | C11, A18 |
| `service/ListeningHistoryService.java` | 12 | C12, A10 |
| `service/ArtistSongService.java` | 9, 14 | C13 |
| `service/AdminSongService.java` | 10 | C14 |
| `service/LyricsService.java` | 15 | C15, A15 |
| `client/RecommendClient.java` | 16.5 | C16, A14 |
| `service/RecommendationService.java` | 16 | C17 |
| `controller/SongController.java`, `GenreController.java` | 11, 13 | C18 |
| `controller/ArtistSongController.java` | 9, 14 | C19 |
| `controller/AdminSongController.java` | 10 | C20 |
| `controller/LyricsController.java`, `RecommendationController.java`, `ListeningHistoryController.java` | 12, 15, 16 | C21 |

### 27.6. Kiểu dữ liệu TypeScript cho frontend

Viết đúng theo các class DTO trong `dto/song/`, `dto/lyrics/`. Dùng được cho cả web (TypeScript) và mobile. Viết JavaScript thường thì coi như bảng tra tên trường.

```ts
// ===== Dùng chung =====
export interface MessageResponse { message: string; }           // E4, E20, E25 và mọi lỗi

export interface PageResponse<T> {                               // E0.7
  content: T[];
  page: number;           // đánh số từ 0
  size: number;
  totalElements: number;
  totalPages: number;
}

export interface ArtistSummary { id: number; artistName: string; }   // người feat, E14
export interface Genre { id: number; name: string; }                 // E6

// ===== Bài hát cho người nghe (E1 → E3, E5, E7, E9 → E11) =====
export interface SongResponse {
  id: number;
  title: string;
  audioUrl: string;              // ghép BASE_URL trước khi dùng
  coverUrl: string | null;
  canvasUrl: string | null;
  durationSeconds: number;
  playCount: number;
  releaseAt: string;             // "2026-12-24T20:00:00", giờ Việt Nam
  artistId: number;
  artistName: string;
  featuredArtists: ArtistSummary[];
  genreId: number | null;        // null: bài cũ chưa có thể loại
  genreName: string | null;
}

// ===== Bài hát cho nghệ sĩ và Admin (E12, E13, E15 → E19, E21, E22, E26 → E29) =====
export type SongStatus = "PENDING" | "APPROVED" | "REJECTED" | "HIDDEN" | "DELETED";

export interface SongManageResponse extends Omit<SongResponse, "releaseAt"> {
  status: SongStatus;            // DELETED chỉ gặp khi Admin lọc ?status=DELETED
  released: boolean;
  releaseAt: string | null;      // null: phát hành ngay khi được duyệt
  rejectReason: string | null;
  createdAt: string;
  updatedAt: string;
}

// ===== Trang nghệ sĩ (E5) =====
export interface ArtistSongsResponse {
  artistId: number;
  artistName: string;
  bio: string | null;
  avatarUrl: string | null;
  songs: PageResponse<SongResponse>;
}

// ===== Nghe gần đây (E7) =====
export interface ListeningHistoryItem {
  song: SongResponse;
  playedAt: string;
}

// ===== Lời bài hát (E8, E23, E24) =====
export interface LyricLine {
  timeMs: number | null;         // null khi lời thường (synced = false)
  text: string;
}

export interface LyricsResponse {
  songId: number;
  synced: boolean;
  content: string;               // "" khi chưa có lời
  lines: LyricLine[];
  updatedAt: string | null;      // null khi chưa có lời
}
```

Kiểu trả về của từng API khi thành công:

| Kiểu trả về | API |
|---|---|
| `MessageResponse` | E4, E20, E25 |
| `PageResponse<SongResponse>` | E1, E2 |
| `SongResponse` | E3 |
| `ArtistSongsResponse` | E5 |
| `Genre[]` | E6 |
| `ListeningHistoryItem[]` | E7 |
| `LyricsResponse` | E8, E23, E24 |
| `SongResponse[]` | E9, E10, E11 |
| `SongManageResponse` | E12, E15 → E19, E21, E22, E27 → E29 |
| `SongManageResponse[]` | E13 |
| `ArtistSummary[]` | E14 |
| `PageResponse<SongManageResponse>` | E26 |
| Khi lỗi (mọi API) | `MessageResponse` |

### 27.7. Danh sách chức năng theo Use Case

Bảng tra nhanh: từ 1 chức năng trong sơ đồ Use Case (mục 4.1) tìm ra thẻ API (Phần E), mục nghiệp vụ (Phần B) và mục giải thích code (Phần C).

| Use case | Thẻ API | Nghiệp vụ | Hàm xử lý chính | Code |
|---|---|---|---|---|
| UC20 Xem danh sách bài hát | E1 | 11.1, 13.4 | `SongService.getPublishedSongs` | C11.1, C5.2 |
| UC21 Tìm kiếm bài hát | E2 | 11.2 | `SongService.searchSongs` | C11.1, C5.3 |
| UC22 Xem chi tiết bài hát | E3 | 11.3 | `SongService.getPublishedSong` | C11.1 |
| UC23 Phát bài hát | (file `audioUrl`) | 11.4, 17 | `WebMvcConfig` phục vụ file | A12 |
| UC24 Tăng lượt nghe | E4 | 11.5, 12.3 | `SongService.play` | C11.2, C12 |
| UC25 Xem bài hát của một Artist | E5 | 11.6 | `SongService.getArtist`, `SongService.getArtistSongs` | C11.3, C5.3 |
| UC26 Tải lên bài hát | E12 | 9.1 | `ArtistSongService.uploadSong` | C13.2, C10 |
| UC27 Đặt lịch phát hành | E12 (trường `releaseAt`) | 9.1, 20 | `ArtistSongService.uploadSong` | C13.2 |
| UC28 Xem danh sách bài hát của tôi | E13 | 9.2 | `ArtistSongService.getMySongs` | C13.3 |
| UC29 Cập nhật thông tin bài hát | E15 | 9.4 | `ArtistSongService.updateSong` | C13.4 |
| UC30 Cập nhật ảnh bìa | E16 | 9.5 | `ArtistSongService.updateCover` | C13.4 |
| UC31 Đổi lịch phát hành | E17 | 9.6 | `ArtistSongService.updateReleaseSchedule` | C13.6 |
| UC32 Ẩn / Hiện bài hát | E18, E19 | 9.7 | `ArtistSongService.hideSong`, `ArtistSongService.showSong` | C13.7 |
| UC33 Xóa bài hát | E20 | 9.8 | `ArtistSongService.deleteSong` | C13.7 |
| UC34 Xem toàn bộ bài hát | E26 | 10.1 | `AdminSongService.getSongs` | C14 |
| UC35 Duyệt bài hát | E27, E28 | 10.2, 10.3 | `AdminSongService.approveSong`, `AdminSongService.rejectSong` | C14 |
| UC36 Gỡ bài hát vi phạm | E29 | 10.4 | `AdminSongService.removeSong` | C14 |
| UC37 Tìm nghệ sĩ để feat (đặt thêm) | E14 | 9.3 | `ArtistSongService.searchArtists` | C13.3 |
| Xem danh sách thể loại | E6 | 13.2 | `SongService.getGenres` | C11.1, C18 |
| Nghe gần đây | E7 | 12.4 | `ListeningHistoryService.getRecentSongs` | C12 |
| Xem lời bài hát | E8 | 15 | `LyricsService.getPublishedLyrics` | C15.2 |
| Gợi ý phát tiếp | E9 | 16.2 | `RecommendationService.getSimilarSongs` | C17.2 |
| Thêm từ nghệ sĩ này | E10 | 16.3 | `RecommendationService.getArtistSongs` | C17.3 |
| Gợi ý theo thể loại (AI) | E11 | 16.4, 16.5 | `RecommendationService.getGenreSongs` | C17.4, C16 |
| Đổi canvas | E21 | 14.2 | `ArtistSongService.updateCanvas` | C13.5, C10.4 |
| Gỡ canvas | E22 | 14.3 | `ArtistSongService.removeCanvas` | C13.5 |
| Xem lời của mình (nghệ sĩ) | E23 | 15 | `LyricsService.getMyLyrics` | C15.2 |
| Thêm / sửa lời bài hát | E24 | 15.4 → 15.6 | `LyricsService.saveLyrics` | C15.3, C15.4 |
| Xóa lời bài hát | E25 | 15 | `LyricsService.deleteLyrics` | C15.2 |
