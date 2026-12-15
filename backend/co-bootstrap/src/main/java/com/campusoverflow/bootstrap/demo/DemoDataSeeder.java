package com.campusoverflow.bootstrap.demo;

import com.campusoverflow.identity.api.IdentityApi;
import com.campusoverflow.identity.application.AdminUserService;
import com.campusoverflow.identity.application.CourseService;
import com.campusoverflow.identity.application.CreateCourseCommand;
import com.campusoverflow.identity.application.CreateStaffCommand;
import com.campusoverflow.identity.application.RegisterUserCommand;
import com.campusoverflow.identity.application.UserRegistrationService;
import com.campusoverflow.identity.domain.CourseRole;
import com.campusoverflow.qa.application.command.AnswerCommandService;
import com.campusoverflow.qa.application.command.CommentService;
import com.campusoverflow.qa.application.command.PostCommentCommand;
import com.campusoverflow.qa.application.command.PostQuestionCommand;
import com.campusoverflow.qa.application.command.QuestionCommandService;
import com.campusoverflow.qa.application.command.VoteService;
import com.campusoverflow.qa.domain.TargetType;
import com.campusoverflow.reputation.application.BountyService;
import com.campusoverflow.shared.security.Actor;
import com.campusoverflow.shared.security.Role;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

/**
 * 演示数据（仅 demo profile 生效）：一门课、6 个账号、20 个问题，覆盖提问→回答→投票→认证→采纳→评论→悬赏全链路。
 * 课堂演示与验收时可直接登录查看效果；所有账号密码均为 {@value #PASSWORD}。
 */
@Component
@Profile("demo")
public class DemoDataSeeder implements ApplicationRunner {

    public static final String PASSWORD = "Campus2026";
    private static final Logger log = LoggerFactory.getLogger(DemoDataSeeder.class);

    private final IdentityApi identity;
    private final UserRegistrationService registration;
    private final AdminUserService admins;
    private final CourseService courses;
    private final QuestionCommandService questions;
    private final AnswerCommandService answers;
    private final VoteService votes;
    private final CommentService comments;
    private final BountyService bounties;

    public DemoDataSeeder(IdentityApi identity, UserRegistrationService registration, AdminUserService admins,
                          CourseService courses, QuestionCommandService questions, AnswerCommandService answers,
                          VoteService votes, CommentService comments, BountyService bounties) {
        this.identity = identity;
        this.registration = registration;
        this.admins = admins;
        this.courses = courses;
        this.questions = questions;
        this.answers = answers;
        this.votes = votes;
        this.comments = comments;
        this.bounties = bounties;
    }

    @Override
    public void run(ApplicationArguments args) {
        if (identity.findByDisplayName("系统管理员").isPresent()) {
            log.info("演示数据已存在，跳过初始化");
            return;
        }
        Actor system = new Actor(0L, "system", Role.ADMIN); // 引导用虚拟主体，仅用于创建第一个管理员

        long adminId = admins.createStaff(system, new CreateStaffCommand("admin01", "系统管理员",
                "admin@campus.edu.cn", PASSWORD, Role.ADMIN, "信息中心"));
        Actor admin = new Actor(adminId, "系统管理员", Role.ADMIN);

        long teacherId = admins.createStaff(admin, new CreateStaffCommand("T2001", "王老师", "wang@campus.edu.cn",
                PASSWORD, Role.TEACHER, "计算机工程学院"));
        long taId = admins.createStaff(admin, new CreateStaffCommand("TA3001", "李助教", "li@campus.edu.cn",
                PASSWORD, Role.TA, "计算机工程学院"));
        Actor teacher = new Actor(teacherId, "王老师", Role.TEACHER);
        Actor ta = new Actor(taId, "李助教", Role.TA);

        long mingId = registration.register(new RegisterUserCommand("2023001", "小明", "ming@campus.edu.cn",
                PASSWORD, "计算机工程学院", "计科2301"));
        long hongId = registration.register(new RegisterUserCommand("2023002", "小红", "hong@campus.edu.cn",
                PASSWORD, "计算机工程学院", "计科2301"));
        long gangId = registration.register(new RegisterUserCommand("2023003", "小刚", "gang@campus.edu.cn",
                PASSWORD, "计算机工程学院", "计科2302"));
        Actor ming = new Actor(mingId, "小明", Role.STUDENT);
        Actor hong = new Actor(hongId, "小红", Role.STUDENT);
        Actor gang = new Actor(gangId, "小刚", Role.STUDENT);
        List.of(mingId, hongId, gangId).forEach(id -> admins.verify(admin, id));

        long courseId = courses.create(teacher, new CreateCourseCommand("CS2001", "数据结构", "2026-秋"));
        courses.join(ta, courseId);
        courses.assignRole(teacher, courseId, taId, CourseRole.TA);
        List.of(ming, hong, gang).forEach(s -> courses.join(s, courseId));

        long q1 = questions.post(ming, new PostQuestionCommand(courseId, "红黑树插入新节点后为什么必须旋转？",
                """
                课上讲到红黑树插入后要做变色和旋转，我理解变色是为了维持“红节点不能相邻”，
                但是为什么某些情况下仅靠变色不够、一定要旋转？有没有一个直观的解释方式？

                ```java
                void insertFixup(Node z) { /* ... */ }
                ```
                """, List.of("数据结构", "红黑树")));

        long a1 = answers.submit(hong, q1, """
                关键在于**黑高**这个不变量：变色只能在局部交换红黑属性，不能改变某条路径上的黑节点个数分布；
                当“父节点与叔节点”颜色不同（叔节点为黑）时，单纯变色会破坏黑高平衡，只能通过旋转把子树结构改成
                可以合法变色的形态。可以这样记：**叔红变色、叔黑旋转**。
                """);
        answers.submit(teacher, q1, """
                补充一个动手的办法：用 5、3、7、1、2 这个序列手工插入一遍，
                在每一步画出树并标注黑高，你会看到第 5 个元素插入时不旋转必然出现两个相邻红节点。
                """);

        votes.cast(gang, TargetType.ANSWER, a1, 1);
        votes.cast(ming, TargetType.ANSWER, a1, 1);
        votes.cast(gang, TargetType.QUESTION, q1, 1);
        answers.endorse(teacher, a1);
        answers.accept(ming, q1, a1);
        comments.post(gang, new PostCommentCommand(TargetType.ANSWER, a1, null, "@小红 “叔红变色、叔黑旋转”这个口诀太好记了，谢谢！"));

        long q2 = questions.post(gang, new PostQuestionCommand(courseId,
                "Spring Boot 中 @Transactional 为什么在同类方法调用时会失效？",
                """
                我在 Service 里写了 `public void a() { b(); }`，其中 `b()` 上标了 `@Transactional`，
                但是抛异常后数据并没有回滚。换成从另一个 Bean 调用 `b()` 就正常了，这是为什么？
                """, List.of("java", "spring-boot", "事务")));
        bounties.open(teacher, q2, 50, 7);

        long q3 = questions.post(hong, new PostQuestionCommand(courseId, "MySQL 的 ngram 全文索引是如何支持中文检索的？",
                """
                默认的全文索引按空格分词，对中文几乎无效。课程项目里用到了 `WITH PARSER ngram`，
                想知道它的分词粒度 `ngram_token_size` 如何影响检索效果和索引体积？
                """, List.of("mysql", "全文检索")));

        // ---- 以下为列表分页、搜索和答辩演示用的补充问题：继续保持不同作者、不同标签 ----
        long q4 = questions.post(hong, new PostQuestionCommand(courseId,
                "ThreadLocal 在虚拟线程下还安全吗？",
                """
                项目里用 ThreadLocal 存请求上下文，看到虚拟线程的文档说它是一个个轻量任务、
                可能共用同一个载体线程，那原来“一个请求一个线程”的前提是不是就不成立了？
                """, List.of("java", "操作系统")));
        answers.submit(ta, q4, "前半句对、后半句要分开看：ThreadLocal 的值是按 Thread 对象存的，虚拟线程也是 Thread 实例，所以每个虚拟线程仍然有自己的一份；真正要小心的是用 InheritableThreadLocal 做传递，以及在线程池里忘了 remove 造成残留。");

        long q5 = questions.post(gang, new PostQuestionCommand(courseId,
                "为什么 MySQL 的联合索引要遵守最左前缀？",
                """
                建了 (course_id, created_at) 的联合索引，但是按 created_at 单独查的时候走不到索引。
                想弄明白索引里到底是怎么排序的。
                """, List.of("mysql", "索引")));

        long q6 = questions.post(ming, new PostQuestionCommand(courseId,
                "TCP 三次握手为什么不能改成两次？",
                """
                书上说两次握手会让服务端无法确认客户端的接收能力，也没法防止历史连接。
                能不能举个具体一点的场景？
                """, List.of("计算机网络", "tcp")));
        long a6 = answers.submit(hong, q6, "最典型的是旧连接的 SYN 在网络里滞留后重发：服务端收到就建连接、分配资源，而客户端早就不要了，只能靠第三次握手让客户端把这种半开连接否掉。");
        votes.cast(ming, TargetType.ANSWER, a6, 1);

        long q7 = questions.post(hong, new PostQuestionCommand(courseId,
                "REST 接口里 PUT 和 PATCH 到底怎么选？",
                """
                更新一个问题标题，我既可以用 PUT 传整个对象，也可以 PATCH 只传 title。
                团队里有人坚持“改局部必须 PATCH”，这个说法严谨吗？
                """, List.of("rest", "架构")));

        long q8 = questions.post(gang, new PostQuestionCommand(courseId,
                "Spring Boot 的 @Async 默认线程池有什么坑？",
                """
                直接标 @Async 跑导出任务，压测时发现任务是串行执行的，日志里线程名一直是同一个。
                默认配置到底是多少线程？
                """, List.of("spring-boot", "并发")));
        answers.submit(ta, q8, "默认用的是 SimpleAsyncTaskExecutor，没有池化、每次新建线程；但如果你把 @Async 标在同类内部调用的方法上，压根不会走代理，看起来就像串行。先确认调用是否跨 Bean，再考虑自定义 ThreadPoolTaskExecutor。");

        long q9 = questions.post(ming, new PostQuestionCommand(courseId,
                "Docker 多阶段构建后镜像还是很大，怎么查？",
                """
                前后端都用多阶段构建了，`docker images` 里后端还是三百多 M，想知道体积都花在哪。
                """, List.of("docker", "部署")));

        long q10 = questions.post(hong, new PostQuestionCommand(courseId,
                "JPA 的 N+1 查询在列表页怎么定位？",
                """
                问题列表页一打开，控制台刷出几十条 select，应该是关联对象懒加载造成的。
                除了换成 fetch join，还有什么排查手段？
                """, List.of("jpa", "性能")));
        long a10 = answers.submit(gang, q10, "先把 `spring.jpa.show-sql` 打开看条数，再按实体关系逐层收：一对多列表页一般是先查主表再逐个查子表；可以先用 `@EntityGraph` 或批量抓取，实在不行就改成读模型直接走一条 SQL。");
        votes.cast(hong, TargetType.ANSWER, a10, 1);

        long q11 = questions.post(gang, new PostQuestionCommand(courseId,
                "Vue 里 computed 和 watch 该用哪个？",
                """
                筛选条件变化后要重新请求列表，我写成了 computed 里发请求，结果死循环了。
                是不是这种场景本来就该用 watch？
                """, List.of("前端", "vue")));

        long q12 = questions.post(ming, new PostQuestionCommand(courseId,
                "单元测试里 Mock 静态方法有必要吗？",
                """
                有个工具类全是静态方法，测业务代码时绕不开，只能上 mockStatic。
                但这算不算给设计问题打补丁？
                """, List.of("测试", "mockito")));
        answers.submit(teacher, q12, "算。静态工具类通常可以直接测它本身，业务代码里如果到处需要 mock 静态方法，说明依赖应该是注入的对象而不是静态调用；先补工具类自己的用例，再考虑把这类调用抽成一个可替换的组件。");

        long q13 = questions.post(hong, new PostQuestionCommand(courseId,
                "Redis 缓存和数据库双写怎么保证一致性？",
                """
                详情页做了缓存，更新问题后先改库再删缓存，压测时仍能读到旧标题。
                延迟双删是必须的吗？
                """, List.of("redis", "缓存")));

        long q14 = questions.post(gang, new PostQuestionCommand(courseId,
                "快速排序在大量重复元素时为什么会退化？",
                """
                用固定取首元素做基准的快排，测试数据里一半是相同的值，跑出来接近 O(n²)。
                三路划分能解决到什么程度？
                """, List.of("算法", "排序")));

        long q15 = questions.post(ming, new PostQuestionCommand(courseId,
                "Flyway 迁移脚本改错了已经执行过怎么办？",
                """
                已经在本地跑过的 V12 脚本里少加了一个索引，我直接改了文件，
                再启动时报 checksum mismatch，正确做法是什么？
                """, List.of("flyway", "数据库")));
        long a15 = answers.submit(ta, q15, "已执行的脚本不要再改，补一个新版本号（V13）加索引；本地库想重来可以 `flyway clean` 后重新 migrate，共享环境千万别 clean，会清空数据。");
        votes.cast(ming, TargetType.ANSWER, a15, 1);

        long q16 = questions.post(hong, new PostQuestionCommand(courseId,
                "为什么 JWT 不适合直接当会话用？",
                """
                看到有说法是 JWT 无状态、天然适合分布式，但我们项目最后还是用了 Redis 会话。
                两者取舍在哪？
                """, List.of("安全", "认证")));

        long q17 = questions.post(gang, new PostQuestionCommand(courseId,
                "Nginx 反向代理后拿不到真实客户端 IP",
                """
                后端日志里 remoteAddr 全是容器网段地址，登录失败次数限制也变成全站共用一个计数了。
                这个要怎么配？
                """, List.of("nginx", "部署")));
        answers.submit(ta, q17, "Nginx 侧补 `proxy_set_header X-Forwarded-For $proxy_add_x_forwarded_for;` 和 `X-Real-IP`，后端打开 `server.forward-headers-strategy=framework`，再用框架提供的工具取客户端地址，不要直接读 remoteAddr。");
        bounties.open(teacher, q17, 30, 5);

        long q18 = questions.post(ming, new PostQuestionCommand(courseId,
                "代码评审时怎么判断一个异常该不该捕获？",
                """
                评审时被指出 catch 了 Exception 又只打了日志，我不太确定边界在哪：
                哪些该往上抛，哪些必须就地处理？
                """, List.of("代码质量", "异常")));

        long q19 = questions.post(hong, new PostQuestionCommand(courseId,
                "Git 合并冲突时怎么确认没把别人的改动弄丢？",
                """
                解完冲突提交后心里没底，怕把队友那半边的逻辑删掉了。
                有没有比较稳的核对步骤？
                """, List.of("git", "协作")));
        long a19 = answers.submit(gang, q19, "解完先 `git diff --stat` 看文件数对不对，再对每个冲突文件 `git log -p --merge` 看双方改了什么；提交前把改动范围对着 PR 描述过一遍，拿不准就拉原作者一起看。");

        long q20 = questions.post(gang, new PostQuestionCommand(courseId,
                "分页查询用 offset 越翻越慢，怎么优化？",
                """
                问题列表翻到几百页后明显变慢，EXPLAIN 显示扫描行数随页码增长。
                课程项目里值得上游标分页吗？
                """, List.of("mysql", "性能")));
        votes.cast(ming, TargetType.QUESTION, q20, 1);
        comments.post(ming, new PostCommentCommand(TargetType.QUESTION, q20, null, "同问，我们列表页也有这个问题。"));

        log.info("演示数据初始化完成：管理员 admin01 / 教师 T2001 / 助教 TA3001 / 学生 2023001-2023003，20 个问题，密码 {}", PASSWORD);
    }
}
