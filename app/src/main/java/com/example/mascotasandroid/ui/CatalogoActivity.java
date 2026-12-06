package com.example.mascotasandroid.ui;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.mascotasandroid.R;
import com.example.mascotasandroid.controller.Callback;
import com.example.mascotasandroid.controller.MascotaController;
import com.example.mascotasandroid.databinding.ActivityCatalogoBinding;
import com.example.mascotasandroid.model.Especie;
import com.example.mascotasandroid.model.MascotaResponse;
import com.example.mascotasandroid.model.PagedResponse;
import com.example.mascotasandroid.ui.adapter.MascotaAdapter;

import java.util.ArrayList;
import java.util.List;

public class CatalogoActivity extends AppCompatActivity {

    private static final int TAMANIO_PAGINA = 20;
    private static final int RETARDO_BUSQUEDA_MS = 400;

    private ActivityCatalogoBinding binding;
    private MascotaController controlador;
    private MascotaAdapter adaptador;
    private List<Especie> especies = new ArrayList<>();
    private List<MascotaResponse> mascotas = new ArrayList<>();
    private final Handler principal = new Handler(Looper.getMainLooper());

    private int pagina = 1;
    private int totalPaginas = 1;
    private boolean cargando;
    private boolean primeraVez = true;
    private boolean inicializandoFiltros = true;
    private Runnable busquedaPendiente;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityCatalogoBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        setSupportActionBar(binding.toolbar);

        controlador = new MascotaController(this);

        adaptador = new MascotaAdapter(mascota -> {
            Intent intento = new Intent(this, DetalleActivity.class);
            intento.putExtra("mascotaId", mascota.getId());
            startActivity(intento);
        });

        GridLayoutManager disposicion = new GridLayoutManager(this, 2);
        binding.recycler.setLayoutManager(disposicion);
        binding.recycler.setAdapter(adaptador);
        binding.recycler.addOnScrollListener(new RecyclerView.OnScrollListener() {
            @Override
            public void onScrollStateChanged(RecyclerView recyclerView, int nuevoEstado) {
                if (nuevoEstado != RecyclerView.SCROLL_STATE_IDLE || cargando) {
                    return;
                }
                if (pagina < totalPaginas
                        && disposicion.findLastVisibleItemPosition() >= adaptador.getItemCount() - 2) {
                    cargar(pagina + 1, false);
                }
            }
        });

        configurarFiltros();
        configurarBuscador();

        binding.fabAgregar.setOnClickListener(v ->
                startActivity(new Intent(this, FormularioActivity.class)));
        binding.btnReintentar.setOnClickListener(v -> cargar(1, true));
        binding.btnReintentarVacio.setOnClickListener(v -> cargar(1, true));
        binding.refresh.setOnRefreshListener(() -> cargar(1, true));

        inicializandoFiltros = false;
        cargarEspecies();
        cargar(1, true);
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (primeraVez) {
            primeraVez = false;
        } else {
            cargar(1, true);
        }
    }

    private void configurarFiltros() {
        ArrayAdapter<String> adaptadorEspecies = new ArrayAdapter<>(
                this, android.R.layout.simple_spinner_item,
                new String[]{getString(R.string.opcion_todas)});
        adaptadorEspecies.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        binding.spinnerEspecie.setAdapter(adaptadorEspecies);

        binding.spinnerTamano.setAdapter(crearAdaptador(R.array.tamanes));
        binding.spinnerEstado.setAdapter(crearAdaptador(R.array.estados));

        AdapterView.OnItemSelectedListener listener = new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                if (!inicializandoFiltros) {
                    cargar(1, true);
                }
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
            }
        };
        binding.spinnerEspecie.setOnItemSelectedListener(listener);
        binding.spinnerTamano.setOnItemSelectedListener(listener);
        binding.spinnerEstado.setOnItemSelectedListener(listener);
    }

    private ArrayAdapter<CharSequence> crearAdaptador(int recurso) {
        ArrayAdapter<CharSequence> adaptadorFiltro = ArrayAdapter.createFromResource(
                this, recurso, android.R.layout.simple_spinner_item);
        adaptadorFiltro.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        return adaptadorFiltro;
    }

    private void configurarBuscador() {
        binding.editBuscar.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
            }

            @Override
            public void afterTextChanged(Editable s) {
                principal.removeCallbacks(busquedaPendiente);
                busquedaPendiente = () -> cargar(1, true);
                principal.postDelayed(busquedaPendiente, RETARDO_BUSQUEDA_MS);
            }
        });
    }

    private void cargarEspecies() {
        controlador.listarEspecies(new Callback<List<Especie>>() {
            @Override
            public void onSuccess(List<Especie> datos) {
                especies = datos == null ? new ArrayList<>() : datos;
                List<String> nombres = new ArrayList<>();
                nombres.add(getString(R.string.opcion_todas));
                for (Especie especie : especies) {
                    nombres.add(especie.getNombre());
                }
                ArrayAdapter<String> adaptadorEspecies = new ArrayAdapter<>(
                        CatalogoActivity.this, android.R.layout.simple_spinner_item, nombres);
                adaptadorEspecies.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
                binding.spinnerEspecie.setAdapter(adaptadorEspecies);
            }

            @Override
            public void onError(String mensaje) {
                // El catálogo sigue funcionando sin el filtro de especies.
            }
        });
    }

    private void cargar(int paginaSolicitada, boolean reemplazar) {
        if (cargando) {
            return;
        }
        cargando = true;
        binding.progressCargando.setVisibility(View.VISIBLE);
        binding.estadoError.setVisibility(View.GONE);
        binding.estadoVacio.setVisibility(View.GONE);

        Integer especieId = null;
        int posicionEspecie = binding.spinnerEspecie.getSelectedItemPosition();
        if (!especies.isEmpty() && posicionEspecie > 0 && posicionEspecie <= especies.size()) {
            especieId = especies.get(posicionEspecie - 1).getId();
        }

        String tamano = binding.spinnerTamano.getSelectedItemPosition() == 0
                ? null : binding.spinnerTamano.getSelectedItem().toString();
        int posicionEstado = binding.spinnerEstado.getSelectedItemPosition();
        String estado;
        if (posicionEstado == 0) {
            estado = null;
        } else if (posicionEstado == 1) {
            estado = "";
        } else {
            estado = binding.spinnerEstado.getSelectedItem().toString();
        }

        controlador.listar(
                binding.editBuscar.getText().toString(),
                paginaSolicitada,
                TAMANIO_PAGINA,
                especieId,
                tamano,
                estado,
                new Callback<PagedResponse<MascotaResponse>>() {
                    @Override
                    public void onSuccess(PagedResponse<MascotaResponse> datos) {
                        cargando = false;
                        binding.progressCargando.setVisibility(View.GONE);
                        binding.refresh.setRefreshing(false);

                        List<MascotaResponse> items = datos == null ? null : datos.getItems();
                        if (reemplazar) {
                            mascotas = new ArrayList<>();
                            adaptador.reemplazar(items);
                        } else {
                            if (items == null) {
                                items = new ArrayList<>();
                            }
                            mascotas.addAll(items);
                            adaptador.agregar(items);
                        }
                        if (datos != null) {
                            pagina = datos.getPage();
                            totalPaginas = Math.max(1, datos.getTotalPages());
                        }
                        if (adaptador.getCantidad() == 0) {
                            binding.estadoVacio.setVisibility(View.VISIBLE);
                        }
                    }

                    @Override
                    public void onError(String mensaje) {
                        cargando = false;
                        binding.progressCargando.setVisibility(View.GONE);
                        binding.refresh.setRefreshing(false);
                        if (reemplazar) {
                            mascotas = new ArrayList<>();
                            adaptador.limpiar();
                            binding.textError.setText(mensaje);
                            binding.estadoError.setVisibility(View.VISIBLE);
                        } else {
                            Toast.makeText(CatalogoActivity.this, mensaje, Toast.LENGTH_LONG).show();
                        }
                    }
                });
    }
}
