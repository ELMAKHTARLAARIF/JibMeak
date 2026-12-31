
<!DOCTYPE html>
<html lang="fr">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>Connexion | JibMeak</title>
    <link rel="stylesheet" href="${url.resourcesPath}/css/login.css">
</head>
<body>

<main class="page">

    <aside class="hero">
        <div class="art" aria-hidden="true">
            <div class="route route-one"></div>
            <div class="route route-two"></div>
            <div class="pin pin-one">📦</div>
            <div class="pin pin-two">📍</div>
            <div class="delivery">🚗</div>
            <div class="floating-box">📦</div>
        </div>

        <div class="intro">
            <p class="logo">
                📦 JibMeak <i></i>
                <span lang="ar" dir="rtl">جيب معاك</span>
            </p>

            <h2>Un trajet, plusieurs possibilités, un service rendu.</h2>

            <ul>
                <li>📦 Envoi de colis interurbain</li>
                <li>🛒 Achat à la demande</li>
                <li>📍 Suivi GPS en temps réel</li>
                <li>🇲🇦 Communauté 100% Maroc</li>
            </ul>
        </div>
    </aside>

    <section class="side">

        <nav class="topbar">
            <span><strong>FR</strong> | AR</span>
            <a href="mailto:contact@jibmeak.ma">❔ Aide &amp; Contact</a>
        </nav>

        <div class="card">

            <span class="badge">📦</span>

            <h1>
                Bienvenue sur JibMeak |
                <span lang="ar" dir="rtl">جيب معاك</span>
            </h1>

            <p class="lead">
                Plateforme collaborative de livraison et d’achat
            </p>

            <nav class="tabs">
                <span class="active">Se connecter</span>
                <#if realm.registrationAllowed && !registrationDisabled??>
                    <a href="${url.registrationUrl}">S’inscrire</a>
                </#if>
            </nav>

            <#if message?has_content>
                <div class="alert ${message.type}">
                    ${message.summary}
                </div>
            </#if>

            <form id="kc-form-login"
                  action="${url.loginAction}"
                  method="post">

                <label for="username">Adresse e-mail</label>

                <div class="field">
                    <span aria-hidden="true">👤</span>
                    <input
                        id="username"
                        name="username"
                        value="${(login.username!'')}"
                        type="text"
                        autocomplete="username"
                        autofocus
                        placeholder="exemple@email.com"
                        aria-invalid="<#if messagesPerField.existsError('username','password')>true<#else>false</#if>"
                    >
                </div>

                <#if messagesPerField.existsError('username')>
                    <small class="error">
                        ${messagesPerField.get('username')}
                    </small>
                </#if>

                <label for="password">Mot de passe</label>

                <div class="field">
                    <span aria-hidden="true">🔒</span>
                    <input
                        id="password"
                        name="password"
                        type="password"
                        autocomplete="current-password"
                        placeholder="••••••••••••"
                    >
                    <button
                        type="button"
                        class="eye"
                        onclick="togglePassword()"
                        aria-label="Afficher le mot de passe"
                    >👁️</button>
                </div>

                <#if messagesPerField.existsError('password')>
                    <small class="error">
                        ${messagesPerField.get('password')}
                    </small>
                </#if>

                <div class="options">

                    <#if realm.rememberMe && !usernameEditDisabled??>
                        <label class="remember">
                            <input
                                type="checkbox"
                                name="rememberMe"
                                <#if login.rememberMe?? && login.rememberMe>checked</#if>
                            >
                            Se souvenir de moi
                        </label>
                    </#if>

                    <#if realm.resetPasswordAllowed>
                        <a href="${url.loginResetCredentialsUrl}">
                            Mot de passe oublié ?
                        </a>
                    </#if>

                </div>

                <#if auth?has_content && auth.selectedCredential?has_content>
                    <input
                        type="hidden"
                        name="credentialId"
                        value="${auth.selectedCredential}"
                    >
                </#if>

                <button type="submit" class="primary" name="login" value="true">
                    Se connecter à mon espace →
                </button>

            </form>

            <ul class="roles">
                <li>Client 📦</li>
                <li>Conducteur 🚗</li>
                <li>Destinataire 📍</li>
            </ul>

            <#if realm.password && social.providers?? && social.providers?has_content>
                <p class="divider">ou continuer avec</p>

                <div class="social">
                    <#list social.providers as provider>
                        <a href="${provider.loginUrl}">
                            ${provider.displayName}
                        </a>
                    </#list>
                </div>
            </#if>

            <#if realm.registrationAllowed && !registrationDisabled??>
                <p class="signup">
                    Nouveau ici ?
                    <a href="${url.registrationUrl}">
                        Créer un compte en 1 minute
                    </a>
                </p>
            </#if>

        </div>

        <footer>
            🔒 Connexion sécurisée • JibMeak
        </footer>

    </section>

</main>

<script>
    function togglePassword() {
        const input = document.getElementById('password');
        input.type = input.type === 'password' ? 'text' : 'password';
    }
</script>

</body>
</html>
