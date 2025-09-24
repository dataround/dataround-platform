-- Postgresql schema for dataround_platform --
-- Before starting Spring Boot, please create the database dataround_platform first. --
CREATE TABLE IF NOT EXISTS public.host (
	id bigserial PRIMARY KEY,
	host_name varchar NOT NULL,
	ip varchar NOT NULL,
	ssh_port int4 NOT NULL,
	ssh_user varchar NOT NULL,
	ssh_pwd varchar NOT NULL,
	identity varchar NOT NULL,
	k8s_id int8 DEFAULT NULL,
	k8s_role varchar(3) DEFAULT NULL,
	creator_id int8 NOT NULL,
	create_time timestamp with time zone NOT NULL,
	update_time timestamp with time zone NOT NULL
);
ALTER SEQUENCE host_id_seq RESTART WITH 10000;

CREATE TABLE IF NOT EXISTS public.k8s_info (
	id bigserial PRIMARY KEY,
	"name" varchar NOT NULL,
	svc_subnet varchar NOT NULL,
	pod_subnet varchar NOT NULL,
	container_data_dir varchar NOT NULL,
	kube_config varchar NOT NULL,
	status int2 NOT NULL,
	create_time timestamp with time zone NOT NULL,
    update_time timestamp with time zone NOT NULL
);
COMMENT ON COLUMN public.k8s_info.status IS '1:init 2:ok 3:failed';
ALTER SEQUENCE k8s_info_id_seq RESTART WITH 10000;

CREATE TABLE IF NOT EXISTS public.app (
	id bigserial PRIMARY KEY,
	k8s_id int8 NULL,
	k8s_ns varchar NULL,
	"name" varchar NULL,
	"desc" varchar NULL,
	installed bool NOT NULL,
	create_time timestamp with time zone NOT NULL,
    update_time timestamp with time zone NOT NULL
);
ALTER SEQUENCE app_id_seq RESTART WITH 10000;

CREATE TABLE IF NOT EXISTS public.config (
    id bigserial PRIMARY KEY,
    app_name varchar NOT NULL,
    kind varchar NOT NULL,
    name varchar NOT NULL,
    value varchar NOT NULL,
    version int4 NOT NULL,
    create_time timestamp with time zone NOT NULL,
    update_time timestamp with time zone NOT NULL
);
ALTER SEQUENCE config_id_seq RESTART WITH 10000;