-- Script para corrigir coordenadas dos talões com locais reais de Jales-SP

-- Praça da Matriz - Centro
UPDATE talao SET latitude = -20.26905, longitude = -50.54628 WHERE local LIKE '%Praca da Matriz%';

-- Av. Brasil - Centro
UPDATE talao SET latitude = -20.26784, longitude = -50.54512 WHERE local LIKE '%Av. Brasil%';

-- Rua São Paulo - Jardim América
UPDATE talao SET latitude = -20.27156, longitude = -50.54215 WHERE local LIKE '%Rua Sao Paulo%';

-- Av. Antônio Olympio - Vila Maria
UPDATE talao SET latitude = -20.26321, longitude = -50.55012 WHERE local LIKE '%Antonio Olympio%';

-- Rua XV de Novembro - Centro
UPDATE talao SET latitude = -20.26842, longitude = -50.54789 WHERE local LIKE '%XV de Novembro%';

-- Praça da República - Centro
UPDATE talao SET latitude = -20.26756, longitude = -50.54685 WHERE local LIKE '%Praca da Republica%';

-- Av. Francisco Jalles - Jardim Paulista
UPDATE talao SET latitude = -20.27512, longitude = -50.53856 WHERE local LIKE '%Francisco Jalles%';

-- Rua Minas Gerais - Vila União
UPDATE talao SET latitude = -20.26189, longitude = -50.55234 WHERE local LIKE '%Minas Gerais%';

-- Terminal Rodoviário - Centro
UPDATE talao SET latitude = -20.27089, longitude = -50.54423 WHERE local LIKE '%Terminal Rodoviario%';

-- Praça do CEU - Jardim Paraíso
UPDATE talao SET latitude = -20.28156, longitude = -50.53512 WHERE local LIKE '%CEU%' OR local LIKE '%Praca CEU%';

-- Av. 7 de Setembro - Vila Industrial
UPDATE talao SET latitude = -20.25923, longitude = -50.55612 WHERE local LIKE '%7 de Setembro%';

-- Rua Rio de Janeiro - Centro
UPDATE talao SET latitude = -20.26978, longitude = -50.54856 WHERE local LIKE '%Rio de Janeiro%';

-- Lago Municipal - Centro
UPDATE talao SET latitude = -20.26612, longitude = -50.54923 WHERE local LIKE '%Lago Municipal%';

-- CAIC - Vila Maria
UPDATE talao SET latitude = -20.26234, longitude = -50.55145 WHERE local LIKE '%CAIC%';

-- Parque de Exposições
UPDATE talao SET latitude = -20.25678, longitude = -50.56012 WHERE local LIKE '%Parque de Exposicoes%';

-- Pontalinda (cidade vizinha - coordenadas aproximadas)
UPDATE talao SET latitude = -20.4414, longitude = -50.5275 WHERE local LIKE '%Pontalinda%';

-- Verificar quantos registros foram atualizados
SELECT local, COUNT(*) as quantidade, latitude, longitude
FROM talao
GROUP BY local, latitude, longitude
ORDER BY quantidade DESC;
