ALTER TABLE auditoriaAcessoBruto ADD idMensagem UNIQUEIDENTIFIER NULL;
GO

UPDATE auditoriaAcessoBruto SET idMensagem = NEWID() WHERE idMensagem IS NULL;
GO

ALTER TABLE auditoriaAcessoBruto ALTER COLUMN idMensagem UNIQUEIDENTIFIER NOT NULL;
GO

ALTER TABLE auditoriaAcessoBruto ADD CONSTRAINT UQ_bruto_mensagem UNIQUE (idMensagem);
GO