package com.example.mascotasandroid.ui;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.speech.tts.TextToSpeech;
import android.view.MenuItem;
import android.view.View;
import android.widget.SeekBar;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.media3.common.MediaItem;
import androidx.media3.exoplayer.ExoPlayer;

import com.bumptech.glide.Glide;
import com.example.mascotasandroid.R;
import com.example.mascotasandroid.controller.Callback;
import com.example.mascotasandroid.controller.MascotaController;
import com.example.mascotasandroid.databinding.ActivityDetalleBinding;
import com.example.mascotasandroid.model.MascotaResponse;
import com.example.mascotasandroid.util.Edad;
import com.example.mascotasandroid.util.TextoVoz;

import java.util.Locale;

public class DetalleActivity extends AppCompatActivity {

    private static final String PREFS = "huellitas_prefs";
    private static final String CLAVE_LECTURA_AUTO = "leer_auto";
    private static final String CLAVE_VELOCIDAD_VOZ = "velocidad_voz";

    private ActivityDetalleBinding binding;
    private MascotaController controlador;
    private MascotaResponse mascota;
    private int mascotaId;

    private TextToSpeech voz;
    private boolean vozLista;
    private boolean vozInicializando = true;
    private boolean vozEnPausa;
    private boolean leerAlAbrirPendiente;
    private float velocidadVoz = 1f;
    private ExoPlayer reproductor;
    private final ActivityResultLauncher<Intent> editarMascota = registerForActivityResult(
            new ActivityResultContracts.StartActivityForResult(), resultado -> {
                if (resultado.getResultCode() == RESULT_OK) {
                    cargarMascota(false);
                }
            });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityDetalleBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        setSupportActionBar(binding.toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        mascotaId = getIntent().getIntExtra("mascotaId", 0);
        controlador = new MascotaController(this);

        SharedPreferences preferencias = getSharedPreferences(PREFS, MODE_PRIVATE);
        binding.switchLeerAuto.setChecked(preferencias.getBoolean(CLAVE_LECTURA_AUTO, false));
        binding.switchLeerAuto.setOnCheckedChangeListener((button, activado) ->
                preferencias.edit().putBoolean(CLAVE_LECTURA_AUTO, activado).apply());
        binding.sliderVelocidadVoz.setProgress(preferencias.getInt(CLAVE_VELOCIDAD_VOZ, 5));
        actualizarVelocidad(binding.sliderVelocidadVoz.getProgress());
        binding.sliderVelocidadVoz.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar barra, int valor, boolean usuario) {
                actualizarVelocidad(valor);
            }

            @Override
            public void onStartTrackingTouch(SeekBar barra) {}

            @Override
            public void onStopTrackingTouch(SeekBar barra) {
                preferencias.edit().putInt(CLAVE_VELOCIDAD_VOZ, barra.getProgress()).apply();
            }
        });

        binding.btnEscuchar.setOnClickListener(v -> hablarFicha());
        binding.btnPausar.setOnClickListener(v -> pausarContinuar());
        binding.btnDetener.setOnClickListener(v -> detener());
        binding.btnReservar.setOnClickListener(v -> cambiarEstado("Reservada"));
        binding.btnAdoptada.setOnClickListener(v -> cambiarEstado("Adoptada"));
        binding.btnEditar.setOnClickListener(v -> {
            Intent intento = new Intent(this, FormularioActivity.class);
            intento.putExtra("mascotaId", mascotaId);
            editarMascota.launch(intento);
        });
        binding.btnEliminar.setOnClickListener(v -> confirmarEliminacion());

        iniciarVoz();
        cargarMascota(true);
    }

    @Override
    protected void onDestroy() {
        if (voz != null) {
            voz.shutdown();
        }
        if (reproductor != null) {
            reproductor.release();
            reproductor = null;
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

    private void actualizarVelocidad(int valor) {
        velocidadVoz = (5 + valor) / 10f;
        binding.textVelocidadVoz.setText(getString(R.string.velocidad_voz, velocidadVoz));
        if (vozLista) {
            voz.setSpeechRate(velocidadVoz);
        }
    }

    private void iniciarVoz() {
        voz = new TextToSpeech(this, estado -> binding.getRoot().post(() -> {
            if (isDestroyed() || isFinishing()) {
                return;
            }
            vozInicializando = false;
            if (estado != TextToSpeech.SUCCESS) {
                if (leerAlAbrirPendiente) {
                    hablarFicha();
                }
                return;
            }
            int resultado = voz.setLanguage(new Locale("es", "HN"));
            if (resultado == TextToSpeech.LANG_NOT_SUPPORTED
                    || resultado == TextToSpeech.LANG_MISSING_DATA) {
                resultado = voz.setLanguage(Locale.forLanguageTag("es-ES"));
            }
            if (resultado == TextToSpeech.LANG_NOT_SUPPORTED
                    || resultado == TextToSpeech.LANG_MISSING_DATA) {
                resultado = voz.setLanguage(Locale.forLanguageTag("es"));
            }
            vozLista = (resultado != TextToSpeech.LANG_NOT_SUPPORTED
                    && resultado != TextToSpeech.LANG_MISSING_DATA);
            if (vozLista) {
                voz.setSpeechRate(velocidadVoz);
            }
            if (leerAlAbrirPendiente) {
                hablarFicha();
            }
        }));
    }

    private void cargarMascota(boolean lecturaAlAbrir) {
        binding.progressDetalle.setVisibility(View.VISIBLE);
        controlador.obtener(mascotaId, new Callback<MascotaResponse>() {
            @Override
            public void onSuccess(MascotaResponse datos) {
                binding.progressDetalle.setVisibility(View.GONE);
                mascota = datos;
                mostrarDatos();
                if (leerAlAbrirPendiente || (lecturaAlAbrir && binding.switchLeerAuto.isChecked())) {
                    hablarFicha();
                }
            }

            @Override
            public void onError(String mensaje) {
                binding.progressDetalle.setVisibility(View.GONE);
                Toast.makeText(DetalleActivity.this, mensaje, Toast.LENGTH_LONG).show();
            }
        });
    }

    private void mostrarDatos() {
        binding.textNombre.setText(mascota.getNombre());
        binding.textEstado.setText(mascota.getEstado() == null ? "" : mascota.getEstado());
        binding.textDatos.setText(getString(R.string.texto_datos,
                valor(mascota.getEspecieNombre()),
                valor(mascota.getRaza()),
                Edad.formatear(this, mascota.getEdadMeses()),
                valor(mascota.getSexo()),
                valor(mascota.getTamano()),
                valor(mascota.getEstado())));
        binding.textVacunada.setText(mascota.isVacunada()
                ? R.string.vacunada_si : R.string.vacunada_no);
        binding.textEsterilizada.setText(mascota.isEsterilizada()
                ? R.string.esterilizada_si : R.string.esterilizada_no);
        binding.textHistoria.setText(valor(mascota.getHistoria()));

        Glide.with(binding.imageFoto)
                .load(mascota.getFotoUrl())
                .placeholder(R.drawable.ic_pet_placeholder)
                .error(R.drawable.ic_pet_placeholder)
                .into(binding.imageFoto);

        if (reproductor != null) {
            binding.playerVideo.setPlayer(null);
            reproductor.release();
            reproductor = null;
        }
        if (mascota.getVideoUrl() != null && !mascota.getVideoUrl().trim().isEmpty()) {
            binding.playerVideo.setVisibility(View.VISIBLE);
            reproductor = new ExoPlayer.Builder(this).build();
            binding.playerVideo.setPlayer(reproductor);
            reproductor.setMediaItem(MediaItem.fromUri(mascota.getVideoUrl()));
            reproductor.setPlayWhenReady(false);
            reproductor.prepare();
        } else {
            binding.playerVideo.setVisibility(View.GONE);
        }
    }

    private String valor(String texto) {
        return texto == null || texto.trim().isEmpty() ? "-" : texto;
    }

    private void hablarFicha() {
        if (vozInicializando) {
            leerAlAbrirPendiente = true;
            Toast.makeText(this, R.string.voz_preparando, Toast.LENGTH_SHORT).show();
            return;
        }
        if (!vozLista) {
            leerAlAbrirPendiente = false;
            Toast.makeText(this, R.string.voz_espanola_no_disponible, Toast.LENGTH_LONG).show();
            return;
        }
        if (mascota == null) {
            leerAlAbrirPendiente = true;
            return;
        }
        leerAlAbrirPendiente = false;
        voz.setSpeechRate(velocidadVoz);
        if (voz.speak(TextoVoz.construirFicha(this, mascota),
                TextToSpeech.QUEUE_FLUSH, null, "ficha_" + mascotaId) == TextToSpeech.ERROR) {
            Toast.makeText(this, R.string.voz_espanola_no_disponible, Toast.LENGTH_LONG).show();
        }
    }

    private void pausarContinuar() {
        if (voz != null && voz.isSpeaking()) {
            voz.stop();
            vozEnPausa = true;
            binding.btnPausar.setText(R.string.btn_continuar);
            return;
        }
        if (vozEnPausa) {
            vozEnPausa = false;
            binding.btnPausar.setText(R.string.btn_pausar);
            hablarFicha();
            return;
        }
        if (reproductor != null && reproductor.getMediaItemCount() > 0) {
            if (reproductor.isPlaying()) {
                reproductor.pause();
                binding.btnPausar.setText(R.string.btn_continuar);
            } else {
                reproductor.play();
                binding.btnPausar.setText(R.string.btn_pausar);
            }
        }
    }

    private void detener() {
        if (reproductor != null) {
            reproductor.stop();
            binding.btnPausar.setText(R.string.btn_pausar);
        }
        if (voz != null) {
            voz.stop();
        }
        vozEnPausa = false;
        binding.btnPausar.setText(R.string.btn_pausar);
    }

    private void cambiarEstado(String estado) {
        controlador.cambiarEstado(mascotaId, estado, new Callback<MascotaResponse>() {
            @Override
            public void onSuccess(MascotaResponse datos) {
                mascota = datos;
                binding.textEstado.setText(mascota.getEstado() == null ? "" : mascota.getEstado());
                Toast.makeText(DetalleActivity.this, R.string.estado_actualizado, Toast.LENGTH_SHORT).show();
            }

            @Override
            public void onError(String mensaje) {
                Toast.makeText(DetalleActivity.this, mensaje, Toast.LENGTH_LONG).show();
            }
        });
    }

    private void confirmarEliminacion() {
        new AlertDialog.Builder(this)
                .setTitle(R.string.confirmar_eliminar_titulo)
                .setMessage(R.string.confirmar_eliminar_mensaje)
                .setNegativeButton(R.string.confirmar_no, null)
                .setPositiveButton(R.string.confirmar_si, (dialog, cual) -> {
                    controlador.eliminar(mascotaId, new Callback<Void>() {
                        @Override
                        public void onSuccess(Void datos) {
                            Toast.makeText(DetalleActivity.this, R.string.mascota_eliminada,
                                    Toast.LENGTH_SHORT).show();
                            finish();
                        }

                        @Override
                        public void onError(String mensaje) {
                            Toast.makeText(DetalleActivity.this, mensaje, Toast.LENGTH_LONG).show();
                        }
                    });
                })
                .show();
    }
}
