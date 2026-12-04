create database if not exists sellocraft character set utf8mb4 collate utf8mb4_unicode_ci;
use sellocraft;
create table if not exists comprador(
                                        codigo_comprador varchar(9) primary key,
    nombre varchar(100) not null,
    correo varchar(150) not null unique) engine=InnoDB;
create table if not exists orden_sello(
                                          codigo varchar(8) primary key,
    descripcion varchar(255) not null,
    cantidad_unidades int not null,
    estado varchar(20) not null,
    tipo varchar(20) not null,
    codigo_comprador varchar(9)not null,
    constraint fk_order_comprador foreign key(codigo_comprador) references comprador(codigo_comprador),
    constraint chk_cantidad check (cantidad_unidades between 1 and 100),
    constraint chk_estado check (estado in ('Pendiente', 'En proceso', 'Finalizada')),
    constraint chk_tipo check (tipo in ('SelloManual', 'SelloAutomatico'))
    )engine=InnoDB;
create table if not exists sello_manual(
                                           codigo varchar(8)primary key,
    caracteres int not null,
    material varchar (20)not null,
    constraint fk_manual_orden foreign key(codigo)references orden_sello(codigo)on delete cascade,
    constraint chk_caracteres check (caracteres between 1 and 500),
    constraint chk_material check (material in ('goma', 'polimero'))
    )engine=InnoDB;
create table if not exists sello_automatico (
                                                codigo varchar(8) primary key,
    tamano varchar(20) not null,
    tinta varchar(20) not null,
    constraint fk_automatico_orden foreign key(codigo) references orden_sello(codigo) on delete cascade,
    constraint chk_tamano check (tamano in ('pequeno', 'grande')),
    constraint chk_tinta check (tinta in ('negra', 'color'))
    ) engine=InnoDB;
insert into comprador(codigo_comprador,nombre,correo) values ('ENT-0001','Javier Rojas','donjavier@gmail.com'),
                                                             ('ENT-0002','Maria Vargas','mariana@gmail.com'),
                                                             ('ENT-0003','Pedro Rodriguez','pedrigonzales@gmail.com')
    on duplicate key update nombre=values(nombre),correo=values(correo);

insert into orden_sello(codigo,descripcion,cantidad_unidades,estado,tipo,codigo_comprador)
values('SEL-0001','Sello para documentos',2,'Pendiente','SelloManual','ENT-0001')
    on duplicate key update descripcion=values(descripcion),cantidad_unidades=values(cantidad_unidades),estado=values(estado),tipo=values(tipo),codigo_comprador=values(codigo_comprador);

insert into orden_sello(codigo,descripcion,cantidad_unidades,estado,tipo,codigo_comprador)
values('SEL-0002','Sello para oficina',3,'En proceso','SelloAutomatico','ENT-0002')
    on duplicate key update descripcion=values(descripcion),cantidad_unidades=values(cantidad_unidades),estado=values(estado),tipo=values(tipo),codigo_comprador=values(codigo_comprador);

insert into orden_sello(codigo,descripcion,cantidad_unidades,estado,tipo,codigo_comprador)
values('SEL-0003','Sello para correspondencia',1,'Finalizada','SelloManual','ENT-0003')
    on duplicate key update descripcion=values(descripcion),cantidad_unidades=values(cantidad_unidades),estado=values(estado),tipo=values(tipo),codigo_comprador=values(codigo_comprador);

insert into orden_sello(codigo,descripcion,cantidad_unidades,estado,tipo,codigo_comprador)
VALUES('SEL-0004','Sello para empresa',2,'Pendiente','SelloAutomatico','ENT-0001')
    on duplicate key update descripcion=values(descripcion),cantidad_unidades=values(cantidad_unidades),estado=values(estado),tipo=values(tipo),codigo_comprador=values(codigo_comprador);

insert into sello_manual(codigo,caracteres,material)
values('SEL-0001',10,'polimero')
    on duplicate key update caracteres=values(caracteres),material=values(material);

insert into sello_manual(codigo,caracteres,material)
values('SEL-0003',20,'goma')
    on duplicate key update caracteres=values(caracteres),material=values(material);

insert into sello_automatico(codigo,tamano,tinta)
values('SEL-0002','grande','color')
    on duplicate key update tamano=values(tamano),tinta=values(tinta);

insert into sello_automatico(codigo,tamano,tinta)
values('SEL-0004','pequeno','negra')
    on duplicate key update tamano=values(tamano),tinta=values(tinta);

select * from comprador;
select * from orden_sello;
select * from sello_manual;
select * from sello_automatico;

CREATE USER IF NOT EXISTS 'alumno_java'@'localhost' IDENTIFIED BY 'duoc2026';
GRANT SELECT,INSERT,UPDATE,DELETE ON sellocraft.* TO 'alumno_java'@'localhost';


