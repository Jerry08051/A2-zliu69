# A2-zliu69 中文设计思路说明

> 课程：PROG2004 面向对象编程（Object Oriented Programming）
> 作业：Assessment 2 —— 主题公园景点与游客管理系统
> 语言：Java（默认包，源码在 `src/`，编译输出在 `out/`）
> 说明：本文档说明本系统一共设计了哪些类、每个类包含哪些成员、成员是如何放进类的、是否具备增删改查功能、对象之间如何调用，以及集合、I/O、并发部分的选型理由。

---

## 一、总体设计

系统模拟主题公园一天的运营：员工操作景点，游客排队、被接待，景点按周期运行；系统要记录排队队列、已接待历史，能把数据备份到文件并在重启后恢复，最后让多个景点并发运行并统计全园已接待人次。

程序**没有图形界面**，所有结果通过控制台日志输出；`AssignmentTwo.main` 按注释分成 8 段，分别对应作业的 Part 1–8；末尾另附一个控制台交互菜单，可以录入新游客、查看队列/历史、运行周期、保存与读取。

### 1.1 类与接口一览（共 13 个类型）

| 序号 | 类型名 | 种类 | 职责 |
|---|---|---|---|
| 1 | `Person` | 抽象类 | 抽取员工与游客共有的 ID、姓名、年龄及校验 |
| 2 | `Visitor` | 普通类（继承 Person，实现 Comparable） | 游客：票种、按年龄排序、按姓名+票种排序 |
| 3 | `Staff` | 普通类（继承 Person） | 员工：岗位、执行安全检查 |
| 4 | `Inspectable` | 接口 | “可被检查”的统一契约（Ride、Toilet 实现） |
| 5 | `InspectionStatus` | 枚举 | 检查状态：开放 / 检查中关闭 / 已检查 |
| 6 | `InspectionState` | 包内私有辅助类 | 复用的检查状态、结果记录与日志 |
| 7 | `Toilet` | 普通类（实现 Inspectable） | 非景点设施，同样可被检查 |
| 8 | `Attraction` | 抽象类 | 景点公共状态与运行周期模板 |
| 9 | `Ride` | 普通类（继承 Attraction，实现 Inspectable） | 骑乘设施：有人、有操作员、未关闭才运行 |
| 10 | `Show` | 普通类（继承 Attraction） | 演出：有操作员即可空场演出 |
| 11 | `ThemePark` | 普通类 | 全园管理：景点索引、人次统计、去重游客 |
| 12 | `ParkStore` | 普通类 | 文件备份与恢复，容错处理缺失/损坏数据 |
| 13 | `AttractionCycleTask` | 普通类（实现 Runnable） | 并发任务：在工作线程上运行某个景点的若干周期 |
| 14 | `AssignmentTwo` | 主类 | 入口、8 段演示、交互菜单与辅助打印方法 |

---

## 二、每个类的成员与设计

### 2.1 `Person`（抽象父类）

**成员字段（全部 `private final`，外部只能读不能直接改）**

| 字段 | 类型 | 含义 |
|---|---|---|
| `id` | `String` | 纯数字身份编号 |
| `name` | `String` | 姓名（去除首尾空格） |
| `age` | `int` | 年龄（限制在 0–120） |

**成员方法**

- 受保护构造器 `Person(String id, String name, int age)`：进入类前先做校验。
- `validateId / validateName / validateAge`：私有静态校验方法，分别拒绝空编号、空姓名、越界年龄。
- `getId() / getName() / getAge()`：受控读取。
- `equals(Object)` / `hashCode()`：以 **ID** 判定是否同一个人。
- `toString()`：返回 `ID xxx | 姓名 | age 年龄`，直接打印对象即可看到详情。

**成员如何进入类**：通过构造器参数传入，校验通过后存入 `final` 字段；没有对外的 setter，对象一旦创建就不会进入非法状态。

**增删改查**：本身不做集合管理；提供读取（查）与身份比较，供子类和集合使用。

---

### 2.2 `Visitor`（游客，继承 `Person`）

**新增字段**

| 字段 | 类型 | 含义 |
|---|---|---|
| `ticketType` | `String` | 票种：Adult / Child / Senior |

**常量与比较器**

- `ADULT / CHILD / SENIOR`：三种合法票种。
- `BY_NAME_THEN_TICKET`：静态比较器，先按姓名，姓名相同再按票种，最后用 ID 兜底。

**成员方法**

- 全参构造器 `Visitor(id, name, age, ticketType)`；便捷构造器 `Visitor(id, name, age)`，票种默认 Adult。
- `validateTicketType`：校验票种是否在允许范围内。
- `getTicketType()`：读取票种。
- `compareTo(Visitor)`：实现 `Comparable<Visitor>`，按年龄自然排序，同年龄再按姓名、ID。
- `toString()`：在父类详情后追加票种。

**成员如何进入类**：构造器传入；票种经规范化（首字母大写）后保存。

**增删改查**：游客被加入队列（`Attraction.joinLine`）、记入历史（`Attraction.recordServed`）、按 ID 判断是否已存在（`hasServed`，依赖 `equals`）。

---

### 2.3 `Staff`（员工，继承 `Person`）

**新增字段**

| 字段 | 类型 | 含义 |
|---|---|---|
| `role` | `String` | 岗位，如 Operator / Inspector |

**成员方法**

- 全参构造器与默认岗位（Operator）的便捷构造器。
- `validateRole`：拒绝空岗位。
- `getRole()`：读取岗位。
- `performInspection(Inspectable item)`：对“可检查对象”执行检查——先关闭、记录结果、再重开；同一个方法既能检查 Ride，也能检查 Toilet。
- `toString()`：追加岗位。

**成员如何进入类**：构造器传入并校验；岗位在对象生命周期内不变。

**增删改查**：员工被指派给景点（`Attraction.assignOperator`）、撤下（`removeOperator`）；检查结果写入被检查对象。

---

### 2.4 `Inspectable`（接口）

**契约方法**

| 方法 | 作用 |
|---|---|
| `closeForInspection()` | 检查期间关闭对象，禁止使用 |
| `recordInspectionResult(String result)` | 记录检查结果 |
| `reopenAfterInspection()` | 检查结束后重新开放 |
| `isClosed()` | 报告是否处于关闭状态 |
| `getInspectionReport()` | 返回对象与状态的简短报告 |

**设计理由**：Ride 与 Toilet 之间没有共同祖先，Java 用接口定义一份可复用契约；接口里只放检查相关的行为，不放景点运营逻辑（厕所没有排队和接待）。

---

### 2.5 `InspectionStatus`（枚举）

取值：`OPEN`（开放）、`CLOSED_FOR_INSPECTION`（检查中关闭）、`INSPECTED`（已检查并重开）。用枚举而不是字符串，避免出现拼错的状态值。

### 2.6 `InspectionState`（包内私有辅助类）

**字段**：`label`（日志用描述）、`status`（检查状态）、`inspectionResult`（最近一次检查结果）。

**方法**：关闭、记录结果、重开、是否关闭、读取状态/结果、`restore(...)` 从备份恢复、`getReport()` 输出报告。

**设计理由**：Ride 和 Toilet 都需要同一套检查计数与状态，抽取到辅助类中**委托复用**，避免在两个类里复制相同代码。

### 2.7 `Toilet`（厕所，实现 `Inspectable`）

**字段**：`id`、`name`、`inspection`（`InspectionState`）。

**方法**：构造器校验编号与名称；五个接口方法全部委托给 `InspectionState`；另提供备份用的读取与恢复方法。它不是景点，没有队列和历史。

---

### 2.8 `Attraction`（景点抽象父类）

**字段**

| 字段 | 类型 | 含义 |
|---|---|---|
| `id` | `String` | 景点编号，供全园按 ID 查找 |
| `name` | `String` | 景点名称 |
| `batchSize` | `int` | 每个周期最多接待人数 |
| `operator` | `Staff` | 当前操作员，可能为空 |
| `waitingLine` | `Queue<Visitor>` | 排队队列，按到达顺序 |
| `servedHistory` | `List<Visitor>` | 已接待历史（允许同一游客重复出现） |
| `cycleCount` | `int` | 当天已运行周期数 |

**操作员相关**：`assignOperator(Staff)`、`removeOperator()`、`getOperator()`。

**队列相关（Part 3）**：`joinLine(Visitor)`、`serveNext()`、`displayWaitingLine()`、`waitingCount()`。

**历史相关（Part 4）**：`recordServed(Visitor)`、`hasServed(Visitor)`、`servedCount()`、`displayHistory()`、`displayHistoryByAge()`、`displayHistoryByNameThenTicket()`。

**运行周期（Part 5）**：

- `runCycle()`：`final` 模板方法——先问子类能不能运行；不能则打印拒绝原因并返回空列表；能则从队首取一批游客移入历史，周期数 +1，打印本次接待名单。
- 抽象方法 `canRunCycle()`：子类给出“能否开周期”的规则。
- 抽象方法 `refusalReason()`：子类给出不能运行的具体原因。
- 抽象方法 `getTypeLabel()`：返回类型标签（Ride / Show）用于日志。

**备份辅助**：`getWaitingLineCopy()`、`getServedHistoryCopy()`、`restoreCycleCount(int)`、`restoreWaitingVisitor(Visitor)`、`restoreServedVisitor(Visitor)`。

**成员如何进入类**：编号、名称、每批人数由构造器传入并校验；操作员、队列、历史、周期数通过上述方法在运行中维护；对外只返回副本，防止外部直接篡改内部集合。

**增删改查分布**

- 增：`joinLine`、`recordServed`、`restoreWaitingVisitor`、`restoreServedVisitor`
- 删：`serveNext`（从队列取出下一位）
- 改：`assignOperator`、`removeOperator`、`restoreCycleCount`
- 查：`hasServed`、`servedCount`、`waitingCount`、各 getter、各 `display...`

---

### 2.9 `Ride`（骑乘设施）

- 继承 `Attraction`，实现 `Inspectable`，检查状态委托给内部 `InspectionState`。
- `canRunCycle()`：有操作员 **且** 队列非空 **且** 未被检查关闭，才允许运行。
- `refusalReason()`：按“无操作员 → 检查关闭 → 无人排队”的顺序给出具体原因。
- 提供检查结果/状态读取与恢复方法，供备份使用。

### 2.10 `Show`（演出）

- 继承 `Attraction`，**不**实现 `Inspectable`。
- `canRunCycle()`：只要有操作员即可运行，队列空也照常演出，空场也算一个周期。

---

### 2.11 `ThemePark`（全园管理类）

**字段**

| 字段 | 类型 | 含义 |
|---|---|---|
| `attractions` | `Map<String, Attraction>` | 编号 → 景点，单步查找 |
| `distinctVisitors` | `Set<Visitor>` | 当天入园的不同游客（自动去重） |
| `totalServedToday` | `AtomicInteger` | 全园已接待人次（并发下保证计数正确） |

**方法（增删改查）**

- 增：`registerAttraction(Attraction)`——检查编号不重复后登记。
- 删：`removeAttraction(String id)`——按编号移除景点。
- 查：`findAttractionById(String id)`、`seatsServedFor(Attraction)`、`distinctVisitorCount()`、`getTotalServedToday()`、`allAttractions()`、`printAttractionSummary()`。
- 改/汇总：`recordServedBatch(List<Visitor>)`——把一批接待游客加入去重集合，并累加全园人次；`resetTotalServedToday()` 重置总数。

**统计口径**：单个景点的“人次”重复到访分别计数；全园“不同游客”按 ID 去重，同一人来多次只算一次。

---

### 2.12 `ParkStore`（备份与恢复）

**职责**：把全园数据写入单个文本文件，重启后读回并重建可运行的公园。

**记录格式（竖线分隔，一行一条）**

- 景点：`ATTR|RIDE|编号|名称|每批人数|周期数|员工ID|姓名|年龄|岗位|检查结果`
- 景点：`ATTR|SHOW|编号|名称|每批人数|周期数|员工ID|姓名|年龄|岗位`
- 排队游客：`QUEUE|景点编号|游客ID|姓名|年龄|票种`
- 已接待游客：`HIST|景点编号|游客ID|姓名|年龄|票种`

**方法**

- `save(ThemePark, String filePath)`：遍历所有景点及其队列、历史写入文件。
- `load(String filePath)`：先重建景点与操作员，再把排队/历史游客挂回对应景点。
- 容错：文件缺失 → 提示并返回空公园；某一行格式错误/数字非法 → 跳过该行并告警，不影响其余数据；读写资源用 try-with-resources 保证关闭。

**旧数据与新数据**：启动时先从文件读入已有记录；运行中通过菜单录入的新游客，再次保存时会随全园状态一起写回文件。

---

### 2.13 `AttractionCycleTask`（并发任务）

**字段**：`attraction`（要运行的景点）、`park`（汇总用公园）、`cyclesToRun`（运行周期数）。

**方法**：实现 `Runnable.run()`，逐周期调用 `attraction.runCycle()`，再把本次接待名单交给 `park.recordServedBatch(...)`。多个任务提交到线程池即可并行运行。

### 2.14 `AssignmentTwo`（主类）

- `main`：依次调用 Part 1–8 的演示方法，最后进入交互菜单。
- 交互菜单：录入新游客、查看队列、查看历史、运行周期、保存、读取、退出。
- 私有辅助：`printHeading`、`printRule`、菜单选择读取、按编号查找景点等。

---

## 三、对象之间如何调用

```
AssignmentTwo（入口/演示/菜单）
   │  创建并持有
   ├── Staff ──performInspection──▶ Inspectable（Ride / Toilet）
   ├── Visitor
   ├── Ride / Show ──继承──▶ Attraction
   │                              ├── 持有 Queue<Visitor> 排队队列
   │                              └── 持有 List<Visitor> 接待历史
   ├── ThemePark
   │      ├── Map<String, Attraction> 管理全部景点
   │      └── Set<Visitor> 统计去重游客
   ├── ParkStore ──重建──▶ Staff / Visitor / Ride / Show
   └── AttractionCycleTask ──▶ Attraction + ThemePark（线程池并发执行）
```

**典型调用链（运行一个周期）**：
菜单/演示 → `ThemePark.findAttractionById` 找到景点 → `Attraction.runCycle()` → 子类 `canRunCycle()` 判断规则 → 从 `Queue` 取出游客 → 写入 `List` 历史 → `ThemePark.recordServedBatch()` 更新去重集合与全园人次。

**检查调用链**：`Staff.performInspection(item)` → 接口方法 `closeForInspection / recordInspectionResult / reopenAfterInspection` → 委托 `InspectionState` 记录状态。

---

## 四、集合选型理由

| 用途 | 选用集合 | 理由 |
|---|---|---|
| 排队队列 | `LinkedList` 实现 `Queue<Visitor>` | 严格先进先出，人数不限；队首取出、队尾加入都是自然操作，比 List 更贴合队列语义 |
| 接待历史 | `ArrayList<Visitor>` | 允许同一游客重复出现；按服务顺序保存，便于遍历和两种排序 |
| 景点索引 | `HashMap<String, Attraction>` | 按编号单步查找，避免每次遍历全部景点 |
| 去重游客 | `HashSet<Visitor>` | 依靠 `equals/hashCode`（按 ID）自动去重，重复到访只保留一条 |
| 排序 | `Comparable`（按年龄）+ 自定义 `Comparator`（姓名+票种） | 年龄排序作为游客的自然顺序；第二套排序与年龄无关，用独立比较器实现 |

**集合特性对照（视频讲解备用）**：`LinkedList` 保序、不唯一；`ArrayList` 保序、不唯一；`HashMap` 按键查找快、不保证顺序；`HashSet` 保证唯一、不保证顺序。

---

## 五、面向对象四大支柱在代码中的落点

| 支柱 | 落点 | 理由 |
|---|---|---|
| 封装 | 所有字段 `private final`，校验放在构造器，对外只暴露 getter 和业务方法，集合返回副本 | 外部无法把对象改成非法状态，也无法绕过规则直接改内部队列/历史 |
| 继承 | `Person → Staff / Visitor`；`Attraction → Ride / Show` | 共有数据与行为只写一次，子类只补充自己的差异 |
| 抽象 | `Person`、`Attraction` 为抽象类；`Inspectable` 为接口 | 不允许创建“通用景点/通用人”；调用方面向抽象类型提问，而不是检查具体类 |
| 多态 | 全园用统一的 `Attraction` 类型持有 Ride/Show；`canRunCycle()`、`refusalReason()`、`toString()` 各子类行为不同；`performInspection` 形参为 `Inspectable`，可同时接收 Ride 和 Toilet | 同一套代码处理不同类型，新增景点或设施时不必改动调用方 |

---

## 六、容错、并发与持久化要点

- **I/O 容错（Module 5）**：文件找不到、打不开、某行格式错误都被捕获并提示；单行损坏不拖垮整份数据；try-with-resources 确保文件流一定关闭。
- **并发（Module 6）**：用固定大小线程池并行提交多个 `AttractionCycleTask`；主线程 `awaitTermination` 等待全部结束后再报总数；全园人次用 `AtomicInteger`，避免多线程同时自增丢失更新。
- **只使用课程讲过的概念与库**：未引入 JDBC、外部框架或未讲授的高级特性。

---

## 七、可进一步自查的清单

- [x] 员工/游客：ID、姓名、年龄、附加信息齐全；可按年龄排序；可判断同一人。
- [x] 景点家族：共享状态抽父类；Ride/Show 运行规则不同；接口实现可检查契约；Toilet 可检查。
- [x] 队列：按到达顺序加入、取出、展示。
- [x] 历史：记录、判重、计数、两种排序。
- [x] 周期运行：成功与拒绝场景都覆盖；空场演出有体现。
- [x] 全园：按 ID 查找、分景点人次、全园去重游客。
- [x] 备份恢复：可保存、可读回；缺失/损坏文件不崩溃。
- [x] 并发：多景点同时运行，等待结束后输出正确总数。
- [x] 注释：类、字段、方法均有 Javadoc 说明，关键逻辑有行内注释。
