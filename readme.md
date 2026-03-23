## 🔐 Secure Application Design – AWS + Apache + Spring Boot

## Introducción

En este laboratorio se implementó una arquitectura segura en AWS con dos instancias EC2:

- Apache como proxy inverso y terminación HTTPS
- Spring Boot como backend seguro en puerto 5000

Se documentó el proceso completo: SSL self-signed, migración a Let's Encrypt, despliegue del backend, autenticación y pruebas finales con Postman.

---

## ☁️ Instancias EC2

Se crearon dos instancias EC2 para la arquitectura.

![EC2](images/ec2_instances.png)

---

## 🧩 Actualización del sistema

Se actualizaron los paquetes del sistema.

![Update](images/system_update.png)

Comando:
sudo dnf upgrade -y

---

## 🌐 Instalación de Apache

Se instaló Apache como servidor web.

![Apache Install](images/apache_install.png)

sudo dnf install -y httpd wget

---

## ▶️ Inicio del servicio

Se inició y habilitó Apache.

![Apache Start](images/apache_start_enable.png)

sudo systemctl start httpd  
sudo systemctl enable httpd

---

## 🔐 Security Group

Se habilitaron puertos 22 (SSH) y 80 (HTTP).

![SG](images/security_group_http_ssh.png)

---

## 🌐 Verificación

Se verificó el acceso al servidor.

![Apache Running](images/apache_running.png)

---

## 🔐 Instalación SSL

Se instalaron módulos SSL.

![SSL](images/ssl_modules_install.png)

sudo dnf install openssl mod_ssl

---

## 🔑 Certificado self-signed

Se generó un certificado SSL.

![SSL Gen](images/ssl_self_signed_generation.png)

sudo openssl req -x509 -nodes -days 365 -newkey rsa:2048 ...

---

## 📁 Verificación clave privada

Se validó la clave generada.

![Key](images/ssl_private_key.png)

---

## 📁 Verificación certificado

Se validó el certificado público.

![Cert](images/ssl_certificate_file.png)

## 🔄 Reinicio de Apache

Se reinició el servicio para aplicar la configuración SSL.

![Apache Restart](images/apache_restart.png)

sudo systemctl restart httpd

## 🔐 Habilitación de HTTPS en Security Group

Se agregó la regla para permitir tráfico HTTPS (puerto 443).

![HTTPS SG](images/security_group_https.png)

Esto permite acceder al servidor de forma segura mediante HTTPS.

## ⚠️ Advertencia de certificado no confiable

Al acceder al servidor mediante HTTPS, el navegador muestra una advertencia de seguridad.

![SSL Warning](images/ssl_browser_warning.png)

Esto ocurre porque se está utilizando un certificado **self-signed**, el cual no es reconocido por entidades certificadoras oficiales.

Este comportamiento es esperado en esta etapa del laboratorio.

## 📜 Detalles del certificado SSL

Se verificó la información del certificado desde el navegador.

![SSL Details](images/ssl_certificate_details.png)

Se observa que el certificado es autofirmado (self-signed) y contiene la información configurada durante su creación.

## 🌍 Configuración de dominio (DuckDNS)

Se configuró un dominio dinámico utilizando DuckDNS apuntando a la IP pública del servidor.

![DuckDNS](images/duckdns_domain_config.png)

El dominio fue correctamente asociado a la instancia EC2, permitiendo su uso para la generación de certificados SSL válidos.

## 🌐 Verificación del dominio

Se verificó el acceso al servidor utilizando el dominio configurado.

![Domain Working](images/domain_working_http.png)

El dominio apunta correctamente a la instancia y responde con el servidor Apache.

## ⚙️ Configuración SSL en Apache

Se configuró el archivo `ssl.conf` para utilizar el certificado generado.

![SSL Config](images/apache_ssl_config.png)

Se definieron las rutas de:
- Certificado (`.crt`)
- Clave privada (`.key`)

## 🔐 Instalación de Certbot

Se instaló Certbot para gestionar certificados SSL con Let's Encrypt.

Certbot permitirá generar certificados SSL válidos para el dominio configurado.

## 🧰 Instalación de dependencias para Certbot

Se instalaron dependencias necesarias para la ejecución de Certbot.

sudo dnf install python3 python-devel augeas-devel 

## 🐍 Configuración de entorno para Certbot

Se creó un entorno virtual e instalación de pip para ejecutar Certbot.

![Certbot Venv](images/certbot_virtualenv_setup.png)

sudo python3 -m venv /opt/certbot  
sudo /opt/certbot/bin/pip install --upgrade pip

## 📦 Instalación de paquetes Certbot

Se instalaron los paquetes `certbot` y `certbot-apache` dentro del entorno virtual.

![Certbot Pip Install](images/certbot_pip_install_packages.png)

sudo /opt/certbot/bin/pip install certbot certbot-apache

## 🌐 Configuración del VirtualHost del dominio

Se creó el archivo de configuración del sitio para el dominio en Apache.

![Apache VirtualHost](images/apache_virtualhost_config.png)

## ✅ Emisión de certificado con Let's Encrypt

Se ejecutó Certbot con el plugin de Apache para emitir e instalar automáticamente el certificado.

![Certbot HTTPS Success](images/certbot_https_success.png)

sudo certbot --apache -d arepeci2.duckdns.org

## 📜 Verificación del certificado emitido

Se validó en el navegador que el certificado activo del dominio ya es de Let's Encrypt.

![Let's Encrypt Certificate](images/letsencrypt_certificate_details.png)

## ⚠️ Prueba de HTTPS local con error inicial

Al abrir `https://localhost:5000` se observó el error `SSL_ERROR_RX_RECORD_TOO_LONG`, indicando configuración SSL local incorrecta o incompleta.

![Localhost HTTPS Error](images/localhost_https_record_too_long_error.png)

## 🔑 Generación del keystore PKCS12

Se generó el archivo de keystore para Spring Boot usando `keytool`.

![Keytool Keystore](images/keytool_generate_keystore.png)

keytool -genkeypair -alias ecikeypair -keyalg RSA -keysize 2048 -storetype PKCS12 -keystore ecikeystore.p12 -validity 3650

## ⚙️ Configuración SSL en Spring Boot

Se definieron las propiedades SSL en `application.properties` para usar el keystore generado.

![Spring SSL Properties](images/spring_ssl_application_properties.png)

## 🔍 Verificación del certificado en localhost

Finalmente se comprobó en el navegador el certificado presentado por `localhost`.

![Localhost Certificate Details](images/localhost_self_signed_certificate_details.png)

---

## 🔐 Login y ruta protegida

Se agregó el modelo `User`, el endpoint `POST /login` y la ruta protegida `GET /secure`.

- `/login`: valida `admin / 1234` y crea sesión.
- `/secure`: requiere sesión activa.

### Prueba en Postman

1. `POST https://localhost:5000/login` con usuario `admin` y contraseña `1234`.

![Login Postman](images/login.png)

2. `GET https://localhost:5000/secure`

- Sin login: `401 Unauthorized`
- Después de login: `Acceso autorizado`

![Secure Postman](images/secure.png)

---

## 🚀 Despliegue del JAR en EC2 (Spring)

Se realizó conexión por SFTP a la instancia de Spring y se subió el archivo JAR.

![Subir JAR](images/subirJar.png)

Comando usado en la instancia:

java -jar secure-backend-0.0.1-SNAPSHOT.jar

Aplicación iniciada correctamente en HTTPS (puerto 5000).

![Running JAR](images/runningJar.png)

---

## 🌐 Proxy en Apache hacia Spring EC2

Entramos a Apache y en el VirtualHost SSL (`/etc/httpd/conf.d/ssl.conf`) configuramos el proxy a la IP privada de la instancia Spring.

```apache
ProxyPass / https://<IP_PRIVADA_SPRING>:5000/
ProxyPassReverse / https://<IP_PRIVADA_SPRING>:5000/
```

![Proxy Apache](images/proxy.png)

---

## 🛡️ Regla en Security Group de Spring

Se agregó la regla de entrada para habilitar el puerto 5000 en la instancia de Spring.

![Regla Spring](images/ReglaSpring.png)

---

## 🧪 Prueba del proxy por IP pública de Apache

Se probó en Postman contra la IP pública de Apache y la ruta /secure.

Resultado: Acceso autorizado.

![Prueba IP Apache](images/pruebaipApache.png)

---

## 🌍 Actualización de DuckDNS a IP de Apache

En DuckDNS se configuró el dominio para apuntar a la IP pública de la instancia Apache.

![DuckDNS Apache](images/DuckApache.png)

---

## ✅ Prueba final por dominio DuckDNS

Se validó en Postman usando el dominio DuckDNS sobre HTTPS.

Resultado: Acceso autorizado.

![Prueba DuckDNS](images/PruebaDuckDns.png)

---

## 🛡️ Seguridad implementada

- HTTPS público en Apache con Let's Encrypt
- HTTPS interno hacia backend Spring Boot en puerto 5000
- Proxy inverso Apache -> Spring por IP privada
- Login con sesión para proteger `/secure`
- Contraseñas verificadas con BCrypt

---

## 🧪 Resultados

- Dominio DuckDNS funcionando sobre HTTPS
- Backend desplegado y ejecutándose correctamente en EC2
- Rutas protegidas validadas en Postman
- Flujo completo Apache + Spring operativo



## 🎥 Video de demostración

https://youtu.be/m543BTWLSSw

---

---

## ✅ Mejoras finales realizadas

- Se dejó un solo flujo de autenticación por sesión (sin HTTP Basic).
- El login ahora responde en JSON con estado y timestamp.
- Se agregó endpoint `POST /logout` para cerrar sesión de forma explícita.
- La ruta `/secure` se mantiene protegida y responde en JSON.

### Evidencia en Postman

Login exitoso con respuesta en JSON:

![Login JSON](images/loginMejorado.png)

Acceso autorizado a la ruta protegida:

![Secure JSON](images/secureMejorado.png)

---
## 🚀 Conclusión

Se logró desplegar una aplicación segura en AWS con proxy en Apache, backend Spring Boot con SSL y autenticación básica funcional, validando el flujo completo por IP pública y por dominio.

---

## 👨‍💻 Información del proyecto

- Autor: Esteban Aguilera
- Universidad: Escuela Colombiana de Ingeniería
- Asignatura: Arquitecturas Empresariales (AREP)

