<%@ page contentType="text/html; charset=UTF-8" language="java" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<!DOCTYPE html>
<html lang="pt-br">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Cadastrar um Voo</title>
    <link rel="stylesheet" href="/admin/css/cadastrar-voos.css">
</head>
<body>
<header>
    <div class="logo">
        <img src="/img/logo.png" alt="Logo">
    </div>
    <div class="menu">
        <ul>
            <li><a href="/home">Home</a></li>
            <li><a href="/sobre">Sobre</a></li>
            <li><a href="/contact">Contato</a></li>
            <li><a href="/admin/dashboard">Dashboard</a></li>
        </ul>
    </div>
    <div class="user-menu">
        <div class="user-icon">
            <img src="/img/user.png" alt="User Icon">
        </div>
        <span class="logout" onclick="window.location.href='/logout'">
            Logout
        </span>
        <span class="menu-icon" onclick="window.location.href='/booking'">
        Meus Bookings
    </span>
    </div>
</header>

<main>
    <h1>Cadastrar um voo</h1>
    <c:if test="${not empty successMessage}"><p role="status" style="color:#1b7f3b;text-align:center;margin:0 0 16px"><c:out value="${successMessage}"/></p></c:if>
    <c:if test="${not empty errorMessage}"><p role="alert" style="color:#c0262d;text-align:center;margin:0 0 16px"><c:out value="${errorMessage}"/></p></c:if>
    <form class="flight-form" action="/admin/cadastrar-voos" method="post">
        <div class="form-group">
            <label for="voo">Número do Voo</label>
            <input name="flightNumber" id="voo" class="input-container" type="text" maxlength="7" placeholder="Digite o número do voo" required />
        </div>
        <div class="form-group">
            <label for="partida">Horário de Partida</label>
            <input id="partida" name="departureDateTime" class="input-container" type="datetime-local" required />
        </div>
        <div class="form-group">
            <label for="chegada">Horário de Chegada</label>
            <input id="chegada" name="arrivalDateTime" class="input-container" type="datetime-local" required />
        </div>
        <div class="form-group">
            <label for="origem">Origem</label>
            <input id="origem" name="origin" class="input-container" type="text" placeholder="Digite a origem" required />
        </div>
        <div class="form-group">
            <label for="preco">Preço</label>
            <input id="preco" name="price" class="input-container" type="number" min="1" step="0.01" placeholder="Digite o preço" required />
        </div>
        <div class="form-group">
            <label for="destinationSelect">Destino</label>
            <select id="destinationSelect" name="destinationId" class="input-container" required>
                <c:forEach var="destination" items="${destinations}">
                    <option value="${destination.id}">
                            ${destination.city}, ${destination.country}
                    </option>
                </c:forEach>
            </select>
        </div>
        <button type="submit" class="submit-btn">Cadastrar</button>
    </form>
</main>

<footer>
    <div class="footer-menu">
        <ul>
            <li><a href="<%= request.getContextPath() %>/sobre">Quem somos</a></li>
            <li><a href="<%= request.getContextPath() %>/home">Home</a></li>
        </ul>
        <div class="footer-copyright">
            <p>Todos os direitos reservados. Este site ou qualquer parte dele não pode ser reproduzido ou usado de
                forma alguma sem autorização expressa, por escrito, do autor ou editor, exceto pelo uso de citações
                breves em uma resenha de ebook.</p>
        </div>
    </div>
</footer>
</body>
</html>
