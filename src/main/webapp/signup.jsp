<%@ page contentType="text/html; charset=UTF-8" language="java" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<!DOCTYPE html>
<html lang="pt-BR">
<head>
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Sign Up</title>
    <link rel="stylesheet" href="css/signup.css">
    <script>
        const formatCelular = (value) => {
            return value
                .replace(/\D/g, '')
                .replace(/^(\d{2})(\d)/, '($1) $2')
                .replace(/(\d{5})(\d)/, '$1-$2')
                .slice(0, 15);
        };

        const formatCPF = (value) => {
            return value
                .replace(/\D/g, '')
                .replace(/(\d{3})(\d)/, '$1.$2')
                .replace(/(\d{3})(\d)/, '$1.$2')
                .replace(/(\d{3})(\d{1,2})$/, '$1-$2')
                .slice(0, 14);
        };

        const onCPFInput = (event) => {
            let value = event.target.value.replace(/\D/g, '');
            if (value.length <= 11) {
                event.target.value = formatCPF(value);
            } else {
                event.target.value = formatCPF(value.slice(0, 11));
            }
        };
    </script>
</head>
<body>
<div class="container">
    <div class="left-side">
        <h1>JUNTE-SE<br>A NÓS</h1>
        <p>Crie sua conta para começar a explorar todas as funcionalidades e benefícios que oferecemos.<br></p>
        <p>Preencha os campos ao lado para se registrar e aproveitar nossos serviços.</p>
    </div>
    <div class="right-side">
        <div class="signup-box">
            <h2>Sign Up</h2>
            <c:if test="${not empty successMessage}"><p role="status" style="color:#1b7f3b;text-align:center;margin:0 0 16px"><c:out value="${successMessage}"/></p></c:if>
            <c:if test="${not empty errorMessage}"><p role="alert" style="color:#c0262d;text-align:center;margin:0 0 16px"><c:out value="${errorMessage}"/></p></c:if>
            <form action="/signup" method="post">
                <div class="signup-container">
                    <div class="input-group">
                        <div class="input-container">
                            <input type="text" id="nome" name="nome" placeholder="Nome" required value="<c:out value='${param.nome}'/>">
                            <img class="icon" src="img/user.png" alt="Ícone de usuário">
                        </div>
                    </div>
                    <div class="input-group">
                        <div class="input-container">
                            <input type="text" id="numero" name="numero" placeholder="Número" required value="<c:out value='${param.numero}'/>"
                                   oninput="this.value = formatCelular(this.value)">
                            <img class="icon" src="img/telephone.png" alt="Ícone de telefone">
                        </div>
                    </div>
                    <div class="input-group">
                        <div class="input-container">
                            <input type="email" id="email" name="email" placeholder="E-mail" required value="<c:out value='${param.email}'/>">
                            <img class="icon" src="img/mail.png" alt="Ícone de email">
                        </div>
                    </div>
                    <div class="input-group">
                        <div class="input-container">
                            <input type="password" id="senha" name="senha" placeholder="Senha" required minlength="6">
                            <img class="icon" src="img/lock.png" alt="Ícone de cadeado">
                        </div>
                    </div>
                    <div class="input-group">
                        <div class="input-container">
                            <input type="text" id="cpf" name="cpf" placeholder="CPF" required value="<c:out value='${param.cpf}'/>" oninput="onCPFInput(event)">
                            <img class="icon" src="img/id-card.png" alt="Ícone de identificação">
                        </div>
                    </div>
                </div>
                <p style="font-size:12px;margin-top:16px">Projeto acadêmico de demonstração: não use dados reais.</p>
                <button type="submit">Sign up</button>
                <p>Já possui uma conta? <a href="/login">Login</a></p>
            </form>
        </div>
    </div>
</div>
</body>
</html>
