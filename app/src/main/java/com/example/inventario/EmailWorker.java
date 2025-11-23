package com.example.inventario;

import android.content.Context;
import androidx.annotation.NonNull;
import androidx.work.Worker;
import androidx.work.WorkerParameters;
public class EmailWorker extends Worker{

    public EmailWorker(@NonNull Context context, @NonNull WorkerParameters params) {
        super(context, params);
    }

    @NonNull
    @Override
    public Result doWork() {
        Context context = getApplicationContext();
        EmailReceiver.revisarRespuestas(context); // 📨 revisa los correos
        return Result.success();
    }
}
