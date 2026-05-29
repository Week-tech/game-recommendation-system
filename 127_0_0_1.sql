-- phpMyAdmin SQL Dump
-- version 5.2.1
-- https://www.phpmyadmin.net/
--
-- 主机： 127.0.0.1
-- 生成日期： 2026-04-20 10:17:06
-- 服务器版本： 10.4.32-MariaDB
-- PHP 版本： 8.2.12

SET SQL_MODE = "NO_AUTO_VALUE_ON_ZERO";
START TRANSACTION;
SET time_zone = "+00:00";


/*!40101 SET @OLD_CHARACTER_SET_CLIENT=@@CHARACTER_SET_CLIENT */;
/*!40101 SET @OLD_CHARACTER_SET_RESULTS=@@CHARACTER_SET_RESULTS */;
/*!40101 SET @OLD_COLLATION_CONNECTION=@@COLLATION_CONNECTION */;
/*!40101 SET NAMES utf8mb4 */;

--
-- 数据库： `gemaning`
--
CREATE DATABASE IF NOT EXISTS `gemaning` DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;
USE `gemaning`;

-- --------------------------------------------------------

--
-- 表的结构 `tb_banner`
--

CREATE TABLE `tb_banner` (
  `id` bigint(20) NOT NULL,
  `banner_type` enum('GAME','URL') NOT NULL DEFAULT 'GAME' COMMENT '轮播类型：GAME或URL',
  `game_id` bigint(20) DEFAULT NULL COMMENT 'banner_type=GAME时关联tb_game',
  `title` varchar(100) DEFAULT NULL COMMENT '标题（可选）',
  `image_url` varchar(255) NOT NULL COMMENT '轮播图地址',
  `link_url` varchar(255) DEFAULT NULL COMMENT '点击跳转链接（可选）',
  `sort_order` int(11) NOT NULL DEFAULT 0,
  `status` tinyint(4) NOT NULL DEFAULT 1,
  `created_at` datetime NOT NULL DEFAULT current_timestamp(),
  `updated_at` datetime NOT NULL DEFAULT current_timestamp() ON UPDATE current_timestamp()
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- 转存表中的数据 `tb_banner`
--

INSERT INTO `tb_banner` (`id`, `banner_type`, `game_id`, `title`, `image_url`, `link_url`, `sort_order`, `status`, `created_at`, `updated_at`) VALUES
(1, 'GAME', 5, '来一场激烈刺激的震刀🔪', 'uploads/covers/6333eb98-a339-40ee-bfe4-da208391c5ea.jpg', '', 0, 1, '2026-03-21 16:18:11', '2026-03-21 16:18:11'),
(2, 'GAME', 7, '获取属于你的萌宠吧！', 'uploads/covers/22891fca-3fd5-4858-83db-6dc06e74e15c.jpg', '', 1, 1, '2026-03-21 16:19:11', '2026-03-21 16:19:11'),
(4, 'GAME', 9, '诺克萨斯断头台的审判！！！', 'uploads/covers/767e7e52-3249-40aa-801c-61fe3644be44.jpg', '', 2, 1, '2026-03-21 16:28:30', '2026-03-21 16:28:30');

-- --------------------------------------------------------

--
-- 表的结构 `tb_game`
--

CREATE TABLE `tb_game` (
  `id` bigint(20) NOT NULL,
  `game_name` varchar(100) NOT NULL COMMENT '游戏名称',
  `cover_url` varchar(255) DEFAULT NULL COMMENT '封面图URL/地址',
  `game_description` text DEFAULT NULL COMMENT '简介',
  `web_url` varchar(255) DEFAULT NULL COMMENT '游戏官网/详情外链（可选）',
  `released_at` date DEFAULT NULL COMMENT '上架日期（用于新游戏）',
  `is_hot` tinyint(4) NOT NULL DEFAULT 0 COMMENT '是否热门',
  `hot_rank` int(11) NOT NULL DEFAULT 0 COMMENT '热门排序值（越大越靠前）',
  `is_new` tinyint(4) NOT NULL DEFAULT 0 COMMENT '是否新游戏',
  `new_rank` int(11) NOT NULL DEFAULT 0 COMMENT '新游戏排序值（越大越靠前）',
  `status` tinyint(4) NOT NULL DEFAULT 1 COMMENT '1启用 0禁用',
  `sort_order` int(11) NOT NULL DEFAULT 0 COMMENT '默认展示排序',
  `created_at` datetime NOT NULL DEFAULT current_timestamp(),
  `updated_at` datetime NOT NULL DEFAULT current_timestamp() ON UPDATE current_timestamp()
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- 转存表中的数据 `tb_game`
--

INSERT INTO `tb_game` (`id`, `game_name`, `cover_url`, `game_description`, `web_url`, `released_at`, `is_hot`, `hot_rank`, `is_new`, `new_rank`, `status`, `sort_order`, `created_at`, `updated_at`) VALUES
(1, '第五人格', 'uploads/covers/e47c917a-a05a-4b65-80be-61ec7a86aa92.png', '第五人格是网易非对称性对抗竞技手游。\n玩家将扮演侦探奥尔菲斯，在收到一封神秘的委托信后，进入恶名昭著的庄园调查一件失踪案。\n在进行证据调查过程中，玩家扮演的奥尔菲斯将采用演绎法，对案情进行回顾。在案情回顾时，玩家可以选择扮演监管者或逃生者，展开激烈的对抗。而在调查的过程，无限接近真相时，却发现越来越恐怖的真相。', 'https://id5.163.com/', '2025-12-20', 1, 95, 0, 0, 1, 10, '2026-03-20 17:48:01', '2026-03-20 17:48:01'),
(2, '我的世界', 'uploads/covers/0a51e06c-b112-4aec-9217-2734a6f65e7f.jpg', '《我的世界》是一款带有生存冒险元素的建造类游戏，由很好玩的单机游戏所改编来的。我的世界：整个游戏世界由各种方块构成，玩家可以破坏它们，也可以用自己的方块随意建造东西。为了在游戏里生存和发展，玩家需要通过伐木、挖矿、捕猎等方式获取资源，并通过合成系统打造武器和工具。随着游戏的进行，玩家自立更生，逐渐建造出一个自己的家园。\n游戏特色\n《我的世界》没有边界（地图会动态增长），没有结局，也没有等级和分数。虽然有怪物等危险，不过在游戏中生存下去通常并不难。即便死亡，玩家也能在初始地点重生，死亡时身上的物品会掉落并在一段时间后消失。总之这个开放的游戏并没有什么明确的游戏目的，玩家可以在其中尽情享受探索和创造的乐趣。\n《我的世界》采用第一人称视角，棱角分明的方块世界给人一种独特的感受。虽然画质比较粗糙，但是整体上很有临场感，而且可以通过选择材质包来改善画面。', 'https://mc.163.com/', '2025-11-02', 1, 85, 0, 0, 1, 20, '2026-03-20 17:48:01', '2026-03-20 17:48:01'),
(3, '率土之滨', 'uploads/covers/6272b4c6-16b5-4099-8813-39c7d8fcde27.jpg', '欢迎来到国人原创的东方战争策略游戏《率土之滨》。\n《率土之滨》提供了一个全自由的东方战争策略沙盘，你可以与众多玩家组建同盟，一起在这汉末大争之世中，创造你们的专属历史。\n【策略博弈】玩家在游戏中作出的策略抉择，小到寸土，大到国策，都有可能影响到游戏的走势和结局。\n【著名战役】玩家可在游戏中与历史名人直接碰撞，投身三国著名战役的现场：赤壁鏖战、官渡争锋、群雄讨董、群雄逐鹿……成为时代的见证者，但这次的结局，是否会因你和你的盟友，而有所不同？\n【合纵连横】有人发布檄文占据大义，有人巧计诱敌绝地翻盘，有人纵虎归山悔之晚矣，也有人合纵连横玩转三国无间道……在这里，玩家的决策、盟友的配合，很好地诠释了“与人斗，其乐无穷”的乐趣。\n【东方战争】三国不止魏蜀吴，古代东方战争是一个更加波澜壮阔的时代画卷。风雨雾雪，百家名将，地形地势，器械巨堡，各色兵种······这些充分还原的古代战场环境与战争元素，能让玩家身临其境，尽情享受策略推演的魅力！\n普天之下，莫非王土；\n率土之滨，莫非王臣。\n百家纵横，不负时代！', 'https://stzb.163.com/pcpz/', '2026-03-01', 0, 0, 1, 90, 1, 30, '2026-03-20 17:48:01', '2026-03-20 17:48:01'),
(4, '无畏契约', 'uploads/covers/0ade0225-0234-4ed8-afd7-a5818b3224eb.png', '登录即开启属于你的“瓦友狂欢季”！\n\n《无畏契约》（VALORANT）是由拳头游戏研发，中国大陆地区由腾讯游戏代理发行的一款以英雄为核心的5V5第一人称战术射击PC游戏。游戏注重技巧和创造性玩法，拥有极强的竞技性与策略性，战斗节奏激烈，爽快感强，还有丰富多样的玩法模式。\n\n《无畏契约》2周年系列活动启动，瓦友节福利活动来袭，人人自选17件保底40R点！\n\n登录即开启属于你的“瓦友狂欢季”！', 'https://val.qq.com/main.html?adtag=1611', '2025-10-15', 1, 75, 0, 0, 1, 40, '2026-03-20 17:48:01', '2026-03-20 17:48:01'),
(5, '永劫无间', 'uploads/covers/58034662-4640-40f5-8cdd-413df06e25bb.png', '永劫无间x洛天依联动二期启动，胡桃双形态神品时装【洛天依·光影相伴】3月12日正式上线。\n《永劫无间》是24工作室开发的一款多人动作竞技游戏。天地陷入永劫，化身英雄激战求生！\n\n游戏特点：\n\n操作方式：端游的操作方式相对复杂，需要玩家适应和熟练掌握。\n攻击方式：经典的振刀、蓄力和普通攻击三种攻击方式互相克制，玩家可在实战中通过熟练使用这些手段来见招拆招，体会战斗的热血快感。\n角色选择：玩家可以选择不同定位的角色，包括进攻、掩护、支援和控制等，每个角色都有特殊的技能和弱点。\n地图设计：地图共分为三张，每张地图都有独特的地形和资源，玩家需根据实际情况调整战术。\n武器装备：提供多种武器和装备供玩家选择，玩家可根据自己的喜好和战术需求进行搭配。\n英雄外观：玩家可以给角色手动定制独一无二的外观，包括自由选择装饰和通过捏脸改变外貌。\n团队合作：适合玩家组队游玩，游戏中有四人小队合作的方式，玩家可邀请好友一同体验游戏的快乐。', 'https://www.yjwujian.cn/?project_id=1f7fe0ee57143d0e4f90152b0e3f9bb9', '2025-09-05', 1, 88, 0, 0, 1, 50, '2026-03-20 17:48:01', '2026-03-20 17:48:01'),
(6, '三角洲行动', 'uploads/covers/b340f659-d310-4af3-8ef9-1bc18bf4d7e9.png', '《三角洲行动》全新赛季“蝶变时刻”1月29日正式上线！新体验、新玩法、新地图、新干员等多项更新，带来超越以往的战斗体验！\n\n《三角洲行动》在还原保留了三角洲系列开放大地图和拟真写实感的同时，对游戏品质、美术表现、玩法战斗系统等进行了全面升级，以新一代战术射击品质标杆为标准进行打磨。新一代《三角洲行动》将同时包含危险行动与全面战场玩法，为玩家提供战术策略的空间与宏大战场的体验；后续也将上线黑鹰坠落玩法，重现经典电影剧情高光，给与玩家最原汁原味的IP体验。\n\n危险行动——挑战不可能完成的任务    交战、搜索、搞定就撤！\n\n作为《三角洲行动》主玩法之一，在烽火地带-危险行动模式中，玩家将扮演特战干员，从四大兵种：突击、支援、侦查、工程中选择拿手干员组成3人小队，加入战斗。干员小队可自由拟定对局目标，充分利用关卡建筑和地形、借助不同战术道具和装备，运用策略完成任务并收集物资，交战、搜索、搞定就撤！\n\n在《三角洲行动》危险行动模式中，曼德尔砖的设计更是将对战的刺激博弈推至顶峰。拾取曼德尔砖后，你将全图暴露信息，同时获得一定范围的感知能力，前往破驿站成功破译曼德尔砖便可获得珍贵外观奖励、或与其他玩家交易换取回报。危险行动模式还包含常规行动、机密行动、绝密行动等数种不同难度的行动模式，提供了丰富的战术博弈空间和心流体验。\n\n \n\n全面战场——1:1复刻经典地图    还原《三角洲特种部队》系列经典战斗体验\n\n另一主玩法全面战场，则是传承自《三角洲特种部队》的经典模式，在超大规模地图中体验多人作战！\n\n你将驾驶攻击艇、主战坦克、黑鹰重型直升机、武装装甲车、重型全地形车等近10款载具，在1:1复刻的经典地图中，以第一人称视角体验瞬息万变的拟真战场、海陆空全栖作战、场景破坏与集团作战，还原三角洲系列经典战斗体验。\n\n \n\n多兵种特战干员、自由改装枪械、海陆空载具自定义   打造全新一代战术射击品质标杆！\n\n除了丰富且有深度的玩法设计外，《三角洲行动》还深度打磨武器战斗手感，打造出兼具观赏度和可玩性的战斗体系。在全面战场模式中，你可驾驶海陆空三栖载具，配合多人步战进行真实宏大的战场对决。不仅如此，多种类型的载具武器支持自定义改装，为你提供更多战术策略的选择。\n\n自由改枪、多元配件精准调校，将支持你在行动和战场中打造别具一格的拿手武器！', 'https://df.qq.com/index.shtml', '2026-02-12', 0, 0, 1, 80, 1, 60, '2026-03-20 17:48:01', '2026-03-20 17:48:01'),
(7, '洛克王国', 'uploads/covers/612fff28-7ec9-40d5-a81a-4dd015c42c1f.jpg', '洛克王国：世界\ni\n安全认证\n角色扮演类下载榜第1名\n开放世界\n冒险\n洛克王国：世界\n《洛克王国：世界》正式上线！欢迎各位小洛克回家！全部精灵免费获得，另送3套S级时装。\n\n不卖精灵更不抽精灵，400+精灵免费捉！多体系战斗，公平博弈无穷乐趣！多端全平台互通，单人漫游或组队同行随心选！魔法、奇景、孵蛋、偷菜、打扮！只需按你喜欢的方式游玩，寻找你独一无二的羁绊，这里就是我们儿时梦中的洛克王国世界！\n\n《洛克王国：世界》是由魔方原班人马打造的“洛克王国”正统续作。你将作为魔法学院的新生，踏入精灵栖息的开放大世界，与你钟爱的精灵建立羁绊，共同经历洛克王国的篇章。游戏承袭“洛克王国”的世界观和剧情故事，以精灵收集，养成、陪伴，冒险为核心，支持多人同玩互动，为你提供前所未有的「精灵大世界」体验。「等等鸭测试」现已开启招募，支持PC/安卓/iOS三端游玩，服务器数据互通！来吧小洛克，魔法学院的钟声已经敲响，我们一起见证你作为新生魔法师的蜕变！', 'http://www.4399.com/flash/32979.htm', '2025-08-22', 1, 70, 0, 0, 1, 70, '2026-03-20 17:48:01', '2026-03-20 17:48:01'),
(8, '穿越火线', 'uploads/covers/591f3126-2391-4b01-9e73-1d6d0bb5ad93.png', '穿越火线（简称CF），是腾讯倾力打造的一款以两大国际佣兵组织间作战为背景的网络枪战游戏。CF集多款单机FPS的优点于一身，广泛听取国内玩家的意见不断优化丰富游戏内容，将厚重的佣兵文化、刺激的枪战感受、丰富的游戏内容、更新的游戏模式、震撼的武器装备，融合在低配置的PC上平稳顺畅地运行，是超爽超人气的新一代枪战游戏的代表之作。', 'https://cf.qq.com/', '2026-03-10', 0, 0, 1, 70, 1, 80, '2026-03-20 17:48:01', '2026-03-20 17:48:01'),
(9, '英雄联盟', 'uploads/covers/f622ccbb-a8df-4c25-8f65-dcf817da28c4.jpg', '英雄联盟（League of Legends）是由美国Riot Games开发，腾讯游戏运营的全新英雄对战网游。英雄联盟的主创团队由各著名游戏公司的核心美术、策划、程序人员组成，他们打造了游戏中风格特色各异的英雄，加入更加丰富的物品合成系统、地图玩法、天梯匹配机制，以及独创的“召唤师”技能、符文、天赋组合，让玩家感受不一样的英雄对战网游。在游戏中，玩家将扮演一位召唤者，并选择你所信任的联盟国进入这个游戏的正义领域，为了控制瓦罗然的权利而奋战。在这个联盟中只有一条规则：胜者就是一切！ ', 'https://lol.qq.com/main.shtml', '2026-01-25', 0, 0, 1, 60, 1, 90, '2026-03-20 17:48:01', '2026-03-20 17:48:01'),
(11, '王者荣耀', 'uploads/covers/3af3c26b-f4d2-44a9-a58e-101ebafbc12c.png', '《王者荣耀》是腾讯第一5V5团队公平竞技手游，国民MOBA手游大作！5V5王者峡谷、公平对战，还原MOBA经典体验；契约之战、五军对决、边境突围等，带来花式作战乐趣！10秒实时跨区匹配，与好友开黑上分，向最强王者进击！多款英雄任凭选择，一血、五杀、超神，实力碾压，收割全场！敌军即将到达战场，王者召唤师快来集结好友，准备团战，就在《王者荣耀》！\n《王者荣耀》是腾讯第一5V5团队公平竞技手游，国民MOBA手游大作！5V5王者峡谷、公平对战，还原MOBA经典体验；契约之战、五军对决、边境突围等，带来花式作战乐趣！10秒实时跨区匹配，与好友开黑上分，向最强王者进击！多款英雄任凭选择，一血、五杀、超神，实力碾压，收割全场！敌军即将到达战场，王者召唤师快来集结好友，准备团战，就在《王者荣耀》！\n', 'https://pvp.qq.com/', '2026-03-21', 1, 0, 0, 0, 1, 1, '2026-03-21 00:12:06', '2026-03-21 00:12:06'),
(12, '拳皇97OL', 'uploads/covers/fdc8526a-8f81-4574-b8e3-12da4cb9448a.png', '《拳皇97 OL》游戏超高度还原“拳皇”系列精髓，数十位拳皇角色轮番登场，唤醒童年热血情怀；多套技能组合开启感官新世界，为玩家带来激爽格斗体验；合理的预判与走位、精准的技能释放、惊艳的技能组合，呈现真实打的击感，实现你连击爆表的超神之梦；！\n---真拳皇格斗模式，3V3接力对决---\n老拳皇的对决模式，玩家与玩家之间的实时格斗对战，每人操控3名角色接力上阵。\n---极简轻松操作，连招一气呵成---\n拳拳到肉的爽快打击、级致真实的动作表现、不再有繁琐的出招表，菜鸟玩家也可以轻松打出帅气连招！所有招式完美复刻，酷炫必杀炫翻全场！\n---跨服战燃情开启，挑战各区格斗精英---\n打破服务器壁垒，各区实力超群的精英玩家可以跨服挑战其他服务器的高手，通过与更多高手过招，不断增强自己的实力，成为一名真正的格斗之皇！\n---原作角色轮番登场，组建全明星格斗战队---\n原作当中的数十位角色将轮番登场，在游戏中可以选择并操作不同的格斗家进行战斗，每一名格斗家都是一种全新的格斗体验！\n《拳皇97 OL》真拳皇·真格斗！', 'https://kof.ledosoft.com/m/main.html', '2026-03-29', 0, 0, 1, 0, 1, 0, '2026-03-29 23:16:19', '2026-03-29 23:16:19'),
(13, 'NBA2K Online2', 'uploads/covers/7f229097-28a5-4c37-99b5-d4a389fc77ef.png', 'NBA2K Online 2是由NBA2K原班人马打造的全新高品质篮球端游。全新的2K引擎、次世代画面品质，顶级物理拟真手感、3万球员动作采录、联盟全线球员数据加入……《NBA2K Online2》将篮球网游推向新高度，致力打造高品质体育网游新纪元！\n其全新2K引擎，在画面上，球员表情，动作和球场氛围都努力做到当前篮球网游的极致。其超拟真的手感更能让玩家进行沉浸式的竞技体验。此外27个细分自建位置可自由加点；球员更可自由交易，玩家能随心所欲组建梦之队，追逐所爱！ ', 'https://nba2k2.qq.com/main.html', '2026-03-29', 0, 0, 1, 0, 1, 0, '2026-03-29 23:20:32', '2026-03-29 23:20:32'),
(14, 'QQ飞车', 'uploads/covers/780c07c8-2eef-49f6-909e-030f9a082f11.jpg', 'QQ飞车是首款腾讯自主研发的竞速类休闲网络游戏，底层架构基于世界第一的物理引擎PhysX，游戏手感全面超越市场同类产品，全力为玩家打造逼真的驾驶体验；3D时尚人物造型、古朴潮流幻想的赛道主题、第三人称尾随视角，力求为玩家营造身历其境的感觉。', 'https://speed.qq.com/main.shtml', '2026-03-30', 1, 0, 0, 0, 1, 0, '2026-03-29 23:25:54', '2026-03-29 23:25:54');

-- --------------------------------------------------------

--
-- 表的结构 `tb_game_comment`
--

CREATE TABLE `tb_game_comment` (
  `id` bigint(20) NOT NULL,
  `game_id` bigint(20) NOT NULL,
  `user_id` bigint(20) NOT NULL,
  `parent_id` bigint(20) NOT NULL DEFAULT 0,
  `reply_to_user_id` bigint(20) DEFAULT NULL,
  `content` varchar(1000) NOT NULL,
  `like_count` bigint(20) NOT NULL DEFAULT 0,
  `status` tinyint(4) NOT NULL DEFAULT 1,
  `created_at` datetime NOT NULL DEFAULT current_timestamp(),
  `updated_at` datetime NOT NULL DEFAULT current_timestamp() ON UPDATE current_timestamp()
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- 转存表中的数据 `tb_game_comment`
--

INSERT INTO `tb_game_comment` (`id`, `game_id`, `user_id`, `parent_id`, `reply_to_user_id`, `content`, `like_count`, `status`, `created_at`, `updated_at`) VALUES
(1, 1, 1, 0, NULL, '画面很不错，打击感也强，值得推荐。', 0, 1, '2026-03-21 22:14:27', '2026-03-21 22:14:27'),
(2, 1, 1, 0, NULL, '希望后续版本增加更多玩法。', 0, 1, '2026-03-21 22:14:27', '2026-03-21 22:14:27'),
(3, 2, 1, 0, NULL, '操作手感很丝滑，活动也比较多。', 0, 1, '2026-03-21 22:14:27', '2026-03-21 22:14:27'),
(4, 5, 3, 0, NULL, '111', 0, 1, '2026-03-21 22:17:59', '2026-03-21 22:17:59'),
(5, 11, 3, 0, NULL, 'lj游戏', 0, 1, '2026-03-21 22:38:57', '2026-03-21 22:38:57'),
(6, 11, 3, 0, NULL, '11111', 0, 0, '2026-03-22 00:31:32', '2026-03-22 17:26:55'),
(7, 11, 3, 0, NULL, '好玩', 0, 0, '2026-03-22 00:31:43', '2026-03-22 17:04:14'),
(8, 11, 3, 0, NULL, '111', 0, 0, '2026-03-22 00:45:10', '2026-03-22 17:04:11'),
(9, 11, 3, 0, NULL, '111', 0, 0, '2026-03-22 00:45:23', '2026-03-22 17:04:10'),
(10, 11, 3, 0, NULL, '1', 0, 0, '2026-03-22 00:47:52', '2026-03-22 17:04:07'),
(11, 11, 3, 0, NULL, '111', 0, 0, '2026-03-22 00:50:47', '2026-03-22 17:04:06'),
(12, 11, 3, 0, NULL, '111', 0, 0, '2026-03-22 00:57:39', '2026-03-22 17:04:04'),
(13, 11, 3, 0, NULL, '1', 0, 0, '2026-03-22 16:53:57', '2026-03-22 17:04:02'),
(14, 11, 3, 0, NULL, '1', 0, 0, '2026-03-22 16:56:46', '2026-03-22 17:03:59'),
(15, 11, 3, 0, NULL, '111', 0, 1, '2026-03-22 17:24:01', '2026-03-22 17:24:01'),
(16, 11, 3, 15, 3, '11', 0, 1, '2026-03-22 17:26:04', '2026-03-22 17:26:04'),
(17, 11, 3, 15, 3, '11', 0, 0, '2026-03-22 17:26:26', '2026-03-22 17:26:30'),
(18, 11, 3, 0, NULL, '好玩', 0, 1, '2026-03-22 17:26:49', '2026-03-22 17:26:49'),
(19, 11, 3, 18, 3, '111', 0, 1, '2026-03-22 17:30:07', '2026-03-22 17:30:07');

-- --------------------------------------------------------

--
-- 表的结构 `tb_game_comment_like`
--

CREATE TABLE `tb_game_comment_like` (
  `id` bigint(20) NOT NULL,
  `comment_id` bigint(20) NOT NULL,
  `user_id` bigint(20) NOT NULL,
  `created_at` datetime NOT NULL DEFAULT current_timestamp()
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

-- --------------------------------------------------------

--
-- 表的结构 `tb_game_detail_image`
--

CREATE TABLE `tb_game_detail_image` (
  `id` bigint(20) NOT NULL,
  `game_id` bigint(20) NOT NULL,
  `image_url` varchar(500) NOT NULL,
  `sort_order` int(11) NOT NULL DEFAULT 0,
  `status` tinyint(4) NOT NULL DEFAULT 1,
  `created_at` datetime NOT NULL DEFAULT current_timestamp(),
  `updated_at` datetime NOT NULL DEFAULT current_timestamp() ON UPDATE current_timestamp()
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- 转存表中的数据 `tb_game_detail_image`
--

INSERT INTO `tb_game_detail_image` (`id`, `game_id`, `image_url`, `sort_order`, `status`, `created_at`, `updated_at`) VALUES
(10, 11, 'uploads/covers/7950f644-4f68-45e9-9516-6d9e421ba23d.jpg', 0, 1, '2026-03-21 23:02:32', '2026-03-21 23:02:32'),
(11, 11, 'uploads/covers/2d5ea682-32ba-4f32-ac84-28d1d2bcfc62.jpg', 1, 1, '2026-03-21 23:02:32', '2026-03-21 23:02:32'),
(12, 11, 'uploads/covers/5b2f76e8-a1c4-46b6-8288-e5258608e0e0.jpg', 2, 1, '2026-03-21 23:02:32', '2026-03-21 23:02:32'),
(49, 12, 'uploads/covers/c28ee395-a8e4-452f-9a99-c3ff9005ac88.jpg', 0, 1, '2026-03-29 23:16:19', '2026-03-29 23:16:19'),
(50, 12, 'uploads/covers/3a2e04ee-2e1b-44b9-b18a-06050342b02b.jpg', 1, 1, '2026-03-29 23:16:19', '2026-03-29 23:16:19'),
(51, 12, 'uploads/covers/9be7381e-c92a-472c-9cf2-0317abf01d0b.jpg', 2, 1, '2026-03-29 23:16:19', '2026-03-29 23:16:19'),
(52, 13, 'uploads/covers/38d233c9-37bf-45a4-8cb5-806481360049.png', 0, 1, '2026-03-29 23:20:32', '2026-03-29 23:20:32'),
(53, 13, 'uploads/covers/5c7faf47-d70a-460a-b765-f934828971c0.jpg', 1, 1, '2026-03-29 23:20:32', '2026-03-29 23:20:32'),
(54, 13, 'uploads/covers/cc3fcd3c-64e0-4fdd-8ee8-d09c35b7cce6.jpg', 2, 1, '2026-03-29 23:20:32', '2026-03-29 23:20:32'),
(55, 14, 'uploads/covers/4750de22-ddfe-4c21-ba7b-a8737e7ac58f.jpg', 0, 1, '2026-03-29 23:25:55', '2026-03-29 23:25:55'),
(56, 14, 'uploads/covers/4522b3c6-72fc-4be4-8752-b628c15667cc.jpg', 1, 1, '2026-03-29 23:25:55', '2026-03-29 23:25:55'),
(57, 14, 'uploads/covers/7838b15f-61dd-4870-90c5-21c17adaf5a0.jpg', 2, 1, '2026-03-29 23:25:55', '2026-03-29 23:25:55'),
(61, 8, 'uploads/covers/6e6b8ba8-be26-4159-95d4-d2141f8b2a84.jpg', 0, 1, '2026-03-29 23:27:34', '2026-03-29 23:27:34'),
(62, 8, 'uploads/covers/5f098727-d208-4fb4-9ddb-2ea6c69f3327.jpg', 1, 1, '2026-03-29 23:27:34', '2026-03-29 23:27:34'),
(63, 8, 'uploads/covers/f5eff59b-e0dc-414c-9fff-a37791f07347.jpg', 2, 1, '2026-03-29 23:27:34', '2026-03-29 23:27:34'),
(64, 7, 'uploads/covers/5b0594d6-e532-4772-857c-f43a9033cc85.jpg', 0, 1, '2026-03-29 23:27:57', '2026-03-29 23:27:57'),
(65, 7, 'uploads/covers/e158f9f4-08e3-44af-93f8-35573728b021.jpg', 1, 1, '2026-03-29 23:27:57', '2026-03-29 23:27:57'),
(66, 7, 'uploads/covers/447862a4-d8f8-46cd-b618-cd72505092a6.jpg', 2, 1, '2026-03-29 23:27:57', '2026-03-29 23:27:57'),
(67, 6, 'uploads/covers/2b7ffbf1-60e9-4619-ba85-6e431a0e8109.jpg', 0, 1, '2026-03-29 23:28:24', '2026-03-29 23:28:24'),
(68, 6, 'uploads/covers/672cab2d-4ef2-4e25-8d97-93232f2fe130.jpg', 1, 1, '2026-03-29 23:28:24', '2026-03-29 23:28:24'),
(69, 6, 'uploads/covers/b35c3cdd-5da8-4580-a22f-695f07a3b350.jpg', 2, 1, '2026-03-29 23:28:24', '2026-03-29 23:28:24'),
(70, 5, 'uploads/covers/be80d38f-6685-4c65-938b-af0a55857ae6.jpg', 0, 1, '2026-03-29 23:28:52', '2026-03-29 23:28:52'),
(71, 5, 'uploads/covers/701e9b2d-09f5-4f9d-9c8f-45326f746719.jpg', 1, 1, '2026-03-29 23:28:52', '2026-03-29 23:28:52'),
(72, 5, 'uploads/covers/0d99f001-2738-484e-954b-cc64911885bf.jpg', 2, 1, '2026-03-29 23:28:52', '2026-03-29 23:28:52'),
(73, 4, 'uploads/covers/5c5cbd9a-f965-41c0-8f20-c8da6daa47b7.jpg', 0, 1, '2026-03-29 23:29:40', '2026-03-29 23:29:40'),
(74, 4, 'uploads/covers/e7bb98bb-1bb2-4659-83d5-978adea3fd1e.jpg', 1, 1, '2026-03-29 23:29:40', '2026-03-29 23:29:40'),
(75, 4, 'uploads/covers/fc2f23d8-d421-40fa-8027-1ea7411a325c.png', 2, 1, '2026-03-29 23:29:40', '2026-03-29 23:29:40'),
(76, 3, 'uploads/covers/7d83afdd-d858-48f8-ab07-27777b32430b.jpg', 0, 1, '2026-03-29 23:30:18', '2026-03-29 23:30:18'),
(77, 3, 'uploads/covers/25d94e71-ff58-4675-b2ea-6629d6cbcd9e.jpg', 1, 1, '2026-03-29 23:30:18', '2026-03-29 23:30:18'),
(78, 3, 'uploads/covers/9ea80eb5-18ba-46ad-972e-363341c49b11.jpg', 2, 1, '2026-03-29 23:30:18', '2026-03-29 23:30:18'),
(79, 2, 'uploads/covers/5627b6bb-46d2-4863-9ee8-ca6607515683.jpg', 0, 1, '2026-03-29 23:30:50', '2026-03-29 23:30:50'),
(80, 2, 'uploads/covers/738b6e4c-2720-4ea7-8f65-1b218d36c9e5.jpg', 1, 1, '2026-03-29 23:30:50', '2026-03-29 23:30:50'),
(81, 2, 'uploads/covers/ddd26a0a-11fa-4388-8483-ea669cb00c0c.jpg', 2, 1, '2026-03-29 23:30:50', '2026-03-29 23:30:50'),
(82, 1, 'uploads/covers/a67208a2-76d8-4dc9-973b-8955444ddb69.jpg', 0, 1, '2026-03-29 23:31:13', '2026-03-29 23:31:13'),
(83, 1, 'uploads/covers/68d47d3d-888c-4ff4-8bde-d13deb036b53.jpg', 1, 1, '2026-03-29 23:31:13', '2026-03-29 23:31:13'),
(84, 1, 'uploads/covers/1d95c6a9-4e51-44e7-8626-baf48eaea43b.png', 2, 1, '2026-03-29 23:31:13', '2026-03-29 23:31:13'),
(85, 9, 'uploads/covers/f6ecd041-cbc0-461f-987b-fb3bcb5cfcd3.jpg', 0, 1, '2026-04-11 16:38:01', '2026-04-11 16:38:01'),
(86, 9, 'uploads/covers/e0b56776-d2b5-4ba9-9157-80a03a11f895.jpg', 1, 1, '2026-04-11 16:38:01', '2026-04-11 16:38:01'),
(87, 9, 'uploads/covers/3cfa00ab-2387-40f3-a1be-c307e2f4d88c.jpg', 2, 1, '2026-04-11 16:38:01', '2026-04-11 16:38:01');

-- --------------------------------------------------------

--
-- 表的结构 `tb_game_favorite`
--

CREATE TABLE `tb_game_favorite` (
  `id` bigint(20) NOT NULL,
  `game_id` bigint(20) NOT NULL,
  `user_id` bigint(20) NOT NULL,
  `created_at` datetime NOT NULL DEFAULT current_timestamp()
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- 转存表中的数据 `tb_game_favorite`
--

INSERT INTO `tb_game_favorite` (`id`, `game_id`, `user_id`, `created_at`) VALUES
(1, 1, 1, '2026-03-21 22:14:26'),
(2, 3, 1, '2026-03-21 22:14:26'),
(3, 5, 3, '2026-03-21 22:20:27'),
(5, 11, 3, '2026-03-21 23:15:01'),
(6, 6, 3, '2026-04-11 16:35:01');

-- --------------------------------------------------------

--
-- 表的结构 `tb_game_like`
--

CREATE TABLE `tb_game_like` (
  `id` bigint(20) NOT NULL,
  `game_id` bigint(20) NOT NULL,
  `user_id` bigint(20) NOT NULL,
  `created_at` datetime NOT NULL DEFAULT current_timestamp()
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- 转存表中的数据 `tb_game_like`
--

INSERT INTO `tb_game_like` (`id`, `game_id`, `user_id`, `created_at`) VALUES
(1, 1, 1, '2026-03-21 22:14:26'),
(2, 2, 1, '2026-03-21 22:14:26'),
(3, 5, 3, '2026-03-21 22:20:24'),
(7, 11, 3, '2026-03-22 16:53:54'),
(8, 6, 3, '2026-04-11 16:34:59');

-- --------------------------------------------------------

--
-- 表的结构 `tb_game_rating`
--

CREATE TABLE `tb_game_rating` (
  `id` bigint(20) NOT NULL,
  `game_id` bigint(20) NOT NULL,
  `user_id` bigint(20) NOT NULL,
  `score` int(11) NOT NULL,
  `created_at` datetime NOT NULL DEFAULT current_timestamp(),
  `updated_at` datetime NOT NULL DEFAULT current_timestamp() ON UPDATE current_timestamp()
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- 转存表中的数据 `tb_game_rating`
--

INSERT INTO `tb_game_rating` (`id`, `game_id`, `user_id`, `score`, `created_at`, `updated_at`) VALUES
(1, 1, 1, 5, '2026-03-21 22:14:26', '2026-03-21 22:14:26'),
(2, 2, 1, 4, '2026-03-21 22:14:26', '2026-03-21 22:14:26'),
(3, 5, 3, 2, '2026-03-21 22:19:24', '2026-03-21 22:19:46'),
(4, 11, 3, 3, '2026-03-21 23:02:55', '2026-03-22 16:45:14'),
(5, 6, 3, 3, '2026-04-11 16:35:15', '2026-04-11 16:35:23');

-- --------------------------------------------------------

--
-- 表的结构 `tb_game_tag`
--

CREATE TABLE `tb_game_tag` (
  `game_id` bigint(20) NOT NULL,
  `tag_id` bigint(20) NOT NULL,
  `created_at` datetime NOT NULL DEFAULT current_timestamp()
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- 转存表中的数据 `tb_game_tag`
--

INSERT INTO `tb_game_tag` (`game_id`, `tag_id`, `created_at`) VALUES
(1, 2, '2026-03-29 23:31:13'),
(1, 10, '2026-03-29 23:31:13'),
(2, 5, '2026-03-29 23:30:49'),
(2, 6, '2026-03-29 23:30:49'),
(3, 3, '2026-03-29 23:30:18'),
(3, 5, '2026-03-29 23:30:18'),
(4, 1, '2026-03-29 23:29:39'),
(4, 7, '2026-03-29 23:29:39'),
(4, 12, '2026-03-29 23:29:39'),
(5, 1, '2026-03-29 23:28:51'),
(5, 7, '2026-03-29 23:28:51'),
(6, 12, '2026-03-29 23:28:23'),
(7, 5, '2026-03-29 23:27:57'),
(7, 7, '2026-03-29 23:27:57'),
(8, 9, '2026-03-29 23:27:34'),
(8, 12, '2026-03-29 23:27:34'),
(9, 1, '2026-04-11 16:38:01'),
(9, 2, '2026-04-11 16:38:01'),
(9, 7, '2026-04-11 16:38:01'),
(11, 2, '2026-03-21 23:02:32'),
(12, 1, '2026-03-29 23:16:19'),
(12, 11, '2026-03-29 23:16:19'),
(13, 8, '2026-03-29 23:20:32'),
(14, 4, '2026-03-29 23:25:54'),
(14, 8, '2026-03-29 23:25:54');

-- --------------------------------------------------------

--
-- 表的结构 `tb_tag`
--

CREATE TABLE `tb_tag` (
  `id` bigint(20) NOT NULL,
  `tag_name` varchar(50) NOT NULL COMMENT '标签名称',
  `sort_order` int(11) NOT NULL DEFAULT 0 COMMENT '排序权重（可选）',
  `created_at` datetime NOT NULL DEFAULT current_timestamp()
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- 转存表中的数据 `tb_tag`
--

INSERT INTO `tb_tag` (`id`, `tag_name`, `sort_order`, `created_at`) VALUES
(1, '动作', 0, '2026-03-20 17:48:01'),
(2, '角色扮演(RPG)', 0, '2026-03-20 17:48:01'),
(3, '策略', 0, '2026-03-20 17:48:01'),
(4, '竞速', 0, '2026-03-20 17:48:01'),
(5, '休闲', 0, '2026-03-20 17:48:01'),
(6, '益智', 0, '2026-03-20 17:48:01'),
(7, '冒险', 0, '2026-03-20 17:48:01'),
(8, '体育', 0, '2026-03-20 17:48:01'),
(9, '模拟', 0, '2026-03-20 17:48:01'),
(10, '恐怖', 0, '2026-03-20 17:48:01'),
(11, '格斗', 0, '2026-03-20 17:48:01'),
(12, '射击', 0, '2026-03-20 17:48:01');

-- --------------------------------------------------------

--
-- 表的结构 `tb_user`
--

CREATE TABLE `tb_user` (
  `id` bigint(20) NOT NULL,
  `username` varchar(50) NOT NULL COMMENT '登录名',
  `password_hash` varchar(100) NOT NULL COMMENT '密码哈希（bcrypt）',
  `nickname` varchar(50) DEFAULT NULL COMMENT '昵称',
  `avatar_path` varchar(255) DEFAULT NULL COMMENT '头像本地文件地址/相对路径',
  `role` enum('USER','ADMIN') NOT NULL DEFAULT 'USER',
  `status` tinyint(4) NOT NULL DEFAULT 1 COMMENT '1启用 0禁用',
  `last_login_time` datetime DEFAULT NULL,
  `created_at` datetime NOT NULL DEFAULT current_timestamp(),
  `updated_at` datetime NOT NULL DEFAULT current_timestamp() ON UPDATE current_timestamp()
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- 转存表中的数据 `tb_user`
--

INSERT INTO `tb_user` (`id`, `username`, `password_hash`, `nickname`, `avatar_path`, `role`, `status`, `last_login_time`, `created_at`, `updated_at`) VALUES
(1, 'admin', '$2b$10$FGn1uVepQCuqF3wfmylNCOShUHGtoNPeMvhJdr2EW/BP/LU2NArpS', '管理员', NULL, 'ADMIN', 1, NULL, '2026-03-20 17:48:01', '2026-03-20 17:48:01'),
(2, 'user1', '$2b$10$01uzcbCWAF/da8guiZ6ZOO5B4c01FK0td7QGoVIu2UJhaM.Hlm4.O', '用户A', NULL, 'ADMIN', 1, NULL, '2026-03-20 17:48:01', '2026-03-20 23:22:12'),
(3, '123', '$2a$10$64rj8yrB5LTNsf/RsysHn.D2nyaJMW1Z0GdKW44alIocQb1l9G106', '123', 'uploads/avatars/b0edd430-4335-4776-954b-d57eded7309f.png', 'ADMIN', 1, NULL, '2026-03-20 21:09:25', '2026-04-11 16:28:41'),
(5, 'u2001', '$2a$10$me2EVRRb9NhZr35X4rmWOez9mv0fTmbiIkpXLjDNwV3KeeOO3nRI.', 'nick', NULL, 'USER', 1, NULL, '2026-03-20 21:27:22', '2026-03-20 21:27:22'),
(6, 'u2002', '$2a$10$jWSIQ/N9ixWrUPxnWSkJlOw/Zkvd4w.yrTqhwSpWJNnSStD.48IhS', 'nick', NULL, 'USER', 1, NULL, '2026-03-20 21:34:09', '2026-03-20 21:34:09'),
(7, '12345', '$2a$10$YK2bnaxJKWFblRsKB/MLt.hMClb1Hgyu4TyUZxppx/kwIo/gJmF3q', 'ning', 'uploads/avatars/b2b15fbc-067b-4825-8fcc-f1a014a6bbae.png', 'USER', 1, NULL, '2026-03-20 22:00:32', '2026-03-20 23:12:06'),
(8, 'zzz', '$2a$10$3nqt7pPUX/cErx0WlhnFH.ZEqOQcIn4dx97SM87BhK8X1GqX5zq4G', 'zzz', NULL, 'USER', 1, NULL, '2026-03-21 23:16:44', '2026-03-21 23:16:44');

-- --------------------------------------------------------

--
-- 表的结构 `tb_user_tag`
--

CREATE TABLE `tb_user_tag` (
  `user_id` bigint(20) NOT NULL,
  `tag_id` bigint(20) NOT NULL,
  `selected_order` int(11) NOT NULL DEFAULT 0 COMMENT '用户选择顺序（可选）',
  `created_at` datetime NOT NULL DEFAULT current_timestamp()
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- 转存表中的数据 `tb_user_tag`
--

INSERT INTO `tb_user_tag` (`user_id`, `tag_id`, `selected_order`, `created_at`) VALUES
(2, 1, 1, '2026-03-20 17:48:01'),
(2, 2, 2, '2026-03-20 17:48:01'),
(2, 5, 4, '2026-03-20 17:48:01'),
(2, 7, 3, '2026-03-20 17:48:01'),
(3, 1, 1, '2026-03-21 18:07:51'),
(3, 9, 2, '2026-03-21 18:07:51'),
(6, 1, 1, '2026-03-20 21:34:09'),
(6, 2, 2, '2026-03-20 21:34:09'),
(6, 5, 4, '2026-03-20 21:34:09'),
(6, 7, 3, '2026-03-20 21:34:09'),
(7, 10, 2, '2026-03-20 22:43:02'),
(7, 11, 1, '2026-03-20 22:43:02'),
(8, 1, 1, '2026-03-21 23:16:44'),
(8, 10, 3, '2026-03-21 23:16:44'),
(8, 11, 2, '2026-03-21 23:16:44');

--
-- 转储表的索引
--

--
-- 表的索引 `tb_banner`
--
ALTER TABLE `tb_banner`
  ADD PRIMARY KEY (`id`),
  ADD KEY `idx_banner_status` (`status`,`sort_order`),
  ADD KEY `fk_banner_game` (`game_id`);

--
-- 表的索引 `tb_game`
--
ALTER TABLE `tb_game`
  ADD PRIMARY KEY (`id`),
  ADD KEY `idx_game_status_sort` (`status`,`sort_order`),
  ADD KEY `idx_game_hot` (`status`,`is_hot`,`hot_rank`),
  ADD KEY `idx_game_new` (`status`,`is_new`,`new_rank`),
  ADD KEY `idx_game_release` (`status`,`released_at`);

--
-- 表的索引 `tb_game_comment`
--
ALTER TABLE `tb_game_comment`
  ADD PRIMARY KEY (`id`),
  ADD KEY `idx_comment_game_id` (`game_id`),
  ADD KEY `idx_comment_user_id` (`user_id`),
  ADD KEY `idx_comment_parent_id` (`parent_id`),
  ADD KEY `fk_game_comment_reply_to_user` (`reply_to_user_id`);

--
-- 表的索引 `tb_game_comment_like`
--
ALTER TABLE `tb_game_comment_like`
  ADD PRIMARY KEY (`id`),
  ADD UNIQUE KEY `uk_comment_user` (`comment_id`,`user_id`),
  ADD KEY `idx_comment_like_comment_id` (`comment_id`),
  ADD KEY `idx_comment_like_user_id` (`user_id`);

--
-- 表的索引 `tb_game_detail_image`
--
ALTER TABLE `tb_game_detail_image`
  ADD PRIMARY KEY (`id`),
  ADD KEY `idx_game_id` (`game_id`);

--
-- 表的索引 `tb_game_favorite`
--
ALTER TABLE `tb_game_favorite`
  ADD PRIMARY KEY (`id`),
  ADD UNIQUE KEY `uk_fav_game_user` (`game_id`,`user_id`),
  ADD KEY `idx_fav_game_id` (`game_id`),
  ADD KEY `idx_fav_user_id` (`user_id`);

--
-- 表的索引 `tb_game_like`
--
ALTER TABLE `tb_game_like`
  ADD PRIMARY KEY (`id`),
  ADD UNIQUE KEY `uk_like_game_user` (`game_id`,`user_id`),
  ADD KEY `idx_like_game_id` (`game_id`),
  ADD KEY `idx_like_user_id` (`user_id`);

--
-- 表的索引 `tb_game_rating`
--
ALTER TABLE `tb_game_rating`
  ADD PRIMARY KEY (`id`),
  ADD UNIQUE KEY `uk_rating_game_user` (`game_id`,`user_id`),
  ADD KEY `idx_rating_game_id` (`game_id`),
  ADD KEY `idx_rating_user_id` (`user_id`);

--
-- 表的索引 `tb_game_tag`
--
ALTER TABLE `tb_game_tag`
  ADD PRIMARY KEY (`game_id`,`tag_id`),
  ADD KEY `idx_game_tag_tag` (`tag_id`);

--
-- 表的索引 `tb_tag`
--
ALTER TABLE `tb_tag`
  ADD PRIMARY KEY (`id`),
  ADD UNIQUE KEY `uk_tag_name` (`tag_name`),
  ADD KEY `idx_tag_sort` (`sort_order`);

--
-- 表的索引 `tb_user`
--
ALTER TABLE `tb_user`
  ADD PRIMARY KEY (`id`),
  ADD UNIQUE KEY `uk_user_username` (`username`);

--
-- 表的索引 `tb_user_tag`
--
ALTER TABLE `tb_user_tag`
  ADD PRIMARY KEY (`user_id`,`tag_id`),
  ADD KEY `idx_user_tag_tag` (`tag_id`);

--
-- 在导出的表使用AUTO_INCREMENT
--

--
-- 使用表AUTO_INCREMENT `tb_banner`
--
ALTER TABLE `tb_banner`
  MODIFY `id` bigint(20) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=5;

--
-- 使用表AUTO_INCREMENT `tb_game`
--
ALTER TABLE `tb_game`
  MODIFY `id` bigint(20) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=15;

--
-- 使用表AUTO_INCREMENT `tb_game_comment`
--
ALTER TABLE `tb_game_comment`
  MODIFY `id` bigint(20) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=20;

--
-- 使用表AUTO_INCREMENT `tb_game_comment_like`
--
ALTER TABLE `tb_game_comment_like`
  MODIFY `id` bigint(20) NOT NULL AUTO_INCREMENT;

--
-- 使用表AUTO_INCREMENT `tb_game_detail_image`
--
ALTER TABLE `tb_game_detail_image`
  MODIFY `id` bigint(20) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=88;

--
-- 使用表AUTO_INCREMENT `tb_game_favorite`
--
ALTER TABLE `tb_game_favorite`
  MODIFY `id` bigint(20) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=7;

--
-- 使用表AUTO_INCREMENT `tb_game_like`
--
ALTER TABLE `tb_game_like`
  MODIFY `id` bigint(20) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=9;

--
-- 使用表AUTO_INCREMENT `tb_game_rating`
--
ALTER TABLE `tb_game_rating`
  MODIFY `id` bigint(20) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=6;

--
-- 使用表AUTO_INCREMENT `tb_tag`
--
ALTER TABLE `tb_tag`
  MODIFY `id` bigint(20) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=14;

--
-- 使用表AUTO_INCREMENT `tb_user`
--
ALTER TABLE `tb_user`
  MODIFY `id` bigint(20) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=9;

--
-- 限制导出的表
--

--
-- 限制表 `tb_banner`
--
ALTER TABLE `tb_banner`
  ADD CONSTRAINT `fk_banner_game` FOREIGN KEY (`game_id`) REFERENCES `tb_game` (`id`) ON DELETE SET NULL ON UPDATE CASCADE;

--
-- 限制表 `tb_game_comment`
--
ALTER TABLE `tb_game_comment`
  ADD CONSTRAINT `fk_game_comment_game` FOREIGN KEY (`game_id`) REFERENCES `tb_game` (`id`) ON DELETE CASCADE,
  ADD CONSTRAINT `fk_game_comment_reply_to_user` FOREIGN KEY (`reply_to_user_id`) REFERENCES `tb_user` (`id`) ON DELETE SET NULL,
  ADD CONSTRAINT `fk_game_comment_user` FOREIGN KEY (`user_id`) REFERENCES `tb_user` (`id`) ON DELETE CASCADE;

--
-- 限制表 `tb_game_comment_like`
--
ALTER TABLE `tb_game_comment_like`
  ADD CONSTRAINT `fk_comment_like_comment` FOREIGN KEY (`comment_id`) REFERENCES `tb_game_comment` (`id`) ON DELETE CASCADE,
  ADD CONSTRAINT `fk_comment_like_user` FOREIGN KEY (`user_id`) REFERENCES `tb_user` (`id`) ON DELETE CASCADE;

--
-- 限制表 `tb_game_detail_image`
--
ALTER TABLE `tb_game_detail_image`
  ADD CONSTRAINT `fk_detail_image_game` FOREIGN KEY (`game_id`) REFERENCES `tb_game` (`id`) ON DELETE CASCADE;

--
-- 限制表 `tb_game_favorite`
--
ALTER TABLE `tb_game_favorite`
  ADD CONSTRAINT `fk_game_fav_game` FOREIGN KEY (`game_id`) REFERENCES `tb_game` (`id`) ON DELETE CASCADE,
  ADD CONSTRAINT `fk_game_fav_user` FOREIGN KEY (`user_id`) REFERENCES `tb_user` (`id`) ON DELETE CASCADE;

--
-- 限制表 `tb_game_like`
--
ALTER TABLE `tb_game_like`
  ADD CONSTRAINT `fk_game_like_game` FOREIGN KEY (`game_id`) REFERENCES `tb_game` (`id`) ON DELETE CASCADE,
  ADD CONSTRAINT `fk_game_like_user` FOREIGN KEY (`user_id`) REFERENCES `tb_user` (`id`) ON DELETE CASCADE;

--
-- 限制表 `tb_game_rating`
--
ALTER TABLE `tb_game_rating`
  ADD CONSTRAINT `fk_game_rating_game` FOREIGN KEY (`game_id`) REFERENCES `tb_game` (`id`) ON DELETE CASCADE,
  ADD CONSTRAINT `fk_game_rating_user` FOREIGN KEY (`user_id`) REFERENCES `tb_user` (`id`) ON DELETE CASCADE;

--
-- 限制表 `tb_game_tag`
--
ALTER TABLE `tb_game_tag`
  ADD CONSTRAINT `fk_game_tag_game` FOREIGN KEY (`game_id`) REFERENCES `tb_game` (`id`) ON DELETE CASCADE ON UPDATE CASCADE,
  ADD CONSTRAINT `fk_game_tag_tag` FOREIGN KEY (`tag_id`) REFERENCES `tb_tag` (`id`) ON DELETE CASCADE ON UPDATE CASCADE;

--
-- 限制表 `tb_user_tag`
--
ALTER TABLE `tb_user_tag`
  ADD CONSTRAINT `fk_user_tag_tag` FOREIGN KEY (`tag_id`) REFERENCES `tb_tag` (`id`) ON DELETE CASCADE ON UPDATE CASCADE,
  ADD CONSTRAINT `fk_user_tag_user` FOREIGN KEY (`user_id`) REFERENCES `tb_user` (`id`) ON DELETE CASCADE ON UPDATE CASCADE;
COMMIT;

/*!40101 SET CHARACTER_SET_CLIENT=@OLD_CHARACTER_SET_CLIENT */;
/*!40101 SET CHARACTER_SET_RESULTS=@OLD_CHARACTER_SET_RESULTS */;
/*!40101 SET COLLATION_CONNECTION=@OLD_COLLATION_CONNECTION */;
