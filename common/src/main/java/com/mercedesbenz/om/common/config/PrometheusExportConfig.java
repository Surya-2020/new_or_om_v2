package com.mercedesbenz.om.common.config;

import io.micrometer.core.instrument.binder.jvm.ClassLoaderMetrics;
import io.micrometer.core.instrument.binder.jvm.JvmGcMetrics;
import io.micrometer.core.instrument.binder.jvm.JvmHeapPressureMetrics;
import io.micrometer.core.instrument.binder.jvm.JvmInfoMetrics;
import io.micrometer.core.instrument.binder.jvm.JvmMemoryMetrics;
import io.micrometer.core.instrument.binder.jvm.JvmThreadMetrics;
import io.micrometer.core.instrument.binder.system.ProcessorMetrics;
import io.micrometer.core.instrument.MeterRegistry;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class PrometheusExportConfig {

    @Bean
	public JvmMetricsConfiguration jvmMetricsConfiguration(MeterRegistry meterRegistry) {		
		JvmHeapPressureMetrics jvmHeapMetrics = new JvmHeapPressureMetrics();
		JvmGcMetrics jvmGcmetrics = new JvmGcMetrics();
		try {
			new JvmMemoryMetrics().bindTo(meterRegistry);
			new JvmThreadMetrics().bindTo(meterRegistry);
			new JvmInfoMetrics().bindTo(meterRegistry);
			jvmHeapMetrics.bindTo(meterRegistry);
			new ClassLoaderMetrics().bindTo(meterRegistry);
			jvmGcmetrics.bindTo(meterRegistry);
			new ProcessorMetrics().bindTo(meterRegistry);
			return new JvmMetricsConfiguration(jvmHeapMetrics, jvmGcmetrics);     
		} catch (Exception e) {
			jvmHeapMetrics.close();
			jvmGcmetrics.close();
			throw e;
		}
		
	}
	
	public static class JvmMetricsConfiguration implements AutoCloseable {
		private final JvmHeapPressureMetrics heapMetrics;
		private final JvmGcMetrics gcMetrics;
		
		public JvmMetricsConfiguration(JvmHeapPressureMetrics heapMetrics, JvmGcMetrics gcMetrics) {
			this.heapMetrics = heapMetrics;
			this.gcMetrics = gcMetrics;
		}
		
		@Override
		public void close() {
			heapMetrics.close();
			gcMetrics.close();
		}
	}
    	
}
