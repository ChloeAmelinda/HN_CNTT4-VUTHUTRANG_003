# HN_CNTT4_VUTHUTRANG_003

Project Java theo đề bài Hackathon AI DE 003.

## 1. Cấu trúc thư mục

```text
HN_CNTT4_VUTHUTRANG_003
├── src
│   ├── refactoring
│   │   ├── TicketingService.java
│   │   ├── SeatPriceCalculator.java
│   │   ├── SeatPricingStrategy.java
│   │   ├── DiscountStrategy.java
│   │   ├── LoyaltyPolicy.java
│   │   └── NotificationService.java
│   └── security
│       ├── JwtAuthenticationFilter.java
│       ├── SecurityExceptionHandlerFilter.java
│       ├── RestAuthenticationEntryPoint.java
│       ├── RestAccessDeniedHandler.java
│       └── SecurityConfig.java
├── docs
│   ├── erd_diagram.png
│   └── erd_diagram.mmd
├── pom.xml
├── README.md
└── .gitignore
```

---

# PHẦN 1: Tái cấu trúc hệ thống đặt vé theo Open/Closed Principle

## 1.1. Vấn đề ban đầu

Code ban đầu gộp quá nhiều trách nhiệm vào một hàm `bookTicket`:

- Tính giá theo loại ghế.
- Tính khuyến mãi.
- Tính điểm tích lũy.
- Gửi thông báo.
- Tạo vé.

Mỗi khi thêm loại ghế mới, thêm mã giảm giá mới, đổi chính sách tích điểm hoặc đổi cơ chế thông báo thì lập trình viên phải sửa trực tiếp hàm `bookTicket`. Điều này vi phạm Open/Closed Principle: phần mềm nên mở để mở rộng nhưng đóng với việc sửa đổi code lõi.

## 1.2. Lịch sử prompt đã giao tiếp với AI

### Prompt 1: Yêu cầu AI phân tích lỗi thiết kế

```text
Hãy đóng vai trò Senior Java Developer. Phân tích đoạn code TicketingService đang gộp logic tính giá ghế, khuyến mãi, tích điểm và thông báo trong cùng một hàm. Hãy chỉ ra các vi phạm về SOLID, đặc biệt là Open/Closed Principle và Single Responsibility Principle.
```

### Kết quả rút ra

AI chỉ ra hàm `bookTicket` đang ôm quá nhiều trách nhiệm. Cách sửa tốt nhất là bóc tách từng nhóm logic thành interface riêng để có thể mở rộng bằng cách thêm class mới thay vì sửa hàm cũ.

---

### Prompt 2: Yêu cầu AI tách logic giá ghế

```text
Hãy refactor logic tính giá ghế bằng Strategy Pattern. Mỗi loại ghế như STANDARD, VIP, SWEETBOX phải có class tính giá riêng. Hàm bookTicket không được dùng if-else theo seat.getType().
```

### Kết quả rút ra

AI đề xuất tạo interface `SeatPricingStrategy` và các class:

- `StandardSeatPricingStrategy`
- `VipSeatPricingStrategy`
- `SweetboxSeatPricingStrategy`
- `SeatPriceCalculator`

Khi thêm loại ghế mới, ví dụ `COUPLE`, chỉ cần tạo `CoupleSeatPricingStrategy` và đăng ký vào danh sách strategy.

---

### Prompt 3: Yêu cầu AI tách logic khuyến mãi

```text
Hãy tiếp tục refactor logic discountCode bằng Strategy Pattern. Các mã STUDENT và FESTIVAL phải nằm trong các class riêng. TicketingService không được biết chi tiết công thức giảm giá.
```

### Kết quả rút ra

AI đề xuất tạo interface `DiscountStrategy`, các class:

- `StudentDiscountStrategy`
- `FestivalDiscountStrategy`
- `NoDiscountStrategy`
- `DiscountResolver`

Khi có chương trình Tết, chỉ cần thêm class `TetHolidayDiscountStrategy` mà không sửa `TicketingService`.

---

### Prompt 4: Yêu cầu AI tách tích điểm và thông báo

```text
Hãy tách logic tích điểm và gửi notification ra khỏi TicketingService. Cơ chế tích điểm và thông báo có thể thay đổi sau này, ví dụ đổi từ push notification sang email hoặc SMS.
```

### Kết quả rút ra

AI đề xuất tạo:

- `LoyaltyPolicy`
- `DefaultLoyaltyPolicy`
- `NotificationService`
- `PushNotificationService`

Nếu sau này đổi chính sách tích điểm hoặc gửi SMS, chỉ cần thêm class mới implements interface tương ứng.

## 1.3. Thiết kế sau khi tái cấu trúc

`TicketingService` sau khi refactor chỉ còn nhiệm vụ điều phối quy trình đặt vé:

1. Gọi `SeatPriceCalculator` để tính tổng giá ghế.
2. Gọi `DiscountResolver` để lấy chiến lược giảm giá phù hợp.
3. Gọi `LoyaltyPolicy` để tính điểm.
4. Gọi `NotificationService` để gửi thông báo.
5. Trả về `Ticket`.

Code lõi:

```java
public Ticket bookTicket(User user, ShowTime showTime, List<Seat> seats, String discountCode) {
    double originalTotal = seatPriceCalculator.calculate(showTime, seats);
    double finalTotal = discountResolver.resolve(discountCode).apply(originalTotal);

    int loyaltyPoints = loyaltyPolicy.calculatePoints(finalTotal);
    user.addPoints(loyaltyPoints);

    notificationService.notify(user, "Ticket booked!");
    return new Ticket(user, showTime, seats, finalTotal);
}
```

## 1.4. Cách mở rộng sau này

### Thêm loại ghế mới

Tạo class mới:

```java
public class CoupleSeatPricingStrategy implements SeatPricingStrategy {
    @Override
    public boolean supports(Seat seat) {
        return seat.getType() == SeatType.COUPLE;
    }

    @Override
    public double calculatePrice(ShowTime showTime, Seat seat) {
        return showTime.getBasePrice() + 30000;
    }
}
```

Sau đó đăng ký vào danh sách strategy. Không sửa hàm `bookTicket`.

### Thêm khuyến mãi mới

Tạo class mới:

```java
public class TetHolidayDiscountStrategy implements DiscountStrategy {
    @Override
    public String code() {
        return "TET2026";
    }

    @Override
    public double apply(double totalPrice) {
        return totalPrice * 0.85;
    }
}
```

Sau đó đăng ký vào `DiscountResolver`. Không sửa hàm `bookTicket`.

### Đổi cơ chế thông báo

Tạo class mới:

```java
public class EmailNotificationService implements NotificationService {
    @Override
    public void notify(User user, String message) {
        // Send email here
    }
}
```

Sau đó inject service mới. Không sửa hàm `bookTicket`.

---

# PHẦN 2: Debugging bảo mật và xử lý lỗi JWT

## 2.1. Nguyên nhân gốc rễ

Lỗi log:

```text
io.jsonwebtoken.security.SignatureException: JWT signature does not match locally computed signature.
```

Nguyên nhân là token gửi lên có chữ ký không khớp với `SECRET_KEY` phía server. Khi `JwtAuthenticationFilter` gọi:

```java
Jwts.parser()
    .setSigningKey(SECRET_KEY)
    .parseClaimsJws(token)
```

thư viện JWT ném ra `SignatureException`. Lỗi này xảy ra trong tầng Security Filter, trước khi request đi vào Controller, nên nếu không có cơ chế bắt lỗi tập trung thì exception bị bung ra ngoài và server trả về HTTP 500.

## 2.2. Lịch sử prompt đã giao tiếp với AI

### Prompt 1: Điều tra nguyên nhân lỗi

```text
Hãy đóng vai trò Senior Spring Security Engineer. Phân tích vì sao JwtAuthenticationFilter khi gặp JWT sai chữ ký lại trả HTTP 500 thay vì 401. Giải thích vị trí lỗi trong security filter chain và vì sao @ControllerAdvice không bắt được lỗi này.
```

### Kết quả rút ra

AI xác định lỗi phát sinh ở Filter, không phải Controller. Vì vậy `@RestControllerAdvice` không phải nơi phù hợp để bắt lỗi JWT trong filter chain.

---

### Prompt 2: Yêu cầu giải pháp bắt lỗi tập trung

```text
Hãy đề xuất cách xử lý tập trung tất cả lỗi xác thực trong Spring Security để response luôn có dạng JSON: {"error":"UNAUTHORIZED","message":"..."}. Không xử lý response rải rác bằng try-catch ở từng filter.
```

### Kết quả rút ra

AI đề xuất 3 thành phần:

- `SecurityExceptionHandlerFilter`: filter đặt ở đầu security chain để gom lỗi xác thực.
- `RestAuthenticationEntryPoint`: nơi duy nhất ghi response HTTP 401 JSON.
- `SecurityConfig`: cấu hình `exceptionHandling()` và thứ tự filter.

## 2.3. Giải pháp code

### `RestAuthenticationEntryPoint`

```java
public class RestAuthenticationEntryPoint implements AuthenticationEntryPoint {
    @Override
    public void commence(HttpServletRequest request,
                         HttpServletResponse response,
                         AuthenticationException authException) throws IOException {
        response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);
        response.setCharacterEncoding("UTF-8");

        ErrorResponse errorResponse = new ErrorResponse(
                "UNAUTHORIZED",
                authException.getMessage(),
                401,
                request.getRequestURI(),
                Instant.now()
        );

        new ObjectMapper().writeValue(response.getWriter(), errorResponse);
    }
}
```

### `SecurityExceptionHandlerFilter`

```java
public class SecurityExceptionHandlerFilter extends OncePerRequestFilter {
    private final AuthenticationEntryPoint authenticationEntryPoint;

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain) throws ServletException, IOException {
        try {
            filterChain.doFilter(request, response);
        } catch (JwtException exception) {
            authenticationEntryPoint.commence(
                    request,
                    response,
                    new JwtAuthenticationException("Token khong hop le hoac sai chu ky", exception)
            );
        } catch (AuthenticationException exception) {
            authenticationEntryPoint.commence(request, response, exception);
        }
    }
}
```

### `JwtAuthenticationFilter`

```java
Claims claims = Jwts.parserBuilder()
        .setSigningKey(signingKey)
        .build()
        .parseClaimsJws(token)
        .getBody();
```

`JwtAuthenticationFilter` chỉ làm nhiệm vụ đọc token, parse token và set `SecurityContext`. Nó không ghi response JSON.

### `SecurityConfig`

```java
return http
        .csrf(AbstractHttpConfigurer::disable)
        .exceptionHandling(exception -> exception
                .authenticationEntryPoint(restAuthenticationEntryPoint)
                .accessDeniedHandler(restAccessDeniedHandler)
        )
        .authorizeHttpRequests(auth -> auth
                .requestMatchers("/auth/**", "/public/**").permitAll()
                .anyRequest().authenticated()
        )
        .addFilterBefore(securityExceptionHandlerFilter, LogoutFilter.class)
        .addFilterBefore(jwtAuthenticationFilter, UsernamePasswordAuthenticationFilter.class)
        .build();
```

## 2.4. Response lỗi mong muốn

Khi token sai chữ ký, hệ thống trả về:

```json
{
  "error": "UNAUTHORIZED",
  "message": "Token khong hop le hoac sai chu ky",
  "status": 401,
  "path": "/api/tickets",
  "timestamp": "2026-06-25T00:00:00Z"
}
```

## 2.5. Vì sao không nên chỉ try-catch trong JwtAuthenticationFilter?

Không nên chỉ dùng try-catch đơn thuần bên trong `JwtAuthenticationFilter` vì:

1. Làm filter bị ôm quá nhiều trách nhiệm: vừa parse token, vừa quyết định format lỗi, vừa ghi HTTP response.
2. Nếu sau này có nhiều filter xác thực khác, mỗi filter lại phải tự copy logic trả lỗi JSON.
3. Dễ gây format response không đồng nhất giữa lỗi token hết hạn, sai chữ ký, thiếu quyền hoặc chưa đăng nhập.
4. Không tận dụng đúng cơ chế chuẩn của Spring Security là `AuthenticationEntryPoint` và `AccessDeniedHandler`.
5. Khó bảo trì vì khi muốn đổi format lỗi, phải sửa nhiều nơi.

Giải pháp tốt hơn là để filter nghiệp vụ ném lỗi, còn tầng xử lý lỗi tập trung sẽ chuyển lỗi đó thành response JSON chuẩn.

---

# PHẦN 3: Phân tích và thiết kế hệ thống Rikkei Cinema với AI

## Nhiệm vụ 1: Đề xuất Tech Stack

### Prompt đã dùng

```text
Hãy đóng vai trò System Analyst kiêm Solution Architect. Khách hàng muốn xây dựng nền tảng Rikkei Cinema gồm: quản lý người dùng, nhân viên soát vé, quản lý rạp; định giá động theo định dạng phim 2D/3D/IMAX; phụ phí khung giờ vàng 19h-21h tăng 15%; thứ 3 đồng giá 50.000 VNĐ cho vé 2D; combo Family giảm 10% tổng vé; đặt ghế real-time, khi một khách chọn ghế thì khách khác thấy trạng thái Đang giữ ngay lập tức. Hãy đề xuất Tech Stack phù hợp, đặc biệt công nghệ real-time, giải thích lý do theo góc nhìn thuyết phục khách hàng và nêu rủi ro kỹ thuật cần lưu ý.
```

### Tóm tắt giải pháp công nghệ

| Thành phần | Công nghệ đề xuất | Lý do |
|---|---|---|
| Backend | Java 17, Spring Boot | Phù hợp hệ thống nghiệp vụ lớn, dễ bảo trì, hỗ trợ Security, WebSocket, REST API |
| Security | Spring Security, JWT | Phân quyền Khách hàng, Nhân viên soát vé, Quản lý rạp |
| Database | PostgreSQL | Dữ liệu đặt vé cần transaction chặt chẽ, quan hệ rõ ràng |
| Real-time | WebSocket/STOMP | Đẩy trạng thái ghế đang giữ đến tất cả client ngay lập tức |
| Cache/Lock | Redis | Lưu trạng thái giữ ghế tạm thời có TTL, tránh nhiều người đặt cùng ghế |
| Message/Event | RabbitMQ hoặc Kafka | Đồng bộ sự kiện đặt vé, thanh toán, thông báo khi hệ thống mở rộng |
| Frontend | ReactJS hoặc Thymeleaf | React phù hợp giao diện chọn ghế real-time; Thymeleaf phù hợp demo Java đơn giản |
| Deploy | Docker, Nginx | Dễ triển khai, tách môi trường, reverse proxy |
| Monitoring | Spring Actuator, Prometheus, Grafana | Theo dõi sức khỏe hệ thống, số lượng booking, lỗi thanh toán |

### Lý do thuyết phục khách hàng

- WebSocket giúp khách hàng nhìn thấy ghế đang giữ gần như tức thời, giảm trùng ghế.
- Redis TTL giúp ghế tự nhả nếu khách chọn ghế nhưng không thanh toán trong thời gian quy định.
- PostgreSQL đảm bảo dữ liệu thanh toán và đặt vé có tính nhất quán.
- Spring Boot phù hợp đội Java backend, dễ mở rộng nghiệp vụ định giá động.

### Nhận xét phản biện

Em đồng ý với đề xuất dùng Spring Boot, PostgreSQL, Redis và WebSocket/STOMP vì phù hợp với nghiệp vụ rạp chiếu phim. Tuy nhiên, nếu hệ thống mới chỉ ở mức MVP hoặc mock project, chưa cần dùng Kafka ngay vì làm tăng độ phức tạp vận hành. Có thể bắt đầu bằng Spring Events hoặc RabbitMQ, sau đó mới nâng cấp lên Kafka nếu lượng giao dịch lớn.

---

## Nhiệm vụ 2: Phân tích thực thể Entity

### Prompt đã dùng

```text
Hãy đóng vai trò Database Analyst. Dựa trên nghiệp vụ Rikkei Cinema gồm quản lý người dùng, rạp, phòng chiếu, ghế, phim, suất chiếu, định dạng phim, quy tắc giá, combo đồ ăn, đặt vé, thanh toán và giữ ghế real-time, hãy bóc tách các thực thể database cốt lõi. Với mỗi entity, hãy liệt kê khóa chính, khóa ngoại và các thuộc tính quan trọng.
```

### Danh sách Entities

## 1. `users`

- `id` PK
- `full_name`
- `email`
- `password_hash`
- `role`: CUSTOMER, TICKET_STAFF, CINEMA_MANAGER
- `status`

## 2. `cinemas`

- `id` PK
- `name`
- `address`

## 3. `rooms`

- `id` PK
- `cinema_id` FK
- `name`
- `capacity`

## 4. `seats`

- `id` PK
- `room_id` FK
- `seat_code`
- `seat_type`

## 5. `movies`

- `id` PK
- `title`
- `duration_minutes`
- `age_rating`

## 6. `movie_formats`

- `id` PK
- `name`: 2D, 3D, IMAX
- `base_price`

## 7. `showtimes`

- `id` PK
- `movie_id` FK
- `room_id` FK
- `format_id` FK
- `start_time`
- `end_time`

## 8. `price_rules`

- `id` PK
- `format_id` FK
- `rule_type`: BASE_PRICE, GOLDEN_HOUR, TUESDAY_2D, COMBO_FAMILY
- `value`
- `condition_expression`

## 9. `bookings`

- `id` PK
- `user_id` FK
- `booking_time`
- `total_amount`
- `status`: PENDING, PAID, CANCELLED, EXPIRED

## 10. `tickets`

- `id` PK
- `booking_id` FK
- `showtime_id` FK
- `seat_id` FK
- `price`
- `status`

## 11. `food_combos`

- `id` PK
- `name`
- `price`
- `description`

## 12. `booking_combos`

- `booking_id` FK
- `combo_id` FK
- `quantity`

## 13. `seat_holds`

- `id` PK
- `showtime_id` FK
- `seat_id` FK
- `user_id` FK
- `expired_at`
- `status`: HOLDING, RELEASED, CONFIRMED

## 14. `payments`

- `id` PK
- `booking_id` FK
- `method`
- `amount`
- `status`
- `paid_at`

---

## Nhiệm vụ 3: Thiết kế ERD

### Prompt đã dùng

```text
Hãy tạo sơ đồ ERD bằng Mermaid cho hệ thống Rikkei Cinema dựa trên các entity: users, cinemas, rooms, seats, movies, movie_formats, showtimes, price_rules, bookings, tickets, food_combos, booking_combos, seat_holds, payments. Hãy thể hiện quan hệ 1-n, n-n, khóa chính, khóa ngoại và các thuộc tính quan trọng.
```

### Mermaid ERD code

```mermaid
erDiagram
    USER ||--o{ BOOKING : places
    USER ||--o{ SEAT_HOLD : holds
    CINEMA ||--o{ ROOM : contains
    ROOM ||--o{ SEAT : owns
    MOVIE ||--o{ SHOWTIME : scheduled_for
    ROOM ||--o{ SHOWTIME : hosts
    SHOWTIME ||--o{ TICKET : generates
    SHOWTIME ||--o{ SEAT_HOLD : has
    SEAT ||--o{ SEAT_HOLD : reserved_temporarily
    BOOKING ||--o{ TICKET : includes
    SEAT ||--o{ TICKET : assigned_to
    MOVIE_FORMAT ||--o{ PRICE_RULE : defines_base_price
    MOVIE_FORMAT ||--o{ SHOWTIME : uses
    BOOKING ||--o{ BOOKING_COMBO : has
    FOOD_COMBO ||--o{ BOOKING_COMBO : selected
    BOOKING ||--|| PAYMENT : paid_by

    USER {
        bigint id PK
        string full_name
        string email
        string password_hash
        string role
        string status
    }
    CINEMA {
        bigint id PK
        string name
        string address
    }
    ROOM {
        bigint id PK
        bigint cinema_id FK
        string name
        int capacity
    }
    SEAT {
        bigint id PK
        bigint room_id FK
        string seat_code
        string seat_type
    }
    MOVIE {
        bigint id PK
        string title
        int duration_minutes
        string age_rating
    }
    MOVIE_FORMAT {
        bigint id PK
        string name
        decimal base_price
    }
    SHOWTIME {
        bigint id PK
        bigint movie_id FK
        bigint room_id FK
        bigint format_id FK
        datetime start_time
        datetime end_time
    }
    PRICE_RULE {
        bigint id PK
        bigint format_id FK
        string rule_type
        decimal value
        string condition_expression
    }
    BOOKING {
        bigint id PK
        bigint user_id FK
        datetime booking_time
        decimal total_amount
        string status
    }
    TICKET {
        bigint id PK
        bigint booking_id FK
        bigint showtime_id FK
        bigint seat_id FK
        decimal price
        string status
    }
    FOOD_COMBO {
        bigint id PK
        string name
        decimal price
        string description
    }
    BOOKING_COMBO {
        bigint booking_id FK
        bigint combo_id FK
        int quantity
    }
    SEAT_HOLD {
        bigint id PK
        bigint showtime_id FK
        bigint seat_id FK
        bigint user_id FK
        datetime expired_at
        string status
    }
    PAYMENT {
        bigint id PK
        bigint booking_id FK
        string method
        decimal amount
        string status
        datetime paid_at
    }
```

Hình ảnh ERD đã được lưu tại:

```text
docs/erd_diagram.png
```

---

# 4. Hướng dẫn chạy nhanh

## Chạy thử phần refactoring

Nếu dùng Maven:

```bash
mvn compile
mvn exec:java -Dexec.mainClass="refactoring.TicketingApplicationDemo"
```

Nếu chỉ muốn đọc code theo đề bài, các file chính nằm ở:

```text
src/refactoring/TicketingService.java
src/security/JwtAuthenticationFilter.java
src/security/SecurityExceptionHandlerFilter.java
src/security/RestAuthenticationEntryPoint.java
```

---

# 5. Kết luận

Project đã đáp ứng các mục tiêu chính:

- Phần 1: Tách logic tính giá, khuyến mãi, tích điểm, thông báo theo interface và Strategy Pattern.
- Phần 2: Xử lý lỗi JWT sai chữ ký thành HTTP 401 JSON đồng nhất, không để lỗi bung thành HTTP 500.
- Phần 3: Có prompt AI, tech stack, entity analysis, Mermaid ERD và ảnh ERD.
- Phần 4: Có cấu trúc thư mục đúng yêu cầu đề bài.
