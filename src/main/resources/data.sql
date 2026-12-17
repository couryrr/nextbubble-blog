INSERT INTO blogs (title, slug, path)
SELECT 'test 1', 'test-1', '/some/path'
WHERE NOT EXISTS (SELECT 1 FROM blogs WHERE slug = 'test-1');