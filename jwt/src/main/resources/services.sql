drop service if exists jwt_service;

create service if not exists jwt_service (
    generate_token(user_id varchar) varchar,
    validate_token(token varchar) varchar,
    get_user_id_from_token(token varchar) varchar,
    is_token_expired(name token) boolean
);
