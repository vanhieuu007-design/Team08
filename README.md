# Chess_Team8 — Game cờ vua 2D bằng Java OOP (Swing + Graphics2D)

Game cờ vua với ba trải nghiệm (đấu cùng máy, đấu AI, luyện Puzzle), viết hoàn toàn bằng **Java 17 + Swing/Graphics2D**,
**không dùng engine game và không dùng thư viện ngoài**. Quân cờ được vẽ vector, bàn cờ vân đá
cẩm thạch sinh bằng thuật toán, âm thanh được tổng hợp bằng toán học, nên project chạy được ngay
mà không cần file ảnh hay âm thanh nào.

| Chọn quân + gợi ý nước đi | Ăn quân (fade + scale + tia lửa) | Chiếu |
|---|---|---|
| ![](docs/screenshots/01-select.png) | ![](docs/screenshots/02-capture.png) | ![](docs/screenshots/03-check.png) |
| **Phong cấp** | **Chiếu hết (Vua đổ)** | **Nhập thành** |
| ![](docs/screenshots/04-promotion.png) | ![](docs/screenshots/05-checkmate.png) | ![](docs/screenshots/06-castling.png) |

---

## Mục lục

1. [Phân tích yêu cầu và kiến trúc tổng thể](#1-phân-tích-yêu-cầu-và-kiến-trúc-tổng-thể)
2. [Vai trò từng class và quan hệ giữa chúng](#2-vai-trò-từng-class-và-quan-hệ-giữa-chúng)
3. [Sơ đồ UML](#3-sơ-đồ-uml)
4. [Cấu trúc project](#4-cấu-trúc-project)
5. [Source code](#5-source-code)
6. [Chạy project trên IntelliJ IDEA](#6-chạy-project-trên-intellij-idea)
7. [Kiểm tra, sửa lỗi và các trường hợp đặc biệt](#7-kiểm-tra-sửa-lỗi-và-các-trường-hợp-đặc-biệt)
8. [Test case: luật cờ và animation](#8-test-case-luật-cờ-và-animation)

---

## Giao diện menu Fantasy-inspired — bản nâng cấp

Màn hình Play sử dụng nền không gian xanh tím, trường sao chuyển động, mảnh hình học mờ,
thẻ chế độ có hào quang theo màu riêng, quân cờ vector nổi nhẹ, viền sáng và hiệu ứng hover.
Bố cục có 9 thẻ chế độ và trang Settings riêng.

- **Quick Match**: ván cổ điển không giới hạn thời gian.
- **Rapid**: 10 phút mỗi bên.
- **Blitz**: 3 phút mỗi bên.
- **Bullet**: 1 phút mỗi bên.
- **Play a Friend**: hai người chơi trên cùng thiết bị, không giới hạn thời gian.
- **Practice**: luyện tập tự do trên bàn cờ, không giới hạn thời gian.
- **Puzzle Arena**: ba thế cờ mẫu đã có đáp án kiểm tra theo luật; hỗ trợ Hint, thử lại và chuyển bài sau khi giải đúng.
- **Play vs AI**: người chơi cầm Trắng đấu Chess_Team8 AI cầm Đen; chọn 5 cấp độ từ Beginner đến Expert.
- **Ranked Arena**: đấu với AI theo điểm xếp hạng cục bộ; điểm tăng/giảm sau trận, rank đi từ Đồng đến Chiến Tướng và AI tăng search depth theo bậc. Đây là ladder offline trên máy hiện tại, không phải leaderboard online.
- **Profile**: thống kê, rank, RP và tiến trình lên bậc được lưu cục bộ trong `~/.chess_team8/profile.properties`.
- **Game Analysis**: xem lại từng nước theo SAN, sự kiện như ăn quân/chiếu/nhập thành/phong cấp và danh sách PGN. Phần này chưa phải engine đánh giá blunder hay đề xuất nước tối ưu.

Các chế độ cờ tiêu chuẩn dùng chung luật trong `Game`; AI và Puzzle gọi lại cùng bộ sinh nước đi hợp lệ, không tạo một hệ thống luật riêng.
Mỗi chế độ hiện tự áp dụng một theme bàn cờ riêng: Quick Match (Aurum Marble), Rapid (Royal Gold),
Blitz (Neon Cyber), Bullet (Inferno), Play a Friend (Mystic Forest), Practice (Tournament Slate).
Có thêm các theme Walnut, Emerald Night, Midnight Blue để người chơi tự chọn trong Settings.
Giao diện vẫn dùng Java Swing + Graphics2D và quân cờ vector, không thêm thư viện ngoài.

---

## 1. Phân tích yêu cầu và kiến trúc tổng thể

### 1.1. Yêu cầu chính

| Nhóm | Yêu cầu | Cách đáp ứng |
|---|---|---|
| Luật cờ | Đủ 6 loại quân, nhập thành, bắt tốt qua đường, phong cấp, chiếu, chiếu hết, hòa; cấm nước tự để Vua bị chiếu | `model` + `logic`, kiểm chứng bằng **perft** (đếm cây nước đi, so với số liệu chuẩn) |
| Giao diện | Bàn 8x8, chọn quân, highlight ô chọn, nước hợp lệ, hover, nước gần nhất, lượt chơi, lịch sử, New Game / Undo / Restart, trạng thái Check / Checkmate / Draw | `ui` (ChessPanel, SidePanel...) |
| Animation | Trượt có easing, ăn quân fade-out + scale-down + hạt sáng, cảnh báo chiếu, chiếu hết, chọn quân, phong cấp | `animation` (AnimationManager + 10 loại hiệu ứng) |
| Âm thanh | Đi quân, ăn quân, chiếu | `audio` (tổng hợp PCM, có thể thay bằng file .wav) |
| Kiến trúc | OOP, SOLID, tách logic và UI | Phân tầng 7 package, phụ thuộc một chiều |

### 1.2. Kiến trúc phân tầng

```
            ┌──────────────────────────── ui (Swing) ─────────────────────────────┐
            │ ChessFrame · ChessPanel · SidePanel · PlayerCard · MoveHistoryPanel │
            └──────────────┬───────────────────────────────┬──────────────────────┘
                           │ sự kiện chuột / phím          │ đọc trạng thái (ReadableBoard)
                           ▼                               │
                 ┌──── controller ────┐                    │
                 │   GameController   │────────────┐       │
                 └───┬──────────┬─────┘            │       │
          thực hiện  │          │ kích hoạt        │ phát  │
          nước đi    ▼          ▼                  ▼       │
              ┌── logic ──┐  ┌─ animation ─┐  ┌─ audio ─┐  │
              │ Game      │  │ Animation-  │  │ Sound-  │  │
              │ Validator │  │ Manager ... │  │ Manager │  │
              └────┬──────┘  └──────┬──────┘  └─────────┘  │
                   ▼                ▼                      │
              ┌── model ──┐   ┌─ graphics ─┐ ◄─────────────┘
              │ Board,    │   │ PieceRende-│
              │ Piece...  │   │ rer, Theme │
              └───────────┘   └────────────┘
```

- **`model` và `logic` không import bất kỳ thứ gì của Swing/AWT** — có thể chạy luật cờ trong
  console, viết test, hoặc gắn AI mà không đụng tới giao diện.
- UI chỉ nhận `ReadableBoard` (interface chỉ đọc), không thể sửa bàn cờ trực tiếp.
- Mọi thay đổi trạng thái đi qua `GameController → Game`, và `Game` luôn đối chiếu nước đi với
  danh sách nước hợp lệ trước khi thực hiện.

### 1.3. Luồng xử lý một nước đi

1. Người chơi click / kéo-thả → `ChessPanel` đổi pixel thành ô (`BoardGeometry.squareAt`).
2. `GameController` xác định: chọn quân, bỏ chọn, đi quân, hay mở bảng phong cấp.
3. `Game.makeMove()` → `Board.makeMove()`, cập nhật lượt, đồng hồ 50 nước, khóa thế cờ (lặp 3 lần),
   đánh giá trạng thái (`GameStatusEvaluator`), sinh ký hiệu SAN, lưu `MoveRecord`, báo cho listener.
4. Controller thêm animation (`MoveAnimation`, `CaptureAnimation`, `PromotionAnimation`,
   `CheckAnimation`/`CheckmateAnimation`...) và hẹn giờ phát âm thanh đúng lúc quân chạm ô đích.
5. `AnimationManager` chạy `javax.swing.Timer` ~60 FPS trên EDT, tự dừng khi không còn hiệu ứng.

> **Mô hình state-first:** trạng thái ván cờ được cập nhật **ngay lập tức**, animation chỉ là lớp
> trình diễn. Vì vậy Undo / Restart / đi liên tiếp khi animation chưa xong không bao giờ làm
> sai lệch dữ liệu (đã kiểm chứng bằng stress test, xem mục 7).

### 1.4. Các nguyên tắc OOP / SOLID / design pattern đã dùng

| Nguyên tắc / Pattern | Ở đâu |
|---|---|
| **Encapsulation** | `Piece.moveCount` chỉ Board (cùng package) được sửa; `Position`, `Move`, `MoveRecord` bất biến; UI chỉ thấy `ReadableBoard` |
| **Inheritance (không lạm dụng)** | `Piece → SlidingPiece → Queen/Rook/Bishop`, `Piece → SteppingPiece → Knight/King`, `Piece → Pawn`: lớp trung gian gom đúng phần code dùng chung |
| **Polymorphism** | `piece.generatePseudoLegalMoves()`, `piece.attacks()`; `Animation.render()`; `PieceRenderer.draw()` |
| **Abstraction** | Abstract class `Piece`, `SlidingPiece`, `SteppingPiece`, `AbstractAnimation`; interface `Animation`, `PieceRenderer`, `ChessView`, `GameListener`, `ReadableBoard`, `Easing` |
| **Composition** | `Game` sở hữu `Board`, `MoveHistory`; các animation chứa `ParticleSystem`; `ChessFrame` lắp ráp panel |
| **S** – Single Responsibility | Board chỉ lưu/thực hiện nước; MoveValidator chỉ kiểm tra luật; SanFormatter chỉ sinh ký hiệu... |
| **O** – Open/Closed | Thêm hiệu ứng mới = thêm lớp `Animation`, không sửa `AnimationManager`; thêm theme = thêm hằng `BoardTheme` |
| **L** – Liskov | Mọi `Piece` con dùng được ở bất kỳ đâu cần `Piece` |
| **I** – Interface Segregation | `ReadableBoard` (đọc) tách khỏi `Board` (ghi); `ChessView` chỉ 2 phương thức |
| **D** – Dependency Inversion | Controller phụ thuộc `ChessView` (interface), không phụ thuộc `ChessFrame` |
| Strategy | `PieceRenderer` (vector / ảnh PNG) |
| Template Method | `AbstractAnimation` (timing chung, lớp con chỉ vẽ), `SlidingPiece`/`SteppingPiece` |
| Observer | `GameListener` — `ChessFrame` cập nhật bảng thông tin khi ván cờ thay đổi |
| Factory | `PieceFactory` |
| MVC | Model (`model`, `logic`) – View (`ui`) – Controller (`controller`) |

### 1.5. Điều chỉnh so với cấu trúc gợi ý

- **Thêm package `controller`**: `GameController` cần biết animation và âm thanh, nếu đặt trong
  `logic` thì logic sẽ phụ thuộc UI — vi phạm yêu cầu "tách biệt Game Logic và UI".
- **Thêm package `graphics`**: những thứ vẽ dùng chung cho cả `ui` và `animation`
  (`BoardGeometry`, `PieceRenderer`, `BoardTheme`) — tránh phụ thuộc vòng `ui ↔ animation`.
- **Không cần thư viện ngoài nào.** Thư mục `resources/images` và `resources/sounds` là **tùy chọn**:
  bỏ ảnh PNG / file WAV vào đó thì game tự dùng, không có thì dùng bản vẽ vector / âm tổng hợp.

---

## 2. Vai trò từng class và quan hệ giữa chúng

### `model` — dữ liệu bàn cờ (18 file)

| Class | Vai trò |
|---|---|
| `PieceColor` (enum) | Trắng/Đen; hướng đi của tốt, hàng xuất phát, hàng phong cấp |
| `PieceType` (enum) | Loại quân, ký hiệu (K, Q, R, B, N, P), giá trị vật chất |
| `Position` | Ô cờ bất biến (file, rank), có cache 64 instance, đổi qua lại ký hiệu "e4" |
| `MoveType` (enum) | NORMAL, DOUBLE_PAWN_PUSH, EN_PASSANT, CASTLE_KINGSIDE/QUEENSIDE, PROMOTION |
| `Move` | Nước đi bất biến: from, to, quân đi, quân bị ăn (+ ô của nó), loại nước, quân phong cấp |
| `Piece` (abstract) | Quân cờ: màu, số lần đã đi; 3 phương thức trừu tượng `getType`, `generatePseudoLegalMoves`, `attacks` |
| `SlidingPiece` (abstract) | Logic trượt dùng chung cho Hậu/Xe/Tượng — lớp con chỉ khai báo hướng |
| `SteppingPiece` (abstract) | Logic bước 1 lần dùng chung cho Mã/Vua — lớp con chỉ khai báo offset |
| `King, Queen, Rook, Bishop, Knight, Pawn` | 6 quân cụ thể; King thêm nước nhập thành, Pawn có đi 2 ô, ăn chéo, en passant, phong cấp |
| `PieceFactory` | Tạo quân theo loại (nơi duy nhất biết các lớp con) |
| `ReadableBoard` (interface) | Giao diện chỉ đọc của bàn cờ dành cho UI |
| `Board` | Mảng 8x8, ô en passant; `makeMove` / `undoMove` đối xứng tuyệt đối |
| `FenParser` | Đọc chuỗi FEN thành thế cờ (dùng cho test và nạp thế cờ) |

### `logic` — luật cờ và vòng đời ván (9 file)

| Class | Vai trò |
|---|---|
| `MoveValidator` | Lọc nước giả hợp lệ → hợp lệ: thử đi rồi kiểm tra Vua có bị chiếu; kiểm tra an toàn khi nhập thành |
| `GameStatusEvaluator` | Chiếu, chiếu hết, hết nước (stalemate), hòa 50 nước, lặp 3 lần, không đủ quân |
| `GameStatus` (enum) | Trạng thái ván + mô tả |
| `Game` | Quản lý ván: lượt, lịch sử, đồng hồ 50 nước, make/undo/reset, danh sách nước hợp lệ hiện tại |
| `MoveHistory` | Ngăn xếp `MoveRecord`, đếm số lần lặp của thế cờ |
| `MoveRecord` | Một nước đã đi + SAN + dữ liệu để undo |
| `SanFormatter` | Sinh ký hiệu SAN chuẩn (Nf3, exd5, Raxd1, O-O, e8=Q+, Qh4#) |
| `PositionKey` | Khóa thế cờ theo luật FIDE (xếp quân + lượt + quyền nhập thành + en passant khả thi) |
| `GameListener` (interface) | Observer nhận sự kiện từ Game |

### `controller` (2 file)

| Class | Vai trò |
|---|---|
| `ChessView` (interface) | Những gì controller cần từ UI: `repaintBoard()`, `refreshInfo()` |
| `GameController` | Xử lý click / kéo-thả / phong cấp / undo / ván mới; kích hoạt animation và âm thanh |

### `animation` (15 file)

| Class | Hiệu ứng |
|---|---|
| `Animation` (interface), `AbstractAnimation`, `Easing`, `RenderLayer` | Hợp đồng chung, timing + easing, lớp vẽ |
| `AnimationManager` | Timer 60 FPS, danh sách hiệu ứng, ô bị ẩn, tự dừng khi rảnh |
| `MoveAnimation` | Trượt ease-in-out, "nhấc" quân lên, bóng đổ, vệt mờ phía sau |
| `CaptureAnimation` | Quân bị ăn fade-out + scale-down + nghiêng + bị hất theo hướng va chạm, vầng sáng và tia lửa |
| `PromotionAnimation` | Tốt tan vào ánh sáng, quân mới nở ra (ease-out-back), vòng sóng, tia lửa bay lên |
| `CheckAnimation` | Ô Vua đỏ nhịp đập, sóng xung kích, Vua rung |
| `CheckmateAnimation` | Vua đổ nghiêng (ease-out-bounce), ô đỏ rực, mưa tia lửa |
| `GameOverBannerAnimation` | Banner CHECKMATE / DRAW trượt lên và hiện dần |
| `SelectionAnimation` | Vòng sáng lan ra khi chọn quân |
| `FadeInAnimation` | Quân bị ăn hiện lại khi Undo |
| `IntroAnimation` | Quân rơi xuống theo làn sóng khi bắt đầu ván |
| `ParticleSystem` | Hệ hạt tia lửa (dùng chung qua composition) |

### `graphics` (7 file), `audio` (3 file), `ui` (11 file), `main` (1 file)

| Class | Vai trò |
|---|---|
| `BoardGeometry` | Đổi ô ↔ pixel, hỗ trợ lật bàn cờ |
| `PieceRenderer` (interface), `VectorPieceRenderer`, `ImagePieceRenderer` | Strategy vẽ quân; vector mặc định, PNG nếu có; hỗ trợ màn hình HiDPI |
| `BoardTheme`, `MarbleTexture`, `UiFonts` | 4 theme, texture đá cẩm thạch procedural, chọn font |
| `SoundManager`, `SoundSynthesizer`, `SoundEffect` | Phát âm thanh không chặn UI, tự tắt nếu máy không có thiết bị âm thanh |
| `ChessFrame` | Composition root: tạo và nối mọi thành phần, phím tắt |
| `ChessPanel` | Vẽ bàn cờ theo lớp; nhận chuột |
| `SidePanel`, `PlayerCard`, `StatusIndicator`, `MoveHistoryPanel` | Bảng bên phải |
| `PromotionPicker`, `NewGameDialog`, `ModernButton`, `DarkScrollBarUI`, `UiColors` | Thành phần giao diện |
| `Main` | Điểm khởi chạy |

---

## 3. Sơ đồ UML

Hai sơ đồ PNG (sinh bằng Graphviz) và file PlantUML đầy đủ:

- `docs/uml-1-model-logic.png` — tầng luật cờ
- `docs/uml-2-app-layers.png` — controller, animation, graphics, audio, ui
- `docs/uml.puml` — mở bằng plugin **PlantUML Integration** trong IntelliJ để xem / chỉnh sửa

![UML model + logic](docs/uml-1-model-logic.png)

![UML app layers](docs/uml-2-app-layers.png)

Ký hiệu: mũi tên tam giác rỗng = kế thừa / cài đặt interface (nét đứt); hình thoi đặc = composition;
hình thoi rỗng = aggregation; mũi tên nét liền = association; nét đứt = dependency.

---

## 4. Cấu trúc project

```
ChessGame/
├── src/
│   ├── main/        Main.java
│   ├── model/       PieceColor, PieceType, Position, MoveType, Move, Piece, SlidingPiece,
│   │                SteppingPiece, King, Queen, Rook, Bishop, Knight, Pawn, PieceFactory,
│   │                ReadableBoard, Board, FenParser
│   ├── logic/       Game, MoveValidator, GameStatus, GameStatusEvaluator, MoveHistory,
│   │                MoveRecord, SanFormatter, PositionKey, GameListener
│   ├── controller/  GameController, ChessView
│   ├── animation/   Animation, AbstractAnimation, AnimationManager, Easing, RenderLayer,
│   │                MoveAnimation, CaptureAnimation, PromotionAnimation, FadeInAnimation,
│   │                SelectionAnimation, CheckAnimation, CheckmateAnimation,
│   │                GameOverBannerAnimation, IntroAnimation, ParticleSystem
│   ├── graphics/    BoardGeometry, PieceRenderer, VectorPieceRenderer, ImagePieceRenderer,
│   │                BoardTheme, MarbleTexture, UiFonts
│   ├── audio/       SoundManager, SoundSynthesizer, SoundEffect
│   └── ui/          ChessFrame, ChessPanel, SidePanel, PlayerCard, StatusIndicator,
│                    MoveHistoryPanel, PromotionPicker, NewGameDialog, ModernButton,
│                    DarkScrollBarUI, UiColors
├── test/tests/      ChessRulesTest.java   (125 kiểm tra: perft + tình huống, không cần JUnit)
├── resources/
│   ├── images/      (tùy chọn) wK.png ... bP.png
│   └── sounds/      (tùy chọn) move.wav, capture.wav, check.wav ...
├── docs/            UML, ảnh chụp màn hình
├── .idea/ + ChessGame.iml   cấu hình IntelliJ có sẵn (2 run configuration)
├── run.bat / run.sh         biên dịch + chạy game không cần IDE
└── test.bat / test.sh       biên dịch + chạy bộ test
```

## 5. Source code

Toàn bộ **66 file nguồn + 1 file test (~7.200 dòng)** nằm trong `src/` và `test/` theo đúng
đường dẫn ở mục 4. Mỗi file có đủ code, không rút gọn, có chú thích tiếng Việt giải thích
vai trò class và các đoạn logic quan trọng.

---

## 6. Chạy project trên IntelliJ IDEA

**Yêu cầu:** JDK 17 trở lên (đã thử với JDK 21), IntelliJ IDEA Community hoặc Ultimate.

1. Giải nén, rồi trong IntelliJ chọn **File → Open…** và chọn thư mục `ChessGame`
   (thư mục chứa `ChessGame.iml`). Chọn **Trust Project** nếu được hỏi.
2. Nếu IntelliJ báo *"Project JDK is not defined"*: **File → Project Structure → Project →
   SDK** → chọn JDK 17+ (hoặc *Download JDK…*), **Language level = 17**.
3. Kiểm tra các thư mục đã được đánh dấu sẵn: `src` = Sources Root (xanh dương),
   `test` = Test Sources Root (xanh lá), `resources` = Resources Root.
   Nếu chưa: chuột phải thư mục → **Mark Directory as**.
4. Góc trên bên phải chọn run configuration **Chess_Team8** → bấm ▶ (Shift+F10).
   *(Hoặc mở `src/main/Main.java` → bấm ▶ cạnh `main`.)*
5. Chạy test: chọn **Chess Rules Test** → ▶. Kết quả mong đợi: `125 passed, 0 failed`.

**Không dùng IDE:** chạy `run.bat` (Windows) / `./run.sh` (macOS, Linux) để chơi,
`test.bat` / `./test.sh` để chạy test.

### Thao tác trong game

| Thao tác | Cách làm |
|---|---|
| Đi quân | Click quân rồi click ô đích, **hoặc** kéo-thả |
| Bỏ chọn | Click lại quân đang chọn, click ô trống, chuột phải, hoặc Esc |
| Phong cấp | Đi tốt tới hàng cuối → chọn quân trong bảng hiện ra (click ngoài để hủy) |
| Undo | Nút **Undo**, `Ctrl+Z` hoặc phím ← |
| New Game | Nút **New Game** / `Ctrl+N` — chọn tên, theme bàn cờ, hướng bàn, âm thanh |
| Restart | Nút **Restart** / `Ctrl+R` — bắt đầu lại với thiết lập hiện tại (có xác nhận) |
| Lật bàn cờ / Âm thanh | `F` / `M` |
| Khi ván kết thúc | Click lên bàn cờ để ẩn/hiện banner và xem thế cờ cuối |

---

## 7. Kiểm tra, sửa lỗi và các trường hợp đặc biệt

### 7.1. Đã kiểm tra

- **Biên dịch** với `javac --release 17` — 0 lỗi.
- **Perft** trên 5 thế cờ chuẩn (khai cuộc tới độ sâu 4 = 197.281 nút, Kiwipete độ sâu 3 = 97.862
  nút, ...) — khớp 100% số liệu chuẩn. Perft là phép thử khắt khe nhất cho bộ sinh nước: sai một
  chi tiết nhỏ ở nhập thành, en passant hay quân bị ghim là con số lệch ngay.
- **91 kiểm tra tình huống** luật cờ (mục 8) — tổng cộng 125 kiểm tra kể cả perft, tất cả đều pass.
- **Stress test giao diện**: 15 ván × 120 nửa nước ngẫu nhiên đi qua đúng `GameController`
  (như người click), xen 12% Undo trong lúc animation đang chạy, sau đó Undo toàn bộ và so FEN
  với thế ban đầu — không có ngoại lệ, FEN khớp tuyệt đối. Chạy cả ở tỉ lệ màn hình 100% và 150%.
- Chạy trên máy **không có thiết bị âm thanh**: SoundManager tự tắt, game vẫn chạy bình thường.

### 7.2. Lỗi phát hiện trong quá trình kiểm tra và cách sửa

| Hiện tượng | Nguyên nhân | Cách sửa |
|---|---|---|
| Hiệu ứng ăn quân gần như không thấy | Quân bị ăn được vẽ **dưới** quân tấn công đang bay tới | Vẽ quân bị ăn **trên**, bắt đầu mờ từ 45% quãng đường, thêm hiệu ứng bị "hất" theo hướng va chạm |
| Vua đổ khi chiếu hết lòi ra ngoài mép bàn | Xoay quanh điểm chân làm đế quân tràn xuống dưới | Giảm góc đổ, dời điểm xoay lên theo tiến độ |
| Timer animation có thể chạy mãi | `CaptureAnimation` chỉ kết thúc sau khi đã vẽ ít nhất 1 lần (nếu cửa sổ bị ẩn thì không bao giờ) | Điều kiện kết thúc chỉ dựa vào thời gian + hạt sáng |
| Quân và bàn cờ bị mờ trên laptop scale 125–150% | Ảnh cache theo kích thước logic | Vẽ ảnh theo kích thước pixel thật (`deviceScale`) rồi thu nhỏ |
| Dòng trạng thái "Check" bị cắt chữ | Mô tả quá dài | Rút gọn nội dung |

### 7.3. Các trường hợp đặc biệt được xử lý đúng

- Quân bị ghim không được đi; Vua không được đi vào ô bị tấn công, kể cả ô "sau lưng" Vua trên
  đường tấn công của quân trượt (vì kiểm tra sau khi thực sự di chuyển Vua).
- Nhập thành: Vua/Xe chưa từng di chuyển, ô giữa trống, Vua **không đang bị chiếu**, không đi qua
  và không đến ô bị tấn công. Xe hoặc ô b1/b8 bị tấn công **vẫn được** nhập thành xa.
  Xe đi rồi quay về chỗ cũ vẫn **mất** quyền nhập thành; Undo trả lại quyền (dùng bộ đếm thay vì boolean).
- Bắt tốt qua đường chỉ hợp lệ ngay nước kế tiếp; **bị cấm nếu làm lộ Vua theo hàng ngang**
  (hai tốt cùng rời hàng 5).
- Phong cấp đủ 4 lựa chọn (kể cả phong cấp dưới – underpromotion), phong cấp kèm ăn quân; Undo trả lại
  đúng object Tốt ban đầu.
- Chiếu hết ưu tiên hơn các luật hòa; nước đi tạo chiếu hết đồng thời ở nước thứ 100 vẫn là chiếu hết.
- Lặp 3 lần so theo đúng FIDE (xếp quân + lượt + quyền nhập thành + en passant **thực sự khả thi**).
- Không đủ quân: K-K, K+B-K, K+N-K, K+B-K+B cùng màu ô. K+N+N-K **không** tự động hòa (vẫn có thể chiếu hết nếu đối phương sai).
- Undo / Restart / New Game khi animation đang chạy, khi đang chờ chọn quân phong cấp, sau khi chiếu hết.
- Đổi kích thước cửa sổ, lật bàn cờ giữa lúc animation chạy (animation lưu vị trí theo ô, không theo pixel).

> Ghi chú luật: game tự tuyên bố hòa ở mốc 50 nước và lặp 3 lần (cho tiện khi chơi cùng máy);
> theo FIDE đây là quyền "đòi hòa", còn tự động hòa là ở mốc 75 nước / lặp 5 lần.

---

## 8. Test case: luật cờ và animation

### 8.1. Test tự động (`test/tests/ChessRulesTest.java`)

| Nhóm | Test case | Kết quả mong đợi |
|---|---|---|
| Perft | Khai cuộc, độ sâu 1–4 | 20 / 400 / 8.902 / 197.281 |
| Perft | Kiwipete (nhập thành, ghim, en passant, phong cấp), độ sâu 1–3 | 48 / 2.039 / 97.862 |
| Perft | Position 3, độ sâu 1–4 | 14 / 191 / 2.812 / 43.238 |
| Perft | Position 4, độ sâu 1–3 | 6 / 264 / 9.467 |
| Perft | Position 5, độ sâu 1–3 | 44 / 1.486 / 62.379 |
| Perft | Sau mỗi lần perft | make/undo trả bàn cờ về nguyên trạng |
| Cơ bản | Thế ban đầu | 20 nước, Mã b1 có 2 nước, Xe a1 có 0 nước, không đi được quân đối phương |
| Cơ bản | Mã e2 bị Xe e8 ghim | Mã không có nước nào |
| Cơ bản | Vua cạnh Xe đối phương | Không đi vào ô bị tấn công, được ăn Xe không được bảo vệ |
| Cơ bản | Đang bị chiếu | Chỉ nước giải chiếu hợp lệ, không nhập thành |
| Nhập thành | Cả hai phía | O-O / O-O-O, Vua và Xe đúng ô, SAN đúng |
| Nhập thành | Ô f1/d1 bị tấn công; ô g1 bị tấn công | Không được nhập thành phía đó |
| Nhập thành | Xe đi rồi quay về | Mất quyền; Undo hết → có lại quyền |
| Nhập thành | Ô b1 bị tấn công | Vẫn nhập thành xa được |
| En passant | e4-e5 … d7-d5 | Có `exd6`, tốt d5 biến mất, SAN `exd6` |
| En passant | Đi nước khác trước | Mất quyền bắt tốt qua đường |
| En passant | Thế `8/2p5/8/KP5r/...` sau c7-c5 | `bxc6` bị cấm (lộ Vua) |
| Phong cấp | a7-a8 thành Q, N, R, B | Đúng quân, SAN `a8=Q`…, Undo trả Tốt |
| Phong cấp | a7xb8 | SAN `axb8=Q+`, Undo trả Xe đen |
| Chiếu hết | Fool's mate, Scholar's mate | CHECKMATE, người thắng đúng, SAN `Qh4#`, `Qxf7#` |
| Hòa | Stalemate (2 thế) | STALEMATE |
| Hòa | K-K, K+B-K, K+N-K, K+B-K+B cùng màu | DRAW_INSUFFICIENT_MATERIAL |
| Hòa | K+B-K+B khác màu, K+R-K, K+N+N-K | Không hòa |
| Hòa | Lặp thế 3 lần (Nf3 Nf6 Ng1 Ng8 ×2) | DRAW_THREEFOLD_REPETITION; Undo → hết hòa |
| Hòa | Nửa nước thứ 100 | DRAW_FIFTY_MOVE; đi tốt reset đồng hồ |
| Undo | Undo 10 nước | FEN trùng thế ban đầu |
| Undo | Undo sau chiếu hết / nhập thành / en passant | Ván tiếp tục, thế cờ khôi phục chính xác |
| SAN | Hai Xe / hai Mã cùng tới một ô | `Rac1`, `R1a3`, `Nbd4` |

### 8.2. Test thủ công cho giao diện và animation

| # | Thao tác | Kết quả mong đợi |
|---|---|---|
| A1 | Mở game | Quân "rơi" xuống theo làn sóng, có âm khởi đầu |
| A2 | Click Tốt e2 | Ô e2 vàng, vòng sáng lan ra, chấm e3/e4 "nở" ra (ease-out-back) |
| A3 | Rê chuột qua e4 | Ô e4 tô vàng nhạt, chấm phóng to |
| A4 | Click e4 | Tốt trượt mượt (≈280 ms, ease-in-out), nhấc lên, có bóng và vệt mờ; e2 và e4 được tô là nước gần nhất; lịch sử hiện `1. e4` |
| A5 | Kéo-thả quân | Quân theo con trỏ (phóng to, có bóng), ô gốc còn "bóng ma"; thả ô sai → quân về chỗ cũ |
| A6 | Ăn quân (1.e4 d5 2.exd5) | Quân bị ăn thu nhỏ, mờ dần, nghiêng và bị hất ra, vầng sáng + tia lửa vàng; thẻ người chơi hiện quân đã ăn và +1 |
| A7 | Nhập thành | Vua và Xe cùng trượt; SAN `O-O` |
| A8 | Bắt tốt qua đường | Ô đích có vòng tròn gợi ý; tốt bị bắt ở ô bên cạnh biến mất có hiệu ứng |
| A9 | Chiếu | Ô Vua đỏ nhịp đập, sóng đỏ lan ra, Vua rung; ô trạng thái "Check!" đỏ nhấp nháy; âm báo chiếu |
| A10 | Phong cấp | Bảng 4 quân hiện ra; chọn → tốt tan, quân mới nở ra cùng tia lửa; click ngoài → hủy |
| A11 | Chiếu hết (Fool's mate) | Vua đổ nghiêng có nảy, mưa tia lửa, banner CHECKMATE "Black wins · 0 - 1"; click bàn cờ để ẩn/hiện banner |
| A12 | Undo nhiều lần liên tiếp thật nhanh | Quân trượt ngược về, quân bị ăn hiện lại; không lỗi, không quân "ma" |
| A13 | Đi quân liên tục khi animation chưa xong | Animation cũ kết thúc ngay, nước mới chạy bình thường |
| A14 | Restart / New Game giữa ván, kể cả khi đang chờ phong cấp | Restart hỏi xác nhận, New Game mở hộp thoại thiết lập; quân được xếp lại có hiệu ứng, lịch sử trống |
| A15 | Kéo giãn cửa sổ, nhấn F lật bàn | Bàn cờ co giãn sắc nét; tọa độ, thẻ người chơi đổi chỗ đúng |
| A16 | Stalemate / lặp 3 lần | Banner DRAW kèm lý do, ô trạng thái "Draw" |

---

## Hướng mở rộng

- Thêm AI (minimax + alpha-beta) — chỉ cần dùng `Game`/`MoveValidator`, không sửa UI.
- Xuất/nhập PGN (đã có `MoveHistory.toPgnMoveText()` và `FenParser`).
- Đồng hồ thi đấu, chơi qua mạng (socket) bằng cách thêm một `GameListener` mới.

## Playable game modes

The game hub now exposes three local experiences backed by the same `Game` / `MoveValidator` rules:

- **Play a Friend / Quick Match / Rapid / Blitz / Bullet / Practice**: two people take turns on the same device. Rapid and Blitz use the existing in-game clock controls.
- **Play vs AI**: White is the human and Black is Chess_Team8 AI. Select Beginner, Easy, Medium, Hard, or Expert (search depth 1–5). The AI searches off the Swing event-dispatch thread and its move is revalidated by `Game` before being applied.
- **Puzzle Arena**: solve curated FEN positions. Incorrect moves reset the current position; correct moves show an explanation and advance to the next puzzle. The current curated set contains three tactical exercises; every stored solution is validated against legal moves at startup.

Controls: use the side-panel Undo button or `Ctrl+Z`. In AI mode, Undo takes back a full human/AI turn; in Puzzle Arena it restarts the current exercise. Restart resets the current game or exercise.

Run `sh test.sh` (or `test.bat` on Windows) to execute the chess rules suite and the AI/puzzle integration smoke tests.

## How to Play & Puzzle celebrations

- The main menu's **HOW TO PLAY** button opens a visual guide for all six pieces, with movement maps and Vietnamese explanations.
- The guide also explains castling, en passant, promotion, check and checkmate.
- In Puzzle Arena, a correct solution opens an animated celebration scene with gold/teal particles, the tactical explanation, progress, and a Next Challenge action. Puzzle loading no longer interrupts every challenge with an introductory modal.


## Fantasy Match Results & Local Profile

- Khi một ván Local 2P hoặc AI kết thúc bằng chiếu hết/hòa, Chess_Team8 mở màn hình kết quả phong cách fantasy với nền chuyển sắc, hạt sáng chuyển động và nút Play Again / Main Menu.
- Hết giờ cũng mở màn hình kết quả tương tự; kết quả chỉ được ghi một lần cho mỗi ván.
- `profile.PlayerStats` lưu số trận, hòa, số ván thắng theo màu, kết quả người chơi-vs-AI và số puzzle đã giải vào `~/.chess_team8/profile.properties` (tự chuyển dữ liệu từ thư mục `.aurumchess` cũ nếu tìm thấy). Không cần tài khoản hoặc kết nối mạng.
- Nút hồ sơ `LOCAL PLAYER` trên menu mở dashboard thống kê. Dữ liệu được đọc lại từ file khi khởi động ứng dụng.
- Test bổ sung `tests.PlayerStatsTest` xác minh dữ liệu profile vẫn còn sau khi tạo lại đối tượng `PlayerStats`.
