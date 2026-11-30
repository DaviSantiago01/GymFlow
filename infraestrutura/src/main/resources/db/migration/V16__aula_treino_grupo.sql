-- Treinos de grupo passam a ser marcados em aulas da grade: o treino aponta para a aula, e cada presença confirmada
-- ocupa uma inscrição nela (AIN_INSCRICAO_AULA). Treinos anteriores a esta versão ficam sem aula.
ALTER TABLE TGR_TREINO_GRUPO ADD AUL_ID BIGINT;
ALTER TABLE TGR_TREINO_GRUPO ADD CONSTRAINT FK_TGR_AULA FOREIGN KEY (AUL_ID) REFERENCES AUL_AULA(AUL_ID);
CREATE INDEX IX_TGR_AULA ON TGR_TREINO_GRUPO(AUL_ID);
-- As vagas passaram a ser as da aula; a contagem por modalidade e horário não é mais usada.
DROP INDEX IX_TGR_MODALIDADE_HORARIO;
