package com.example.mascotasandroid.ui;

import android.net.Uri;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.MenuItem;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.PickVisualMediaRequest;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.media3.common.MediaItem;
import androidx.media3.exoplayer.ExoPlayer;

import com.bumptech.glide.Glide;
import com.example.mascotasandroid.R;
import com.example.mascotasandroid.controller.Callback;
import com.example.mascotasandroid.controller.MascotaController;
import com.example.mascotasandroid.databinding.ActivityFormularioBinding;
import com.example.mascotasandroid.model.Especie;
import com.example.mascotasandroid.model.MascotaRequest;
import com.example.mascotasandroid.model.MascotaResponse;
import com.example.mascotasandroid.util.Archivos;
import com.example.mascotasandroid.util.ImagenBase64;
import com.example.mascotasandroid.util.Permisos;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class FormularioActivity extends AppCompatActivity {

    private ActivityFormularioBinding binding;
    private MascotaController controlador;
    private List<Especie> especies = new ArrayList<>();
    private int mascotaId;
    private boolean cargandoDatos = true;

    private File archivoFoto;
    private File archivoVideo;
    private File fotoPendiente;
    private File videoPendiente;
    private ExoPlayer reproductor;
    private Runnable accionCamaraPendiente;

    private final ExecutorService tareas = Executors.newSingleThreadExecutor();
    private final Handler principal = new Handler(Looper.getMainLooper());

    private ActivityResultLauncher<String> permisoCamara;
    private ActivityResultLauncher<Uri> tomarFoto;
    private ActivityResultLauncher<Uri> grabarVideo;
    private ActivityResultLauncher<PickVisualMediaRequest> elegirFoto;
    private ActivityResultLauncher<String[]> elegirVideo;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityFormularioBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        setSupportActionBar(binding.toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        mascotaId = savedInstanceState == null ? getIntent().getIntExtra("mascotaId", 0)
                : savedInstanceState.getInt("mascotaId");
        binding.toolbar.setTitle(mascotaId == 0
                ? R.string.formulario_nuevo : R.string.formulario_editar);
        controlador = new MascotaController(this);

        registrarResultados();
        if (savedInstanceState != null) {
            fotoPendiente = recuperarArchivo(savedInstanceState, "fotoPendiente");
            videoPendiente = recuperarArchivo(savedInstanceState, "videoPendiente");
            archivoFoto = recuperarArchivo(savedInstanceState, "archivoFoto");
            archivoVideo = recuperarArchivo(savedInstanceState, "archivoVideo");
            if (archivoFoto != null) {
                mostrarFoto(archivoFoto);
            }
            if (archivoVideo != null) {
                mostrarVideo(archivoVideo);
            }
        }

        binding.btnTomarFoto.setOnClickListener(v -> iniciarCamara(() -> {
            try {
                fotoPendiente = Archivos.crearTemporalImagen(this);
                tomarFoto.launch(Archivos.uriParaArchivo(this, fotoPendiente));
            } catch (IOException error) {
                Toast.makeText(this, error.getMessage(), Toast.LENGTH_LONG).show();
            }
        }));

        binding.btnElegirFoto.setOnClickListener(v ->
                elegirFoto.launch(new PickVisualMediaRequest.Builder()
                        .setMediaType(ActivityResultContracts.PickVisualMedia.ImageOnly.INSTANCE)
                        .build()));

        binding.btnGrabarVideo.setOnClickListener(v -> iniciarCamara(() -> {
            try {
                videoPendiente = Archivos.crearTemporalVideo(this);
                grabarVideo.launch(Archivos.uriParaArchivo(this, videoPendiente));
            } catch (IOException error) {
                Toast.makeText(this, error.getMessage(), Toast.LENGTH_LONG).show();
            }
        }));

        binding.btnElegirVideo.setOnClickListener(v ->
                elegirVideo.launch(new String[]{"video/*"}));

        binding.btnGuardar.setOnClickListener(v -> guardar());

        cargarEspecies();
    }

    @Override
    protected void onSaveInstanceState(Bundle estado) {
        estado.putInt("mascotaId", mascotaId);
        estado.putString("fotoPendiente", rutaDe(fotoPendiente));
        estado.putString("videoPendiente", rutaDe(videoPendiente));
        estado.putString("archivoFoto", rutaDe(archivoFoto));
        estado.putString("archivoVideo", rutaDe(archivoVideo));
        super.onSaveInstanceState(estado);
    }

    private static String rutaDe(File archivo) {
        return archivo == null ? null : archivo.getAbsolutePath();
    }

    private static File recuperarArchivo(Bundle estado, String clave) {
        String ruta = estado.getString(clave);
        return ruta == null ? null : new File(ruta);
    }

    @Override
    protected void onDestroy() {
        if (reproductor != null) {
            reproductor.release();
            reproductor = null;
        }
        tareas.shutdownNow();
        if (isFinishing()) {
            Archivos.limpiarTemporales(this);
        }
        super.onDestroy();
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == android.R.id.home) {
            finish();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    private void registrarResultados() {
        permisoCamara = registerForActivityResult(
                new ActivityResultContracts.RequestPermission(), concedido -> {
                    if (concedido && accionCamaraPendiente != null) {
                        accionCamaraPendiente.run();
                    } else if (!concedido) {
                        Toast.makeText(this, R.string.permiso_camera_denegado,
                                Toast.LENGTH_LONG).show();
                    }
                    accionCamaraPendiente = null;
                });

        tomarFoto = registerForActivityResult(new ActivityResultContracts.TakePicture(), exito -> {
            if (exito && fotoPendiente != null) {
                mostrarFoto(fotoPendiente);
            }
            fotoPendiente = null;
        });

        grabarVideo = registerForActivityResult(new ActivityResultContracts.CaptureVideo(), exito -> {
            if (exito && videoPendiente != null) {
                archivoVideo = videoPendiente;
                mostrarVideo(archivoVideo);
            }
            videoPendiente = null;
        });

        elegirFoto = registerForActivityResult(new ActivityResultContracts.PickVisualMedia(), uri -> {
            if (uri != null) {
                prepararArchivo(uri, false);
            }
        });

        elegirVideo = registerForActivityResult(new ActivityResultContracts.OpenDocument(), uri -> {
            if (uri != null) {
                prepararArchivo(uri, true);
            }
        });
    }

    private void iniciarCamara(Runnable accion) {
        if (Permisos.tienePermisoCamara(this)) {
            accion.run();
        } else {
            accionCamaraPendiente = accion;
            Permisos.solicitarCamara(permisoCamara);
        }
    }

    private void prepararArchivo(Uri uri, boolean video) {
        binding.btnGuardar.setEnabled(false);
        Toast.makeText(this, R.string.archivo_preparando, Toast.LENGTH_SHORT).show();
        tareas.execute(() -> {
            try {
                File destino = video
                        ? Archivos.crearTemporalVideo(this)
                        : Archivos.crearTemporalImagen(this);
                Archivos.copiarUriAArchivo(this, uri, destino);
                principal.post(() -> {
                    if (video) {
                        archivoVideo = destino;
                        mostrarVideo(destino);
                    } else {
                        mostrarFoto(destino);
                    }
                    binding.btnGuardar.setEnabled(true);
                    Toast.makeText(this, R.string.archivo_listo, Toast.LENGTH_SHORT).show();
                });
            } catch (Exception error) {
                principal.post(() -> {
                    binding.btnGuardar.setEnabled(true);
                    Toast.makeText(this, error.getMessage(), Toast.LENGTH_LONG).show();
                });
            }
        });
    }

    private void mostrarFoto(File archivo) {
        archivoFoto = archivo;
        Glide.with(binding.previewImagen).load(archivo)
                .placeholder(R.drawable.ic_pet_placeholder)
                .into(binding.previewImagen);
    }

    private void mostrarVideo(File archivo) {
        if (reproductor != null) {
            reproductor.release();
        }
        reproductor = new ExoPlayer.Builder(this).build();
        binding.previewVideo.setPlayer(reproductor);
        reproductor.setMediaItem(MediaItem.fromUri(Uri.fromFile(archivo)));
        reproductor.setPlayWhenReady(false);
        reproductor.prepare();
    }

    private void cargarEspecies() {
        controlador.listarEspecies(new Callback<List<Especie>>() {
            @Override
            public void onSuccess(List<Especie> datos) {
                especies = datos == null ? new ArrayList<>() : datos;
                List<String> nombres = new ArrayList<>();
                for (Especie especie : especies) {
                    nombres.add(especie.getNombre());
                }
                actualizarSpinnerEspecies(nombres);
                if (mascotaId != 0) {
                    cargarMascota();
                } else {
                    cargandoDatos = false;
                }
            }

            @Override
            public void onError(String mensaje) {
                actualizarSpinnerEspecies(new ArrayList<>());
                if (mascotaId != 0) {
                    cargarMascota();
                } else {
                    cargandoDatos = false;
                }
            }
        });
    }

    private void actualizarSpinnerEspecies(List<String> nombres) {
        ArrayAdapter<String> adaptador = new ArrayAdapter<>(
                this, android.R.layout.simple_spinner_item, nombres);
        adaptador.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        binding.spinnerEspecie.setAdapter(adaptador);
    }

    private void cargarMascota() {
        controlador.obtener(mascotaId, new Callback<MascotaResponse>() {
            @Override
            public void onSuccess(MascotaResponse datos) {
                binding.editNombre.setText(datos.getNombre());
                binding.editRaza.setText(datos.getRaza());
                binding.editEdad.setText(String.valueOf(datos.getEdadMeses()));
                binding.editHistoria.setText(datos.getHistoria());
                binding.checkVacunada.setChecked(datos.isVacunada());
                binding.checkEsterilizada.setChecked(datos.isEsterilizada());
                seleccionarSexo(datos.getSexo());
                seleccionarTamano(datos.getTamano());
                seleccionarEspecie(datos.getEspecieId());
                cargandoDatos = false;
            }

            @Override
            public void onError(String mensaje) {
                cargandoDatos = false;
                Toast.makeText(FormularioActivity.this, mensaje, Toast.LENGTH_LONG).show();
            }
        });
    }

    private void seleccionarEspecie(int id) {
        for (int i = 0; i < especies.size(); i++) {
            if (especies.get(i).getId() == id) {
                binding.spinnerEspecie.setSelection(i);
                return;
            }
        }
    }

    private void seleccionarSexo(String sexo) {
        if (sexo == null) {
            return;
        }
        for (int i = 0; i < binding.spinnerSexo.getCount(); i++) {
            if (binding.spinnerSexo.getItemAtPosition(i).toString().equalsIgnoreCase(sexo)) {
                binding.spinnerSexo.setSelection(i);
                return;
            }
        }
    }

    private void seleccionarTamano(String tamano) {
        if (tamano == null) {
            return;
        }
        for (int i = 0; i < binding.spinnerTamano.getCount(); i++) {
            if (binding.spinnerTamano.getItemAtPosition(i).toString().equalsIgnoreCase(tamano)) {
                binding.spinnerTamano.setSelection(i);
                return;
            }
        }
    }

    private MascotaRequest validar() {
        String nombre = binding.editNombre.getText().toString().trim();
        if (nombre.isEmpty()) {
            binding.editNombre.requestFocus();
            binding.editNombre.setError(getString(R.string.validacion_nombre));
            return null;
        }
        if (especies.isEmpty() || binding.spinnerEspecie.getSelectedItemPosition() < 0) {
            Toast.makeText(this, R.string.validacion_especie, Toast.LENGTH_SHORT).show();
            return null;
        }
        int edad;
        try {
            edad = Integer.parseInt(binding.editEdad.getText().toString().trim());
        } catch (NumberFormatException error) {
            edad = -1;
        }
        if (edad < 0) {
            Toast.makeText(this, R.string.validacion_edad, Toast.LENGTH_SHORT).show();
            return null;
        }
        String historia = binding.editHistoria.getText().toString().trim();
        if (historia.isEmpty()) {
            Toast.makeText(this, R.string.validacion_historia, Toast.LENGTH_SHORT).show();
            return null;
        }

        return new MascotaRequest(
                nombre,
                especies.get(binding.spinnerEspecie.getSelectedItemPosition()).getId(),
                binding.editRaza.getText().toString().trim(),
                edad,
                binding.spinnerSexo.getSelectedItem().toString(),
                binding.spinnerTamano.getSelectedItem().toString(),
                binding.checkVacunada.isChecked(),
                binding.checkEsterilizada.isChecked(),
                historia
        );
    }

    private void guardar() {
        if (cargandoDatos) {
            return;
        }
        MascotaRequest solicitud = validar();
        if (solicitud == null) {
            return;
        }

        binding.btnGuardar.setEnabled(false);
        binding.progressGuardar.setIndeterminate(true);
        binding.progressGuardar.setProgress(0);
        binding.progressGuardar.setVisibility(View.VISIBLE);
        binding.textProgreso.setText(R.string.guardando);
        binding.textProgreso.setVisibility(View.VISIBLE);

        if (mascotaId == 0) {
            controlador.crear(solicitud, new Callback<MascotaResponse>() {
                @Override
                public void onSuccess(MascotaResponse datos) {
                    mascotaId = datos.getId();
                    binding.toolbar.setTitle(R.string.formulario_editar);
                    subirMultimedia(mascotaId, FormularioActivity.this::finish);
                }

                @Override
                public void onError(String mensaje) {
                    mostrarError(mensaje);
                }
            });
        } else {
            controlador.actualizar(mascotaId, solicitud, new Callback<MascotaResponse>() {
                @Override
                public void onSuccess(MascotaResponse datos) {
                    // No se reenvían archivos si el usuario no los cambió.
                    subirMultimedia(mascotaId, () -> {
                        setResult(RESULT_OK);
                        finish();
                    });
                }

                @Override
                public void onError(String mensaje) {
                    mostrarError(mensaje);
                }
            });
        }
    }

    private void subirMultimedia(int id, Runnable alFinalizar) {
        if (archivoFoto == null && archivoVideo == null) {
            alFinalizar.run();
            return;
        }
        if (archivoFoto != null) {
            File foto = archivoFoto;
            binding.textProgreso.setText(R.string.subiendo_foto);
            tareas.execute(() -> {
                try {
                    String base64 = ImagenBase64.codificar(foto);
                    principal.post(() -> {
                        if (isFinishing() || isDestroyed()) {
                            return;
                        }
                        controlador.subirImagenBase64(id, base64, new Callback<MascotaResponse>() {
                            @Override
                            public void onSuccess(MascotaResponse datos) {
                                archivoFoto = null;
                                subirVideo(id, alFinalizar);
                            }

                            @Override
                            public void onError(String mensaje) {
                                mostrarError(mensaje);
                            }
                        });
                    });
                } catch (IOException error) {
                    principal.post(() -> mostrarError(getString(R.string.error_preparar_foto)));
                }
            });
        } else {
            subirVideo(id, alFinalizar);
        }
    }

    private void subirVideo(int id, Runnable alFinalizar) {
        if (archivoVideo == null) {
            alFinalizar.run();
            return;
        }
        binding.progressGuardar.setIndeterminate(false);
        binding.progressGuardar.setProgress(0);
        binding.textProgreso.setText(getString(R.string.progreso_subida, 0));
        controlador.subirVideo(id, archivoVideo,
                porcentaje -> {
                    binding.progressGuardar.setProgress(porcentaje);
                    binding.textProgreso.setText(getString(R.string.progreso_subida, porcentaje));
                },
                new Callback<MascotaResponse>() {
                    @Override
                    public void onSuccess(MascotaResponse datos) {
                        alFinalizar.run();
                    }

                    @Override
                    public void onError(String mensaje) {
                        mostrarError(mensaje);
                    }
                });
    }

    private void mostrarError(String mensaje) {
        binding.progressGuardar.setVisibility(View.GONE);
        binding.textProgreso.setVisibility(View.GONE);
        binding.btnGuardar.setEnabled(true);
        Toast.makeText(this, mensaje, Toast.LENGTH_LONG).show();
    }
}
