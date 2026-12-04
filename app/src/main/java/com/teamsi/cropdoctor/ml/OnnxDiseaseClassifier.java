package com.teamsi.cropdoctor.ml;

import ai.onnxruntime.OnnxTensor;
import ai.onnxruntime.OrtEnvironment;
import ai.onnxruntime.OrtException;
import ai.onnxruntime.OrtSession;
import android.content.Context;
import android.graphics.Bitmap;
import com.teamsi.cropdoctor.model.Diagnosis;
import com.teamsi.cropdoctor.util.ImagePreprocessor;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.FloatBuffer;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.json.JSONArray;
import org.json.JSONException;

public class OnnxDiseaseClassifier extends BaseClassifier {
    // Dagdagan ang numerong ito kapag pinalitan ang model.onnx sa assets
    private static final int MODEL_VERSION = 2;
    private static final String MODEL_ASSET = "model.onnx";
    private static final String LABELS_ASSET = "classes.json";

    private final OrtEnvironment env;
    private final OrtSession session;

    public OnnxDiseaseClassifier(Context ctx) throws IOException, OrtException {
        super(loadLabels(ctx));
        File modelFile = ensureModelFile(ctx);
        env = OrtEnvironment.getEnvironment();
        session = env.createSession(modelFile.getAbsolutePath(), new OrtSession.SessionOptions());
    }

    @Override
    protected float[] predict(Bitmap image) {
        float[] input = ImagePreprocessor.toNchw(image);
        long[] shape = {1, 3, ImagePreprocessor.SIZE, ImagePreprocessor.SIZE};
        try (OnnxTensor tensor = OnnxTensor.createTensor(env, FloatBuffer.wrap(input), shape);
             OrtSession.Result result = session.run(Collections.singletonMap("image", tensor))) {
            float[][] logits = (float[][]) result.get(0).getValue();
            if (logits[0].length != labels.size()) {
                throw new IllegalStateException("Model output does not match classes.json");
            }
            return softmax(logits[0]);
        } catch (OrtException e) {
            throw new RuntimeException(e);
        }
    }

    /** Crop muna: pinagsasama ang probabilities ng bawat crop, saka pipiliin ang disease sa loob nito. */
    @Override
    protected List<Diagnosis> rank(float[] p, int topK) {
        Map<String, Float> totals = new HashMap<>();
        for (int i = 0; i < labels.size(); i++) {
            String crop = cropOf(labels.get(i));
            Float old = totals.get(crop);
            totals.put(crop, (old == null ? 0f : old) + p[i]);
        }

        String bestCrop = null;
        float bestTotal = -1f;
        for (Map.Entry<String, Float> e : totals.entrySet()) {
            if (e.getValue() > bestTotal) {
                bestTotal = e.getValue();
                bestCrop = e.getKey();
            }
        }

        List<Integer> idx = new ArrayList<>();
        for (int i = 0; i < labels.size(); i++) {
            if (cropOf(labels.get(i)).equals(bestCrop)) idx.add(i);
        }
        idx.sort((a, b) -> Float.compare(p[b], p[a]));

        List<Diagnosis> out = new ArrayList<>();
        for (int k = 0; k < Math.min(topK, idx.size()); k++) {
            int i = idx.get(k);
            out.add(new Diagnosis(labels.get(i), p[i], bestTotal));
        }
        return out;
    }

    @Override
    public void close() {
        try {
            session.close();
        } catch (OrtException ignored) {
        }
    }

    private static String cropOf(String label) {
        return label.split("_{2,3}", 2)[0];
    }

    private static float[] softmax(float[] z) {
        float max = z[0];
        for (float v : z) if (v > max) max = v;
        float sum = 0f;
        float[] e = new float[z.length];
        for (int i = 0; i < z.length; i++) {
            e[i] = (float) Math.exp(z[i] - max);
            sum += e[i];
        }
        for (int i = 0; i < e.length; i++) e[i] /= sum;
        return e;
    }

    private static List<String> loadLabels(Context ctx) throws IOException {
        try (InputStream in = ctx.getAssets().open(LABELS_ASSET)) {
            ByteArrayBuffer buf = new ByteArrayBuffer();
            byte[] chunk = new byte[4096];
            int n;
            while ((n = in.read(chunk)) != -1) buf.write(chunk, n);
            JSONArray arr = new JSONArray(new String(buf.toByteArray(), "UTF-8"));
            List<String> list = new ArrayList<>();
            for (int i = 0; i < arr.length(); i++) list.add(arr.getString(i));
            return list;
        } catch (JSONException e) {
            throw new IOException("Bad classes.json", e);
        }
    }

    private static File ensureModelFile(Context ctx) throws IOException {
        File out = new File(ctx.getFilesDir(), "model_v" + MODEL_VERSION + ".onnx");
        if (out.exists() && out.length() > 0) return out;
        new File(ctx.getFilesDir(), "model_v1.onnx").delete(); // lumang model

        File tmp = new File(ctx.getFilesDir(), "model_v" + MODEL_VERSION + ".tmp");
        try (InputStream in = ctx.getAssets().open(MODEL_ASSET);
             FileOutputStream os = new FileOutputStream(tmp)) {
            byte[] buf = new byte[1 << 16];
            int n;
            while ((n = in.read(buf)) != -1) os.write(buf, 0, n);
        }
        if (!tmp.renameTo(out)) throw new IOException("Could not save model file");
        return out;
    }

    /** Maliit na helper para sa pagbasa ng classes.json. */
    private static final class ByteArrayBuffer {
        private final java.io.ByteArrayOutputStream bos = new java.io.ByteArrayOutputStream();
        void write(byte[] b, int len) { bos.write(b, 0, len); }
        byte[] toByteArray() { return bos.toByteArray(); }
    }
}