<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions"%>
            <c:set var="requestURI" value="${pageContext.request.requestURI}" />

            <!DOCTYPE html>
            <html lang="it" data-context-path="${pageContext.servletContext.contextPath}">

            <head>
                <meta charset="UTF-8">
                <meta http-equiv="Content-type" content="text/html; charset=UTF-8">
                <meta http-equiv="X-UA-Compatible" content="IE=edge">
                <meta name="viewport" content="width=device-width, initial-scale=1.0">

                <!-- TITLE -->
                <c:choose>
                    <c:when test="${fn:contains(requestURI, '/login')}">
                        <title>Accedi - MoneyArt</title>
                    </c:when>
                    <c:when test="${fn:contains(requestURI, '/signup')}">
                        <title>Registrazione - MoneyArt</title>
                    </c:when>
                    <c:when test="${fn:contains(requestURI, '/checkout')}">
                        <title>Checkout - MoneyArt</title>
                    </c:when>
                    <c:when test="${fn:contains(requestURI, '/profiloUtente')}">
                        <title>Profilo Utente - MoneyArt</title>
                    </c:when>
                    <c:when test="${fn:contains(requestURI, '/home')}">
                        <title>Home - MoneyArt</title>
                    </c:when>
                    <c:when test="${fn:contains(requestURI, '/profiloUtente')}">
                        <title>Profilo - MoneyArt</title>
                    </c:when>
                    <c:when test="${fn:contains(requestURI, '/esplora')}">
                        <title>Esplora - MoneyArt</title>
                    </c:when>
                    <c:when test="${fn:contains(requestURI, '/asta')}">
                        <title>Asta - MoneyArt</title>
                    </c:when>
                    <c:when test="${fn:contains(requestURI, '/marketplace')}">
                        <title>Marketplace - MoneyArt</title>
                    </c:when>
                    <c:when test="${fn:contains(requestURI, '/rivendita')}">
                        <title>Rivendita - MoneyArt</title>
                    </c:when>
                    <c:when test="${fn:contains(requestURI, '/notifiche')}">
                        <title>Notifiche - MoneyArt</title>
                    </c:when>
                    <c:when test="${fn:contains(requestURI, '/segnalazioni')}">
                        <title>Segnalazioni - MoneyArt</title>
                    </c:when>
                    <c:when test="${fn:contains(requestURI, '/opereUtente')}">
                        <title>Le tue Opere - MoneyArt</title>
                    </c:when>
                    <c:when test="${fn:contains(requestURI, '/asteCreateUtente')}">
                        <title>Le tue Aste - MoneyArt</title>
                    </c:when>
                    <c:when test="${fn:contains(requestURI, '/rivenditeUtente')}">
                        <title>Le tue Rivendite - MoneyArt</title>
                    </c:when>
                    <c:otherwise>
                        <!-- Caso con path /MoneyArt_war/ (all'avvio del server) -->
                        <!-- TODO: Trovare una soluzione migliore -->
                        <title>Home - MoneyArt</title>
                    </c:otherwise>
                </c:choose>

                <!-- STYLESHEETS -->
                <link rel="stylesheet" href="${pageContext.servletContext.contextPath}/static/style/fragments_style.min.css">
                <link rel="stylesheet" href="${pageContext.servletContext.contextPath}/static/style/print.min.css" media="print">
                <c:choose>
                    <c:when test="${fn:contains(requestURI, '/login')}">
                        <link rel="stylesheet" href="${pageContext.servletContext.contextPath}/static/style/signup_style.min.css">
                    </c:when>
                    <c:when test="${fn:contains(requestURI, '/signup')}">
                        <link rel="stylesheet" href="${pageContext.servletContext.contextPath}/static/style/signup_style.min.css">
                    </c:when>
                    <c:when test="${fn:contains(requestURI, '/checkout')}">
                        <link rel="stylesheet" href="${pageContext.servletContext.contextPath}/static/style/checkout_style.min.css">
                    </c:when>
                    <c:when test="${fn:contains(requestURI, '/esplora')}">
                        <link rel="stylesheet" href="${pageContext.servletContext.contextPath}/static/style/explore_style.min.css">
                    </c:when>
                    <c:when test="${fn:contains(requestURI, '/asta')}">
                        <link rel="stylesheet" href="${pageContext.servletContext.contextPath}/static/style/pagina_asta_style.min.css">
                    </c:when>

                    <c:when test="${fn:contains(requestURI, '/home')}">
                        <link rel="stylesheet" href="${pageContext.servletContext.contextPath}/static/style/homepage_style.min.css">
                    </c:when>
                    <c:when test="${fn:contains(requestURI, '/marketplace')}">
                        <link rel="stylesheet" href="${pageContext.servletContext.contextPath}/static/style/marketplace_style.min.css">
                    </c:when>
                    <c:when test="${fn:contains(requestURI, '/rivendita')}">
                        <link rel="stylesheet" href="${pageContext.servletContext.contextPath}/static/style/pagina_rivendita_style.min.css">
                    </c:when>
                    <c:when test="${fn:contains(requestURI, '/artista')}">
                        <link rel="stylesheet" href="${pageContext.servletContext.contextPath}/static/style/artista.min.css">
                    </c:when>
                    <c:when test="${fn:contains(requestURI, '/cercaOpere')}">
                        <link rel="stylesheet" href="${pageContext.servletContext.contextPath}/static/style/cercaOpere.min.css">
                    </c:when>
                    <c:when test="${fn:contains(requestURI, '/cercaUtenti')}">
                        <link rel="stylesheet" href="${pageContext.servletContext.contextPath}/static/style/cercaUtenti.min.css">
                    </c:when>
                    <c:otherwise>
                        <!-- Caso con path /MoneyArt_war/ (all'avvio del server) -->
                        <!-- TODO: Trovare una soluzione migliore -->
                        <link rel="stylesheet" href="${pageContext.servletContext.contextPath}/static/style/homepage_style.min.css">
                    </c:otherwise>
                </c:choose>

                <!-- FAVICON -->
                <link rel="shortcut icon" href="${pageContext.servletContext.contextPath}/static/favicon.ico" type="image/x-icon">
                <link rel="icon" href="${pageContext.servletContext.contextPath}/static/favicon.ico" type="image/x-icon">

                <!-- JQUERY CDN -->
                <script src="${pageContext.servletContext.contextPath}/static/js/context.min.js"></script>
                <script src="https://code.jquery.com/jquery-3.6.0.min.js" integrity="sha256-/xUj+3OJU5yExlq6GSYGSHk7tPXikynS7ogEvDej/m4=" crossorigin="anonymous"></script>
                <c:if test="${!fn:contains(requestURI, '/login') && !fn:contains(requestURI, '/signup')}">
                    <script src="https://code.jquery.com/ui/1.12.1/jquery-ui.min.js" integrity="sha256-VazP97ZCwtekAsvgPBSUwPFKdrwD3unUfSGVYrahUqU=" crossorigin="anonymous"></script>
                </c:if>

                <!-- BOOTSTRAP CDN -->
                <link rel="stylesheet" href="https://maxcdn.bootstrapcdn.com/bootstrap/4.0.0/css/bootstrap.min.css" integrity="sha384-Gn5384xqQ1aoWXA+058RXPxPg6fy4IWvTNh0E263XmFcJlSAwiGgFAW/dAiS6JXm" crossorigin="anonymous">
                <script src="https://cdnjs.cloudflare.com/ajax/libs/popper.js/1.12.9/umd/popper.min.js" integrity="sha384-ApNbgh9B+Y1QKtv3Rn7W3mgPxhU9K/ScQsAP7hUibX39j7fakFPskvXusvfa0b4Q" crossorigin="anonymous"></script>
                <script src="https://maxcdn.bootstrapcdn.com/bootstrap/4.0.0/js/bootstrap.min.js" integrity="sha384-JZR6Spejh4U02d8jOt6vLEHfe/JQGiRRSQQxSfFWpi1MquVdAyjUar5+76PVCmYl" crossorigin="anonymous"></script>


                <!-- FONTAWESOME CDN -->
                <link rel="stylesheet" href="https://use.fontawesome.com/releases/v5.13.0/css/all.css">

                <!-- BOOTSTRAP BUNDLE -->
                <c:if test="${fn:contains(requestURI, '/profiloUtente')}">
                    <link rel="stylesheet" href="https://maxcdn.bootstrapcdn.com/bootstrap/4.0.0/css/bootstrap.min.css" integrity="sha384-Gn5384xqQ1aoWXA+058RXPxPg6fy4IWvTNh0E263XmFcJlSAwiGgFAW/dAiS6JXm" crossorigin="anonymous">
                    <script src="https://maxcdn.bootstrapcdn.com/bootstrap/4.0.0/js/bootstrap.min.js" integrity="sha384-JZR6Spejh4U02d8jOt6vLEHfe/JQGiRRSQQxSfFWpi1MquVdAyjUar5+76PVCmYl" crossorigin="anonymous"></script>
                    <script src="https://cdnjs.cloudflare.com/ajax/libs/popper.js/1.12.9/umd/popper.min.js" integrity="sha384-ApNbgh9B+Y1QKtv3Rn7W3mgPxhU9K/ScQsAP7hUibX39j7fakFPskvXusvfa0b4Q" crossorigin="anonymous"></script>
                </c:if>

                <!-- JS -->
                <c:choose>
                    <c:when test="${fn:contains(requestURI, '/signup.jsp')}">
                        <script src="${pageContext.servletContext.contextPath}/static/js/signup.min.js"></script>
                    </c:when>
                    <c:when test="${fn:contains(requestURI, '/asteAdmin')}">
                        <script src="${pageContext.servletContext.contextPath}/static/js/explore.min.js"></script>
                    </c:when>
                    <c:when test="${fn:contains(requestURI, '/esplora')}">
                        <script src="${pageContext.servletContext.contextPath}/static/js/explore.min.js"></script>
                    </c:when>
                    <c:when test="${fn:contains(requestURI, '/asta')}">
                        <script src="${pageContext.servletContext.contextPath}/static/js/auction.min.js"></script>
                    </c:when>
                    <c:when test="${fn:contains(requestURI, '/marketplace')}">
                        <script src="${pageContext.servletContext.contextPath}/static/js/marketplace.min.js"></script>
                    </c:when>
                    <c:when test="${fn:contains(requestURI, '/rivendita')}">
                        <script src="${pageContext.servletContext.contextPath}/static/js/auction.min.js"></script>
                    </c:when>
                    <c:when test="${fn:contains(requestURI, '/artista')}">
                        <script src="${pageContext.servletContext.contextPath}/static/js/artist.min.js"></script>
                    </c:when>
                    <c:when test="${fn:contains(requestURI, '/home')}">
                        <script src="${pageContext.servletContext.contextPath}/static/js/home.min.js"></script>
                    </c:when>
                    <c:when test="${fn:contains(requestURI, '/cercaOpere')}">
                        <script src="${pageContext.servletContext.contextPath}/static/js/cercaOpere.min.js"></script>
                    </c:when>
                    <c:when test="${fn:contains(requestURI, '/walletInfo')}">
                        <script src="${pageContext.servletContext.contextPath}/static/js/wallet.min.js"></script>
                    </c:when>
                </c:choose>
                <script src="${pageContext.servletContext.contextPath}/static/js/header.min.js"></script>
            </head>

            <body>
                <!-- Header -->
                <div class="content-wrapper">
                    <nav class="navbar navbar-expand-custom navbar-light bg-light sticky-top auction-navigation">
                        <a class="navbar-brand" href="${pageContext.servletContext.contextPath}/pages/home.jsp">
                            <img src="${pageContext.servletContext.contextPath}/static/image/logo-moneyart-150.png"
                                 srcset="${pageContext.servletContext.contextPath}/static/image/logo-moneyart-150.png 150w,
                                         ${pageContext.servletContext.contextPath}/static/image/logo-moneyart-170.png 170w,
                                         ${pageContext.servletContext.contextPath}/static/image/logo-moneyart-240.png 240w,
                                         ${pageContext.servletContext.contextPath}/static/image/logo-moneyart-340.png 340w"
                                 sizes="150px" width="150" height="49" decoding="async" alt="MoneyArt">
                        </a>
                        <button class="navbar-toggler" type="button" data-toggle="collapse" data-target="#navbarSupportedContent" aria-controls="navbarSupportedContent" aria-expanded="false" aria-label="Toggle navigation">
                <span class="navbar-toggler-icon"></span>
            </button>

                        <div class="collapse navbar-collapse" id="navbarSupportedContent">
                            <ul class="navbar-nav mr-auto">
                                <li class="nav-item">
                                    <a class="nav-link" href="${pageContext.servletContext.contextPath}/pages/home.jsp">Home</a>
                                </li>
                                <li class="nav-item">
                                    <a class="nav-link" href="${pageContext.servletContext.contextPath}/pages/esplora.jsp#auctions">Aste</a>
                                </li>
                                <li class="nav-item">
                                    <a class="nav-link" href="${pageContext.servletContext.contextPath}/pages/esplora.jsp#artists">Artisti</a>
                                </li>
                                <li class="nav-item">
                                    <a class="nav-link" href="${pageContext.servletContext.contextPath}/pages/marketplace.jsp">Marketplace</a>
                                </li>
                            </ul>
                            <div class="d-flex align-items-center">
                                <form id ="search-bar" class="searchbar form-inline my-2 my-lg-0" METHOD="get" action="">
                                    <input class="form-control mr-sm-2" type="search" placeholder="Cerca ..." aria-label="Search" name="action">
                                    <button class="btn btn-outline-success my-2 my-sm-0" type="submit"><i class="fas fa-search"></i></button>
                                </form>
                                <label class="switch ml-3 mb-0">
                                    <input type="checkbox">
                                    <span class="slider"></span>
                                </label>
                            </div>

                            <c:choose>
                                <c:when test="${empty sessionScope.utente && empty sessionScope.admin}">
                                    <div class="log-buttons">
                                        <a href="${pageContext.servletContext.contextPath}/pages/login.jsp" class="login-button">Login</a>
                                        <a href="${pageContext.servletContext.contextPath}/pages/signup.jsp" class="signup-button">Signup</a>
                                    </div>
                                </c:when>
                                <c:otherwise>
                                    <c:choose>
                                        <c:when test="${empty sessionScope.admin}">
                                            <div class="account-buttons">
                                                <a href="${pageContext.servletContext.contextPath}/pages/profiloUtente.jsp" title="Account">
                                                    <i class="fas fa-user-alt"></i>
                                                </a>
                                                <a href="${pageContext.servletContext.contextPath}/logout" title="Esci">
                                                    <i class="fas fa-sign-out-alt"></i>
                                                </a>
                                            </div>
                                        </c:when>
                                        <c:when test="${empty sessionScope.utente}">
                                            <div class="account-buttons">
                                                <a href="${pageContext.servletContext.contextPath}/pages/admin/profiloAdmin.jsp" title="Admin">
                                                    <i class="fas fa-user-cog"></i>
                                                </a>
                                                <a href="${pageContext.servletContext.contextPath}/logout" title="Esci">
                                                    <i class="fas fa-sign-out-alt"></i>
                                                </a>
                                            </div>
                                        </c:when>
                                    </c:choose>

                                </c:otherwise>
                            </c:choose>
                        </div>
                    </nav>
                </div>

                <!-- Header -->