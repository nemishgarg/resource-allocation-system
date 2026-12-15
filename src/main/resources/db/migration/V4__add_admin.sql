INSERT INTO users (email,
                   password_hash,
                   is_active,
                   created_at,
                   updated_at)
VALUES ('admin@resourceallocation.local',
        '$2a$10$cMMnoXDqo5gfE7lrpSDzp.p02DxtTCUkZUps8awpqiZD4OPFu/DmG',
        TRUE,
        CURRENT_TIMESTAMP,
        CURRENT_TIMESTAMP);


INSERT INTO user_roles (user_id, role_id)
SELECT u.id, r.id
FROM users u
         CROSS JOIN roles r
WHERE u.email = 'admin@resourceallocation.local'
  AND r.name = 'ADMIN';


INSERT INTO employees (employee_code,
                       first_name,
                       last_name,
                       user_id,
                       designation_id,
                       employment_status,
                       join_date,
                       created_at,
                       updated_at)
SELECT 'EMP-ADMIN',
       'System',
       'Administrator',
       u.id,
       d.id,
       'ACTIVE',
       CURRENT_DATE,
       CURRENT_TIMESTAMP,
       CURRENT_TIMESTAMP
FROM users u
         CROSS JOIN designations d
WHERE u.email = 'admin@resourceallocation.local'
  AND d.name = 'Engineering Manager';