-- Treinos de grupo passam a ter modalidade, escolhida entre as especialidades dos profissionais.
-- O nome guarda a grafia exibida; a chave normalizada (sem acentos e em minúsculas) conta as vagas por modalidade.
-- Treinos anteriores a esta versão ficam sem modalidade e não ocupam vaga de nenhuma.
ALTER TABLE TGR_TREINO_GRUPO ADD TGR_MODALIDADE VARCHAR(60);
ALTER TABLE TGR_TREINO_GRUPO ADD TGR_MODALIDADE_CHAVE VARCHAR(60);
ALTER TABLE TGR_TREINO_GRUPO ADD CONSTRAINT CK_TGR_MODALIDADE
    CHECK ((TGR_MODALIDADE IS NULL AND TGR_MODALIDADE_CHAVE IS NULL)
        OR (TGR_MODALIDADE IS NOT NULL AND TGR_MODALIDADE_CHAVE IS NOT NULL));
-- Consulta de vagas da modalidade por horário.
CREATE INDEX IX_TGR_MODALIDADE_HORARIO ON TGR_TREINO_GRUPO(TGR_MODALIDADE_CHAVE,TGR_INICIO);
