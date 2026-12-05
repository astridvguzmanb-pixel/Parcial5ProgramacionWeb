angular.module('rutasApp', [])
    .controller('MainCtrl', function ($scope, $http) {
        var API = 'http://localhost:8080/api';

        $scope.ciudades = [];
        $scope.tipos = [];
        $scope.rutas = [];
        $scope.paradas = [];
        $scope.ciudadSeleccionada = null;
        $scope.rutaSeleccionada = null;
        $scope.paradaSeleccionada = null;
        $scope.mensaje = null;
        $scope.guardando = false;
        $scope.rutaForm = {};
        $scope.paradaForm = {};
        $scope.modoRuta = 'agregar';
        $scope.modoParada = 'agregar';

        function notificar(tipo, texto) {
            $scope.mensaje = { tipo: tipo, texto: texto };
        }

        function errorHttp(err, accion) {
            var codigo = (err && err.status) ? err.status : 0;
            notificar('danger', 'No se pudo ' + accion + '. Código HTTP ' + codigo + '.');
        }

        function mostrarModal(id) {
            bootstrap.Modal.getOrCreateInstance(document.getElementById(id)).show();
        }

        function ocultarModal(id) {
            var modal = bootstrap.Modal.getInstance(document.getElementById(id));
            if (modal) {
                modal.hide();
            }
        }

        function buscarPorId(lista, id) {
            for (var i = 0; i < lista.length; i++) {
                if (lista[i].id === id) {
                    return lista[i];
                }
            }
            return null;
        }

        $scope.cerrarMensaje = function () {
            $scope.mensaje = null;
        };

        $scope.cargarCiudades = function () {
            $http.get(API + '/ciudades').then(function (res) {
                $scope.ciudades = res.data;
            }, function (err) {
                errorHttp(err, 'cargar las ciudades');
            });
        };

        $scope.cargarTipos = function () {
            $http.get(API + '/tipos').then(function (res) {
                $scope.tipos = res.data;
            }, function (err) {
                errorHttp(err, 'cargar los tipos');
            });
        };

        $scope.seleccionarCiudad = function (ciudad) {
            $scope.ciudadSeleccionada = ciudad;
            $scope.rutaSeleccionada = null;
            $scope.paradaSeleccionada = null;
            $scope.paradas = [];
            $scope.cargarRutas();
        };

        $scope.cargarRutas = function () {
            if (!$scope.ciudadSeleccionada) {
                $scope.rutas = [];
                return;
            }
            $http.get(API + '/rutas/ciudad/' + $scope.ciudadSeleccionada.id).then(function (res) {
                $scope.rutas = res.data;
            }, function (err) {
                errorHttp(err, 'cargar las rutas');
            });
        };

        $scope.seleccionarRuta = function (ruta) {
            $scope.rutaSeleccionada = ruta;
            $scope.paradaSeleccionada = null;
            $scope.cargarParadas();
        };

        $scope.cargarParadas = function () {
            if (!$scope.rutaSeleccionada) {
                $scope.paradas = [];
                return;
            }
            $http.get(API + '/paradas/ruta/' + $scope.rutaSeleccionada.id).then(function (res) {
                $scope.paradas = res.data;
            }, function (err) {
                errorHttp(err, 'cargar las paradas');
            });
        };

        $scope.seleccionarParada = function (parada) {
            $scope.paradaSeleccionada = parada;
        };

        $scope.abrirModalRuta = function (editar) {
            if (!editar && !$scope.ciudadSeleccionada) {
                notificar('warning', 'Seleccione una ciudad antes de agregar una ruta.');
                return;
            }
            if (editar && !$scope.rutaSeleccionada) {
                notificar('warning', 'Seleccione la ruta que desea editar.');
                return;
            }
            if (editar) {
                $scope.modoRuta = 'editar';
                $scope.rutaForm = {
                    id: $scope.rutaSeleccionada.id,
                    nombre: $scope.rutaSeleccionada.nombre,
                    descripcion: $scope.rutaSeleccionada.descripcion,
                    tipoId: $scope.rutaSeleccionada.tipo ? $scope.rutaSeleccionada.tipo.id : null,
                    ciudadId: $scope.rutaSeleccionada.ciudad ? $scope.rutaSeleccionada.ciudad.id : $scope.ciudadSeleccionada.id
                };
            } else {
                $scope.modoRuta = 'agregar';
                $scope.rutaForm = {
                    nombre: '',
                    descripcion: '',
                    tipoId: $scope.tipos.length ? $scope.tipos[0].id : null,
                    ciudadId: $scope.ciudadSeleccionada.id
                };
            }
            mostrarModal('modalRuta');
        };

        $scope.guardarRuta = function () {
            var payload = {
                nombre: $scope.rutaForm.nombre,
                descripcion: $scope.rutaForm.descripcion,
                tipo: { id: $scope.rutaForm.tipoId },
                ciudad: { id: $scope.rutaForm.ciudadId }
            };
            var peticion = $scope.modoRuta === 'editar'
                ? $http.put(API + '/rutas/' + $scope.rutaForm.id, payload)
                : $http.post(API + '/rutas', payload);
            var eraEdicion = $scope.modoRuta === 'editar';

            $scope.guardando = true;
            peticion.then(function (res) {
                ocultarModal('modalRuta');
                notificar('success', eraEdicion ? 'Ruta actualizada.' : 'Ruta creada.');
                var guardada = res.data;
                var ciudad = buscarPorId($scope.ciudades, payload.ciudad.id);
                if (ciudad) {
                    $scope.ciudadSeleccionada = ciudad;
                }
                $http.get(API + '/rutas/ciudad/' + payload.ciudad.id).then(function (lista) {
                    $scope.rutas = lista.data;
                    $scope.seleccionarRuta(buscarPorId(lista.data, guardada.id) || guardada);
                });
            }, function (err) {
                errorHttp(err, 'guardar la ruta');
            })['finally'](function () {
                $scope.guardando = false;
            });
        };

        $scope.eliminarRuta = function () {
            if (!$scope.rutaSeleccionada) {
                notificar('warning', 'Seleccione la ruta que desea eliminar.');
                return;
            }
            if (!window.confirm('¿Eliminar la ruta "' + $scope.rutaSeleccionada.nombre + '" y sus paradas?')) {
                return;
            }
            $http.delete(API + '/rutas/' + $scope.rutaSeleccionada.id).then(function () {
                notificar('success', 'Ruta eliminada.');
                $scope.rutaSeleccionada = null;
                $scope.paradaSeleccionada = null;
                $scope.paradas = [];
                $scope.cargarRutas();
            }, function (err) {
                errorHttp(err, 'eliminar la ruta');
            });
        };

        $scope.abrirModalParada = function (editar) {
            if (!$scope.rutaSeleccionada) {
                notificar('warning', 'Seleccione una ruta antes de gestionar paradas.');
                return;
            }
            if (editar && !$scope.paradaSeleccionada) {
                notificar('warning', 'Seleccione la parada que desea editar.');
                return;
            }
            if (editar) {
                $scope.modoParada = 'editar';
                $scope.paradaForm = {
                    id: $scope.paradaSeleccionada.id,
                    nombre: $scope.paradaSeleccionada.nombre,
                    orden: $scope.paradaSeleccionada.orden,
                    longitud: $scope.paradaSeleccionada.longitud,
                    latitud: $scope.paradaSeleccionada.latitud,
                    tiempo: $scope.paradaSeleccionada.tiempo,
                    descripcion: $scope.paradaSeleccionada.descripcion,
                    rutaId: $scope.paradaSeleccionada.ruta ? $scope.paradaSeleccionada.ruta.id : $scope.rutaSeleccionada.id
                };
            } else {
                $scope.modoParada = 'agregar';
                $scope.paradaForm = {
                    nombre: '',
                    orden: ($scope.paradas.length || 0) + 1,
                    longitud: $scope.ciudadSeleccionada ? $scope.ciudadSeleccionada.longitud : 0,
                    latitud: $scope.ciudadSeleccionada ? $scope.ciudadSeleccionada.latitud : 0,
                    tiempo: 20,
                    descripcion: '',
                    rutaId: $scope.rutaSeleccionada.id
                };
            }
            mostrarModal('modalParada');
        };

        $scope.guardarParada = function () {
            var payload = {
                nombre: $scope.paradaForm.nombre,
                orden: $scope.paradaForm.orden,
                longitud: $scope.paradaForm.longitud,
                latitud: $scope.paradaForm.latitud,
                tiempo: $scope.paradaForm.tiempo,
                descripcion: $scope.paradaForm.descripcion,
                ruta: { id: $scope.paradaForm.rutaId }
            };
            var peticion = $scope.modoParada === 'editar'
                ? $http.put(API + '/paradas/' + $scope.paradaForm.id, payload)
                : $http.post(API + '/paradas', payload);
            var eraEdicion = $scope.modoParada === 'editar';

            $scope.guardando = true;
            peticion.then(function (res) {
                ocultarModal('modalParada');
                notificar('success', eraEdicion ? 'Parada actualizada.' : 'Parada creada.');
                var guardada = res.data;
                var rutaDestino = buscarPorId($scope.rutas, payload.ruta.id);
                if (rutaDestino && (!$scope.rutaSeleccionada || rutaDestino.id !== $scope.rutaSeleccionada.id)) {
                    $scope.seleccionarRuta(rutaDestino);
                    $scope.paradaSeleccionada = guardada;
                } else {
                    $scope.paradaSeleccionada = guardada;
                    $scope.cargarParadas();
                }
            }, function (err) {
                errorHttp(err, 'guardar la parada');
            })['finally'](function () {
                $scope.guardando = false;
            });
        };

        $scope.eliminarParada = function () {
            if (!$scope.paradaSeleccionada) {
                notificar('warning', 'Seleccione la parada que desea eliminar.');
                return;
            }
            if (!window.confirm('¿Eliminar la parada "' + $scope.paradaSeleccionada.nombre + '"?')) {
                return;
            }
            $http.delete(API + '/paradas/' + $scope.paradaSeleccionada.id).then(function () {
                notificar('success', 'Parada eliminada.');
                $scope.paradaSeleccionada = null;
                $scope.cargarParadas();
            }, function (err) {
                errorHttp(err, 'eliminar la parada');
            });
        };

        $scope.cargarCiudades();
        $scope.cargarTipos();
    });
