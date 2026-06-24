-- 清理多余的艺术家数据，只保留前20个
DELETE FROM artists WHERE id NOT IN (
    SELECT id FROM (
        SELECT id FROM artists ORDER BY id LIMIT 20
    ) AS keep_artists
);

-- 验证清理结果
SELECT COUNT(*) AS remaining_artists FROM artists;