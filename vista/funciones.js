    let clienteChat = null;
    let cancionActual = null;
    let nicknameActual = null;

    function setConectado(conectado) {
      document.getElementById('btnConectar').disabled = conectado;
      document.getElementById('nicknameOrigen').disabled = conectado;
      document.getElementById('btnDesconectar').disabled = !conectado;
      document.getElementById('message').disabled = !conectado;      
      document.getElementById('btnEnviarGrupal').disabled = !conectado;
      document.getElementById('messagePrivado').disabled = !conectado;      
      document.getElementById('nicknameDestino').disabled = !conectado;
      document.getElementById('btnEnviarPrivado').disabled = !conectado;
      
      // Controles de canción
      document.getElementById('cancionOrigen').disabled = !conectado;
      document.getElementById('btnEnviarCancion').disabled = !conectado;
      document.getElementById('btnDesconectarCancion').disabled = !conectado;
    }
    
    function conectar() {
      const socket = new SockJS('http://localhost:5000/ws');
      clienteChat = Stomp.over(socket);

      nicknameActual = document.getElementById('nicknameOrigen').value;
      
      if (!nicknameActual || nicknameActual.trim() === '') {
        alert('Por favor, ingresa un nickname');
        return;
      }

      clienteChat.connect(
        { nickname: nicknameActual },
        suscripcionAChat
      );
    }

    function desconectar() {
      // Si está reproduciendo una canción, detenerla primero
      if (cancionActual) {
        enviarGestionCancion('DETENER');
      }
      
      if (clienteChat !== null) {
        clienteChat.disconnect(() => {          
          setConectado(false);
          cancionActual = null;
          nicknameActual = null;
        });
        clienteChat = null;
      }
    }

    function suscripcionAChat(frame) {     
      console.log('Conectado: ' + frame);
      
      // Suscripción al chat grupal
      clienteChat.subscribe('/chatGrupal/salaChatPublica', recibirMensajeGrupal);
      // Suscripción al canal privado del usuario
      clienteChat.subscribe(`/chatPrivado/${nicknameActual}`, recibirMensajePrivado);
      // Suscripción a las notificaciones generales de conexión/desconexión de usuarios
      clienteChat.subscribe('/chatGrupal/notificaciones', recibirNotificacion);
      
      setConectado(true);
    }

    function recibirMensajeGrupal(message) {
      const data = JSON.parse(message.body);
      const referenciaDivMensajes = document.getElementById('mensajesGrupales');
      const nuevoParrafo = document.createElement('p');
      nuevoParrafo.textContent = data.contenido;
      referenciaDivMensajes.appendChild(nuevoParrafo);
    }

    function recibirMensajePrivado(message) {
      const data = JSON.parse(message.body);
      const referenciaDivMensajes = document.getElementById('mensajesPrivados');
      const nuevoParrafo = document.createElement('p');
      nuevoParrafo.textContent = data.contenido;
      referenciaDivMensajes.appendChild(nuevoParrafo);
    }

    function recibirNotificacion(message) {
      const data = message.body;
      const referenciaDivMensajes = document.getElementById('usuariosConectados');
      const nuevoParrafo = document.createElement('p');
      nuevoParrafo.textContent = data;
      referenciaDivMensajes.appendChild(nuevoParrafo);
    }

    function recibirReaccion(message){
      try {
        const reaccionData = JSON.parse(message.body);
        console.log("Reacción recibida: ", reaccionData);
        
        // Verificar que la reacción es para la canción que estamos reproduciendo
        if (reaccionData.nombreCancion !== cancionActual) {
          return; // No mostrar reacciones de otras canciones
        }
        
        const contenedor = document.getElementById("mensajes");
        const burbuja = document.createElement("div");
        burbuja.classList.add("reaccion-burbuja");

        let icono = "";
        switch(reaccionData.tipoReaccion){
            case "like":
                icono = '<i class="fa-solid fa-thumbs-up icon-like"></i>';
                break;
            case "heart":
                icono = '<i class="fa-solid fa-heart icon-heart"></i>';
                break;
            case "sad":
                icono = '<i class="fa-solid fa-face-sad-tear icon-sad"></i>';
                break;
            case "fun":
                icono = '<i class="fa-solid fa-laugh icon-fun"></i>';
                break;
        }

        // Agregar información del usuario que envió la reacción
        burbuja.innerHTML = icono + `<span class="usuario-reaccion">${reaccionData.nickname}</span>`;
        contenedor.appendChild(burbuja);

        setTimeout(() => {
           burbuja.remove();
        }, 3000);
        
      } catch (error) {
        console.error("Error procesando reacción:", error);
      }
    }

    function recibirNotificacionCancion(message) {
      try {
        const notificacion = JSON.parse(message.body);
        console.log("Notificación de canción recibida:", notificacion);
        
        const contenedor = document.getElementById('notificacionesCanciones');
        const elemento = document.createElement('p');
        elemento.textContent = notificacion.mensaje;
        elemento.className = 'notificacion-cancion';
        
        contenedor.appendChild(elemento);
        
        // Auto-eliminar después de 5 segundos
        setTimeout(() => {
          if (elemento.parentNode) {
            elemento.remove();
          }
        }, 5000);
        
      } catch (error) {
        console.error("Error procesando notificación de canción:", error);
      }
    }

    function enviarMensajeGrupalServidor() {
      const input = document.getElementById('message');
      const nicknameInput = document.getElementById('nicknameOrigen');
      if (clienteChat && clienteChat.connected) {
          const mensaje = {
          contenido: input.value,
          nickname: nicknameInput.value
        };
    
        clienteChat.send("/apiChat/enviarMensajePublico", {}, JSON.stringify(mensaje));
        input.value = '';
      } else {
        alert("No estás conectado.");
      }
    }

    function enviarMensajePrivadoServidor() {
      const input = document.getElementById('messagePrivado');
      const nicknameOrigenInput = document.getElementById('nicknameOrigen');
      const nicknameDestinoInput = document.getElementById('nicknameDestino');
      if (clienteChat && clienteChat.connected) {
          const mensaje = {
          contenido: input.value,
          nicknameOrigen: nicknameOrigenInput.value,
          nicknameDestino: nicknameDestinoInput.value          

        };
    
        clienteChat.send("/apiChat/enviarMensajePrivado", {}, JSON.stringify(mensaje));
        input.value = '';
      } else {
        alert("No estás conectado.");
      }
    }

    function enviarReaccionServidor(event){
      if (!cancionActual) {
        alert("Primero debes iniciar la reproducción de una canción para enviar reacciones.");
        return;
      }

      const icon = event.target;
      handleReactionClick(icon);

      const tipoReaccion = event.target.dataset.reaction;
      if(clienteChat && clienteChat.connected){
          const reaccionData = {
            nombreCancion: cancionActual,
            nickname: nicknameActual,
            tipoReaccion: tipoReaccion
          };
          
          clienteChat.send("/app/enviarReaccion", {}, JSON.stringify(reaccionData));
          console.log("Reacción enviada:", reaccionData);
      }else{
          alert("No estás conectado al servidor de reacciones.");
      }
    }

    function enviarCancionServidor() {
      const inputCancion = document.getElementById('cancionOrigen');
      const nombreCancion = inputCancion.value.trim();
      
      if (!nombreCancion) {
        alert('Por favor, ingresa el nombre de una canción');
        return;
      }
      
      if (cancionActual) {
        alert('Ya tienes una canción reproduciéndose. Detén la actual primero.');
        return;
      }
      
      enviarGestionCancion('INICIAR', nombreCancion);
    }

    function desconectarCancion() {
      if (!cancionActual) {
        alert('No hay ninguna canción reproduciéndose');
        return;
      }
      
      enviarGestionCancion('DETENER');
    }

    function enviarGestionCancion(accion, nombreCancion = null) {
      if (clienteChat && clienteChat.connected) {
        const cancionData = {
          nombreCancion: nombreCancion || cancionActual,
          nickname: nicknameActual,
          accion: accion
        };
        
        clienteChat.send("/app/gestionarCancion", {}, JSON.stringify(cancionData));
        
        if (accion === 'INICIAR') {
          cancionActual = nombreCancion;
          actualizarEstadoCancion(true);
          suscribirseACancion(nombreCancion);
          document.getElementById('cancionOrigen').value = '';
        } else if (accion === 'DETENER') {
          desuscribirseDeCancion(cancionActual);
          cancionActual = null;
          actualizarEstadoCancion(false);
        }
        
        console.log("Gestión de canción enviada:", cancionData);
      } else {
        alert("No estás conectado al servidor.");
      }
    }

    function suscribirseACancion(nombreCancion) {
      const canalCancion = `/brokerDeReacciones/reaccionesPorCancion/${nombreCancion.replaceAll(' ', '_')}`;
      const canalNotificaciones = `/brokerDeCanciones/notificaciones/${nombreCancion.replaceAll(' ', '_')}`;
      
      clienteChat.subscribe(canalCancion, recibirReaccion);
      clienteChat.subscribe(canalNotificaciones, recibirNotificacionCancion);
      
      console.log(`Suscrito a canales: ${canalCancion}, ${canalNotificaciones}`);
    }

    function desuscribirseDeCancion(nombreCancion) {
      // En STOMP, las suscripciones se manejan automáticamente, pero podríamos guardar las referencias si fuera necesario
      console.log(`Desuscrito de canales de la canción: ${nombreCancion}`);
    }

    function actualizarEstadoCancion(reproduciendose) {
      const inputCancion = document.getElementById('cancionOrigen');
      const btnEnviar = document.getElementById('btnEnviarCancion');
      const btnDesconectar = document.getElementById('btnDesconectarCancion');
      const infoCancion = document.getElementById('infoCancionActual');
      
      inputCancion.disabled = reproduciendose;
      btnEnviar.disabled = reproduciendose;
      btnDesconectar.disabled = !reproduciendose;
      
      if (reproduciendose) {
        infoCancion.textContent = `🎵 Reproduciendo: ${cancionActual}`;
        infoCancion.style.display = 'block';
      } else {
        infoCancion.textContent = '';
        infoCancion.style.display = 'none';
      }
    }