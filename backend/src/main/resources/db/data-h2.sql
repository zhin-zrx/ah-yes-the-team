-- 演示数据（H2，本地/部署默认 profile）
-- H2 是内存库，服务每次重启账号都会清空，所以固定预置一个演示账号，
-- 保证部署后的链接随时能登录演示。密码：demo1234（BCrypt）
INSERT INTO t_user (username, password_hash, nickname, status)
SELECT 'demo', '$2a$10$OpAutFd/DoopY5Boyg82z.xaq//PhH/Y3Xt5Lw3cmpYRP/Z9Q1PSW', '演示用户', 1
WHERE NOT EXISTS (SELECT 1 FROM t_user WHERE username = 'demo');
