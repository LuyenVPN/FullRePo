create database HN_K24_CNTT4_DangVanLuyen_006;
use HN_K24_CNTT4_DangVanLuyen_006;

-- PHẦN 1: Tạo CSDL và các bảng:
-- 1. Tạo bảng (15 điểm) 

create table Creator (
	creator_id varchar(5) primary key,
    creator_name varchar(100),
    creator_email varchar(100) unique,
    creator_phone varchar(15) unique,
    creator_plantform varchar(50)
);

create table Studio (
	studio_id varchar(5) primary key,
    studio_name varchar(100),
    studio_location varchar(100),
    hourly_price decimal(10,2),
    studio_status varchar(20)
);

create table LiveSession(
	session_id int primary key auto_increment,
    creator_id varchar(5) not null,
    studio_id varchar(5) not null,
    session_date date,
    duration_hours int,
    FOREIGN KEY (creator_id) REFERENCES Creator(creator_id),
    FOREIGN KEY (studio_id) REFERENCES Studio(studio_id)
);

create table Payment(
	payment_id int primary key auto_increment,
    session_id int not null,
    payment_method varchar(50),
    payment_amount decimal(10,2),
    payment_date date,
    foreign key (session_id) references LiveSession(session_id)
);

-- 2. Chèn dữ liệu (10 điểm)
insert into Creator values
('CR01','Nguyen Van A','a@live.com','0901111111','Tiktok'),
('CR02','Tran Thi B','b@live.com','0902222222','Youtube'),
('CR03','Le minh C','c@live.com','0903333333','Facebook'),
('CR04','Pham thi D','d@live.com','0904444444','Tiktok'),
('CR05','Vu Hoang E','e@live.com','0905555555','Shopee live');

insert into Studio values
('ST01','Studio A','Ha Noi',20.00,'Available'),
('ST02','Studio B','HCM',25.00,'Available'),
('ST03','Studio C','Da Nang',30.00,'Booked'),
('ST04','Studio D','Ha Noi',22.00,'Available'),
('ST05','Studio E','Can Tho',18.00,'Maintenance');


insert into Livesession values
(1,'CR01','ST01','2025-05-01',3),
(2,'CR02','ST02','2025-05-02',4),
(3,'CR03','ST03','2025-05-03',2),
(4,'CR01','ST04','2025-05-04',5),
(5,'CR05','ST02','2025-05-05',1);


insert into Payment values
(1,1,'Cash',60.00,'2025-05-01'),
(2,2,'Credit Card',100.00,'2025-05-02'),
(3,3,'Bank Transfer',60.00,'2025-05-03'),
(4,4,'Credit Card',110.00,'2025-05-04'),
(5,5,'Cash',25.00,'2025-05-05');

-- 3. Cập nhật creator_platform của creator CR03 thành "YouTube".(5 điểm)
select * from Creator;
update Creator set creator_plantform = 'Youtube' where creator_id = 'CR03';

-- 4. Do studio ST05 hoạt động trở lại, cập nhật studio_status = 'Available' và giảm hourly_price 10%.(5 điểm)​
select * from Studio;
update Studio set studio_status = 'Available', hourly_price = hourly_price * 0.9 where studio_id = 'ST05';

-- 5. Xóa các payment có payment_method = 'Cash' và payment_date trước ngày 2025-05-03. (5 điểm)
select * from Payment;
delete from Payment where payment_method = 'Cash' and payment_date < '2025-05-03';

-- PHẦN 2: Truy vấn dữ liệu cơ bản
-- 6. Liệt kê studio có studio_status = 'Available' và hourly_price > 20. (5 điểm)
select * from Studio where studio_status = 'Available' and hourly_price > 20;

-- 7. Lấy thông tin creator (creator_name, creator_phone) có nền tảng là TikTok.(5 điểm)
select creator_name, creator_phone from Creator where creator_plantform ='Tiktok';

-- 8. Hiển thị danh sách studio gồm studio_id, studio_name, hourly_price sắp xếp theo giá thuê giảm dần.(5 điểm)
select studio_id, studio_name, hourly_price from Studio order by hourly_price desc;

-- 9. Lấy 3 payment đầu tiên có payment_method = 'Credit Card'. (5 điểm)
select * from Payment where payment_method = 'credit card' limit 3 offset 0;

-- 10. Hiển thị danh sách creator gồm creator_id, creator_name bỏ qua 2 bản ghi đầu và lấy 2 bản ghi tiếp theo.(5 điểm)
select creator_id, creator_name from Creator limit 2 offset 2;

-- PHẦN 3: Truy vấn dữ liệu nâng cao​
-- 1. Hiển thị danh sách livestream gồm: session_id, creator_name, studio_name, duration_hours, payment_amount. (5 điểm)
select l.session_id, c.creator_name, s.studio_name, l.duration_hours, p.payment_amount from LiveSession l
join Creator c on l.creator_id = c.creator_id
join Studio s on l.studio_id = s.studio_id
join Payment p on l.session_id = p.session_id;

-- Liệt kê tất cả studio và số lần được sử dụng (kể cả studio chưa từng được thuê). (5 điểm)
select s.studio_id, s.studio_name, count(l.session_id) as so_lan_su_dung from Studio s
left join Livesession l on s.studio_id = l.studio_id
group by s.studio_id, s.studio_name;

-- 2. Tính tổng doanh thu theo từng payment_method .(5 điểm)
select payment_method, sum(payment_amount) as tong_doanh_thu from Payment group by payment_method;

-- 3. Thống kê số session của mỗi creator chỉ hiển thị creator có từ 2 session trở lên. (5 điểm)

-- 4. Lấy studio có hourly_price cao hơn mức trung bình của tất cả studio. (5 điểm)

-- 5. Hiển thị creator_name, creator_email của những creator đã từng livestream tại Studio B. (5 điểm)

-- 6. Hiển thị báo cáo tổng hợp gồm: session_id, creator_name, studio_name, payment_method, payment_amount. (5 điểm)
select l.session_id, c.creator_name, s.studio_name, p.payment_method, p.payment_amount from LiveSession l
join Creator c on l.creator_id = c.creator_id
join Studio s on l.studio_id = s.studio_id
join Payment p on l.session_id = p.session_id;
