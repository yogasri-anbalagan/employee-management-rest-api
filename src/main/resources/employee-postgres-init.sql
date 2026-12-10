ALTER TABLE public.employees
    ADD COLUMN IF NOT EXISTS insertion_order bigint GENERATED ALWAYS AS IDENTITY;

CREATE TABLE IF NOT EXISTS public.employee_seed_history (
    seed_name varchar(100) PRIMARY KEY
);

WITH first_run AS (
    INSERT INTO public.employee_seed_history (seed_name)
    VALUES ('initial-four-employees')
    ON CONFLICT DO NOTHING
    RETURNING seed_name
)
INSERT INTO public.employees (employee_id, first_name, last_name, email, title)
SELECT seed.employee_id, seed.first_name, seed.last_name, seed.email, seed.title
FROM (
    VALUES
        (1, 'E001', 'Yoga',  'Sri',  'yoga@example.com',  'Software Engineer'),
        (2, 'E002', 'John',  'Tan',  'john@example.com',  'Backend Developer'),
        (3, 'E003', 'Sarah', 'Lim',  'sarah@example.com', 'Business Analyst'),
        (4, 'E004', 'Adam',  'Lee',  'adam@example.com',  'Project Manager')
) AS seed(position, employee_id, first_name, last_name, email, title)
CROSS JOIN first_run
ORDER BY seed.position
ON CONFLICT (employee_id) DO NOTHING;