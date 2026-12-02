<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>

    <!-- Footer -->
    <div class="content-wrapper">
        <img src="${pageContext.servletContext.contextPath}/static/image/wave-footer.svg" alt="">
        <footer class="page-footer font-small blue pt-4">

            <!-- Footer Links -->
            <div class="container-fluid text-center text-md-left">

                <!-- Grid row -->
                <div class="row">

                    <!-- Grid column -->
                    <div class="col-md-4 mt-md-0 mt-3">

                        <!-- Content -->
                        <img class="footer-logo" src="<%=request.getContextPath()%>/static/image/logo-moneyart-170.png"
                             srcset="<%=request.getContextPath()%>/static/image/logo-moneyart-170.png 170w,
                                     <%=request.getContextPath()%>/static/image/logo-moneyart-240.png 240w,
                                     <%=request.getContextPath()%>/static/image/logo-moneyart-260.png 260w,
                                     <%=request.getContextPath()%>/static/image/logo-moneyart-340.png 340w"
                             sizes="(min-width: 768px) 20vw, 60vw"
                             width="170" height="55" loading="lazy" decoding="async" alt="MoneyArt">
                        <br>
                        <p class="text-justify">Lorem ipsum dolor sit amet consectetur adipisicing elit. Iure autem ab nemo ad dolorem ut, sunt sit unde reprehenderit mollitia totam neque animi impedit doloremque rem. Quae velit est optio!

                    </div>
                    <!-- Grid column -->

                    <hr class="clearfix w-100 d-md-none pb-3">

                    <!-- Grid column -->
                    <div class="col-md-4 mb-md-0 mb-3 text-center">

                        <!-- Links -->
                        <h3>Link Utili</h3>

                        <ul class="list-unstyled">
                            <li>
                                <a href="#">Marketplace</a>
                            </li>
                            <li>
                                <a href="#">Aste</a>
                            </li>
                            <li>
                                <a href="#">Artisti</a>
                            </li>
                            <li>
                                <a href="#">Contatti</a>
                            </li>
                        </ul>

                    </div>
                    <!-- Grid column -->

                    <!-- Grid column -->
                    <div class="col-md-4 mb-md-0">

                        <!-- Links -->
                        <div class="container mb-3">
                            <h5 class="text-uppercase">Entra nella community:</h5>
                            <div class="social-buttons">
                                <a class="social"><i class="fab fa-instagram"></i></a>
                                <a class="social"><i class="fab fa-facebook"></i></a>
                                <a class="social"><i class="fab fa-twitter"></i></a>
                                <a class="social"><i class="fab fa-discord"></i></a>
                            </div>
                        </div>

                        <div class="container mb-3">
                            <h5>Metodi di pagamento:</h5>
                            <div class="social-buttons">
                                <p class="payment-method"><i class="fab fa-cc-mastercard"></i></p>
                                <p class="payment-method"><i class="fab fa-cc-visa"></i></p>
                                <p class="payment-method"><i class="fab fa-cc-paypal"></i></p>
                                <p class="payment-method"><i class="fab fa-apple-pay"></i></p>
                            </div>
                        </div>

                    </div>
                    <!-- Grid column -->

                </div>
                <!-- Grid row -->

            </div>
            <!-- Footer Links -->
            <div class="container contatti mt-3 pt-3">
                <h6 class="d-inline-block">Contatti - </h6>
                <a class="contact-email" href="mailto:info@moneyart.com">info@moneyart.com</a>
            </div>
            <div class="container">
                <div class="row">
                    <div class="col-12">
                        <div class="footer-copyright py-3">
                            <p>Copyright &copy; 2022 MoneyArt - Tutti i diritti sono riservati. </p>
                        </div>
                    </div>

                </div>

            </div>
        </footer>
    </div>
    <!-- Footer -->
    </body>
</html>