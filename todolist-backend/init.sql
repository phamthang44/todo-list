-- Schema matches the JPA entities (Task extends BaseEntity).
-- Hibernate runs with ddl-auto=update, so this table must stay in sync with the entity.
CREATE TABLE IF NOT EXISTS tasks (
    id          uuid PRIMARY KEY DEFAULT gen_random_uuid(),
    name        varchar(255) NOT NULL,
    description varchar(255),
    status      varchar(255) NOT NULL DEFAULT 'TODO',
    created_at  timestamptz(6) NOT NULL DEFAULT now(),
    updated_at  timestamptz(6) NOT NULL DEFAULT now()
);

CREATE INDEX IF NOT EXISTS idx_tasks_status ON tasks (status);

-- Seeds N random tasks: random name from verb+object pairs, random status,
-- created_at within the last 30 days, updated_at between created_at and now.
CREATE OR REPLACE FUNCTION seed_tasks(task_count integer)
RETURNS void AS $$
DECLARE
    verbs    text[] := ARRAY['Buy', 'Clean', 'Write', 'Review', 'Fix', 'Plan', 'Call', 'Read', 'Update', 'Prepare'];
    objects  text[] := ARRAY['groceries', 'the report', 'the kitchen', 'unit tests', 'the budget',
                             'meeting notes', 'the garden', 'emails', 'documentation', 'the presentation'];
    statuses text[] := ARRAY['TODO', 'IN_PROGRESS', 'COMPLETED'];
    created  timestamptz;
BEGIN
    FOR i IN 1..task_count LOOP
        created := now() - (random() * interval '30 days');
        INSERT INTO tasks (name, description, status, created_at, updated_at)
        VALUES (
            verbs[1 + floor(random() * array_length(verbs, 1))::int] || ' ' ||
                objects[1 + floor(random() * array_length(objects, 1))::int],
            'Auto-generated seed task #' || i,
            statuses[1 + floor(random() * array_length(statuses, 1))::int],
            created,
            created + random() * (now() - created)
        );
    END LOOP;
END;
$$ LANGUAGE plpgsql;

SELECT seed_tasks(50);
