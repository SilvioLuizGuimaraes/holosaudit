-- Chave de idempotência do acesso bruto. O coletor gera esse id ao publicar na fila,
-- e a trava de valor único impede que a mesma mensagem seja gravada duas vezes caso
-- o processador leia ela de novo depois de uma queda.

ALTER TABLE auditoriaAcessoBruto ADD idMensagem UNIQUEIDENTIFIER NULL;
GO

-- Linhas que já existiam não têm id vindo do coletor; recebem um para poder ser obrigatório
UPDATE auditoriaAcessoBruto SET idMensagem = NEWID() WHERE idMensagem IS NULL;
GO

ALTER TABLE auditoriaAcessoBruto ALTER COLUMN idMensagem UNIQUEIDENTIFIER NOT NULL;
GO

ALTER TABLE auditoriaAcessoBruto ADD CONSTRAINT UQ_bruto_mensagem UNIQUE (idMensagem);
GO
