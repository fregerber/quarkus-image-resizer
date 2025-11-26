create table tb_image
(
    id          uuid not null,
    fileName    varchar(200),
    contentType varchar(100),
    content     bytea,
    primary key (id)
);
