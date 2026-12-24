IF DB_ID('quizawy') IS NULL
    CREATE DATABASE quizawy;
GO

IF SUSER_ID('quizawy') IS NULL
    CREATE LOGIN quizawy WITH PASSWORD = 'Quizawy123!', CHECK_POLICY = OFF;
GO

USE quizawy;
GO

IF USER_ID('quizawy') IS NULL
    CREATE USER quizawy FOR LOGIN quizawy;
GO

ALTER ROLE db_owner ADD MEMBER quizawy;
GO
