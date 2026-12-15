-- 박람회 기능 설정을 tb_expo.features(JSONB) 한 칸으로 옮긴다. 값은 지금은 {"KEY": true|false}다.
-- 없는 키는 코드(ExpoFeatureCatalog)가 기본값으로 본다. feature_revision은 그대로 쓴다.
ALTER TABLE tb_expo ADD COLUMN features JSONB NOT NULL DEFAULT '{}'::jsonb;

UPDATE tb_expo expo
SET features = setting.features
FROM (
    SELECT expo_id, jsonb_object_agg(feature_key, enabled) AS features
    FROM tb_expo_feature
    GROUP BY expo_id
) setting
WHERE setting.expo_id = expo.id;

DROP TABLE tb_expo_feature;
