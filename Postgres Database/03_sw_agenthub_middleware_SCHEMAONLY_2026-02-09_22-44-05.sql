--
-- PostgreSQL database dump
--

\restrict KEaIo54pGAA6wL8Ds20tzNoe9pNFkTsRar1J4cZVvf8UbzwOpzttYForkPfFsrg

-- Dumped from database version 16.11 (Debian 16.11-1.pgdg12+1)
-- Dumped by pg_dump version 16.11 (Debian 16.11-1.pgdg12+1)

SET statement_timeout = 0;
SET lock_timeout = 0;
SET idle_in_transaction_session_timeout = 0;
SET client_encoding = 'UTF8';
SET standard_conforming_strings = on;
SELECT pg_catalog.set_config('search_path', '', false);
SET check_function_bodies = false;
SET xmloption = content;
SET client_min_messages = warning;
SET row_security = off;

--
-- Name: agenthub; Type: SCHEMA; Schema: -; Owner: ah_middleware
--

CREATE SCHEMA agenthub;


ALTER SCHEMA agenthub OWNER TO ah_middleware;

SET default_tablespace = '';

SET default_table_access_method = heap;

--
-- Name: contractor_id_map; Type: TABLE; Schema: agenthub; Owner: postgres
--

CREATE TABLE agenthub.contractor_id_map (
    id bigint NOT NULL,
    c_email character varying NOT NULL,
    business_name character varying NOT NULL,
    c_sw_id bigint NOT NULL,
    cw_acc_id bigint NOT NULL,
    cw_user_id bigint NOT NULL,
    active_channels character varying[],
    deactivated_channels character varying[],
    ai_enabled boolean DEFAULT false NOT NULL,
    advanced_ai_enabled boolean DEFAULT false NOT NULL,
    created_at timestamp with time zone DEFAULT now() NOT NULL,
    updated_at timestamp with time zone DEFAULT now() NOT NULL
);


ALTER TABLE agenthub.contractor_id_map OWNER TO postgres;

--
-- Name: contractor_id_map_id_seq; Type: SEQUENCE; Schema: agenthub; Owner: postgres
--

CREATE SEQUENCE agenthub.contractor_id_map_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


ALTER SEQUENCE agenthub.contractor_id_map_id_seq OWNER TO postgres;

--
-- Name: contractor_id_map_id_seq; Type: SEQUENCE OWNED BY; Schema: agenthub; Owner: postgres
--

ALTER SEQUENCE agenthub.contractor_id_map_id_seq OWNED BY agenthub.contractor_id_map.id;


--
-- Name: conversation_id_map; Type: TABLE; Schema: agenthub; Owner: postgres
--

CREATE TABLE agenthub.conversation_id_map (
    cw_convo_id bigint NOT NULL,
    c_sw_id bigint NOT NULL,
    cw_acc_id bigint NOT NULL,
    c_email character varying(255) NOT NULL,
    h_email character varying(255) NOT NULL,
    h_phone character varying(30) NOT NULL,
    h_name character varying(255) NOT NULL,
    sw_lead_id bigint NOT NULL,
    created_at timestamp with time zone DEFAULT now() NOT NULL,
    updated_at timestamp with time zone DEFAULT now() NOT NULL,
    id bigint NOT NULL,
    channel character varying(30) NOT NULL
);


ALTER TABLE agenthub.conversation_id_map OWNER TO postgres;

--
-- Name: conversation_id_map_id_seq; Type: SEQUENCE; Schema: agenthub; Owner: postgres
--

CREATE SEQUENCE agenthub.conversation_id_map_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


ALTER SEQUENCE agenthub.conversation_id_map_id_seq OWNER TO postgres;

--
-- Name: conversation_id_map_id_seq; Type: SEQUENCE OWNED BY; Schema: agenthub; Owner: postgres
--

ALTER SEQUENCE agenthub.conversation_id_map_id_seq OWNED BY agenthub.conversation_id_map.id;


--
-- Name: contractor_id_map id; Type: DEFAULT; Schema: agenthub; Owner: postgres
--

ALTER TABLE ONLY agenthub.contractor_id_map ALTER COLUMN id SET DEFAULT nextval('agenthub.contractor_id_map_id_seq'::regclass);


--
-- Name: conversation_id_map id; Type: DEFAULT; Schema: agenthub; Owner: postgres
--

ALTER TABLE ONLY agenthub.conversation_id_map ALTER COLUMN id SET DEFAULT nextval('agenthub.conversation_id_map_id_seq'::regclass);


--
-- Name: contractor_id_map contractor_id_map_pkey; Type: CONSTRAINT; Schema: agenthub; Owner: postgres
--

ALTER TABLE ONLY agenthub.contractor_id_map
    ADD CONSTRAINT contractor_id_map_pkey PRIMARY KEY (id);


--
-- Name: conversation_id_map conversation_id_map_pkey; Type: CONSTRAINT; Schema: agenthub; Owner: postgres
--

ALTER TABLE ONLY agenthub.conversation_id_map
    ADD CONSTRAINT conversation_id_map_pkey PRIMARY KEY (id);


--
-- Name: contractor_id_map unique_c_sw_id; Type: CONSTRAINT; Schema: agenthub; Owner: postgres
--

ALTER TABLE ONLY agenthub.contractor_id_map
    ADD CONSTRAINT unique_c_sw_id UNIQUE (c_sw_id);


--
-- Name: contractor_id_map unique_cw_acc_id; Type: CONSTRAINT; Schema: agenthub; Owner: postgres
--

ALTER TABLE ONLY agenthub.contractor_id_map
    ADD CONSTRAINT unique_cw_acc_id UNIQUE (cw_acc_id);


--
-- Name: contractor_id_map unique_cw_user_id; Type: CONSTRAINT; Schema: agenthub; Owner: postgres
--

ALTER TABLE ONLY agenthub.contractor_id_map
    ADD CONSTRAINT unique_cw_user_id UNIQUE (cw_user_id);


--
-- Name: conversation_id_map uq_conversation_pair; Type: CONSTRAINT; Schema: agenthub; Owner: postgres
--

ALTER TABLE ONLY agenthub.conversation_id_map
    ADD CONSTRAINT uq_conversation_pair UNIQUE (cw_acc_id, cw_convo_id);


--
-- Name: TABLE contractor_id_map; Type: ACL; Schema: agenthub; Owner: postgres
--

GRANT ALL ON TABLE agenthub.contractor_id_map TO ah_middleware;


--
-- Name: SEQUENCE contractor_id_map_id_seq; Type: ACL; Schema: agenthub; Owner: postgres
--

GRANT ALL ON SEQUENCE agenthub.contractor_id_map_id_seq TO ah_middleware;


--
-- Name: TABLE conversation_id_map; Type: ACL; Schema: agenthub; Owner: postgres
--

GRANT ALL ON TABLE agenthub.conversation_id_map TO ah_middleware;


--
-- Name: SEQUENCE conversation_id_map_id_seq; Type: ACL; Schema: agenthub; Owner: postgres
--

GRANT ALL ON SEQUENCE agenthub.conversation_id_map_id_seq TO ah_middleware;


--
-- Name: DEFAULT PRIVILEGES FOR SEQUENCES; Type: DEFAULT ACL; Schema: agenthub; Owner: postgres
--

ALTER DEFAULT PRIVILEGES FOR ROLE postgres IN SCHEMA agenthub GRANT ALL ON SEQUENCES TO ah_middleware;


--
-- Name: DEFAULT PRIVILEGES FOR TABLES; Type: DEFAULT ACL; Schema: agenthub; Owner: postgres
--

ALTER DEFAULT PRIVILEGES FOR ROLE postgres IN SCHEMA agenthub GRANT ALL ON TABLES TO ah_middleware;


--
-- PostgreSQL database dump complete
--

\unrestrict KEaIo54pGAA6wL8Ds20tzNoe9pNFkTsRar1J4cZVvf8UbzwOpzttYForkPfFsrg

