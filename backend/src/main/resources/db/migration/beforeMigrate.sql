-- Flyway callback: chạy trước mỗi lần migrate, phải viết sao cho chạy lại nhiều lần vẫn an toàn.
--
-- V1 tạo chỉ mục idx_resident_name_trgm trên f_unaccent(...) và ResidentRepository gọi hàm này
-- khi tìm kiếm họ tên không dấu, nhưng V1 không tạo hàm. Tạo hàm ở đây thay vì sửa V1 để không
-- đổi checksum của migration đã áp dụng trên các database hiện có.
-- Hàm phải IMMUTABLE thì mới dùng được trong chỉ mục; unaccent() gốc chỉ là STABLE.

CREATE EXTENSION IF NOT EXISTS unaccent;

DO $do$
BEGIN
    IF NOT EXISTS (
        SELECT 1
        FROM pg_proc p
        JOIN pg_namespace n ON n.oid = p.pronamespace
        WHERE p.proname = 'f_unaccent'
          AND n.nspname = current_schema()
    ) THEN
        EXECUTE $fn$
            CREATE FUNCTION f_unaccent(text) RETURNS text
                LANGUAGE sql IMMUTABLE PARALLEL SAFE STRICT
                AS $body$ SELECT public.unaccent('public.unaccent', $1) $body$
        $fn$;
    END IF;
END
$do$;
