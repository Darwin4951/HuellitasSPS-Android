package com.example.mascotasandroid.util;

import com.example.mascotasandroid.controller.ProgressCallback;

import java.io.IOException;

import okhttp3.MediaType;
import okhttp3.RequestBody;
import okio.Buffer;
import okio.BufferedSink;
import okio.ForwardingSink;
import okio.Okio;
import okio.Sink;

public class ProgressRequestBody extends RequestBody {

    private final RequestBody delegado;
    private final ProgressCallback progreso;

    public ProgressRequestBody(RequestBody delegado, ProgressCallback progreso) {
        this.delegado = delegado;
        this.progreso = progreso;
    }

    @Override
    public MediaType contentType() {
        return delegado.contentType();
    }

    @Override
    public long contentLength() throws IOException {
        return delegado.contentLength();
    }

    @Override
    public void writeTo(BufferedSink sink) throws IOException {
        long total = contentLength();
        Sink contador = new SinkContador(sink, total);
        BufferedSink buffer = Okio.buffer(contador);
        delegado.writeTo(buffer);
        buffer.flush();
    }

    private class SinkContador extends ForwardingSink {
        private final long total;
        private long escritos;

        SinkContador(Sink delegado, long total) {
            super(delegado);
            this.total = total;
        }

        @Override
        public void write(Buffer source, long byteCount) throws IOException {
            super.write(source, byteCount);
            escritos += byteCount;
            if (total > 0) {
                int porcentaje = (int) Math.min(100, escritos * 100 / total);
                progreso.onProgress(porcentaje);
            }
        }
    }
}
