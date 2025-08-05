import pika
import json
import random
import time
import math

credentials = pika.PlainCredentials('guest', 'guest')
connection = pika.BlockingConnection(
    pika.ConnectionParameters(
        host='localhost',
        port=5672,
        virtual_host='/',
        credentials=credentials
    )
)
channel = connection.channel()

channel.exchange_declare(
    exchange='vitals.topic.measurements',
    exchange_type='topic',
    durable=True
)

queues = {
    'ecg': 'topic.ecg',
    'pulse': 'topic.pulse',
    'spo': 'topic.spo',
    'temperature': 'topic.temperature'
}

for queue, routing_key in queues.items():
    channel.queue_declare(queue=routing_key, durable=True)
    channel.queue_bind(
        exchange='vitals.topic.measurements',
        queue=routing_key,
        routing_key=routing_key
    )

pulse_value = 80
spo_value = 98.0
temp_value = 36.5
beat_duration_ms = 1000

def generate_ecg_value(offset_ms):
    time_in_beat = offset_ms % beat_duration_ms
    base_line = 50.0
    value = base_line

    if beat_duration_ms * 0.05 < time_in_beat < beat_duration_ms * 0.11:
        phase = (time_in_beat - beat_duration_ms * 0.05) / (beat_duration_ms * 0.06)
        value += math.sin(phase * math.pi) * 5
    
    if beat_duration_ms * 0.20 < time_in_beat < beat_duration_ms * 0.28:
        phase = (time_in_beat - beat_duration_ms * 0.20) / (beat_duration_ms * 0.08)
        if phase < 0.25:
            value -= math.sin(phase * math.pi * 2) * 20
        elif phase < 0.5:
            value += math.sin((phase - 0.25) * math.pi * 2) * 100
        else:
            value -= math.sin((phase - 0.5) * math.pi * 2) * 30
    
    if beat_duration_ms * 0.35 < time_in_beat < beat_duration_ms * 0.45:
        phase = (time_in_beat - beat_duration_ms * 0.35) / (beat_duration_ms * 0.1)
        value += math.sin(phase * math.pi) * 8
    
    value += (random.random() - 0.5) * 1
    return max(0, min(100, value))

# Funktion zur sicheren Serialisierung von Floats
def safe_serialize(data):
    return json.dumps(data, default=lambda o: float(o) if isinstance(o, (int, float)) else o)

try:
    while True:
        cycle_start = time.time()
        start_time_ms = int(cycle_start * 1000)
        
        # Pulse mit Float-Konvertierung
        pulse_value = random.uniform(max(60, pulse_value - 1), min(120, pulse_value + 1))
        pulse_data = {
            "clientId": 1,
            "value": round(pulse_value, 0),
            "unixTime": start_time_ms
        }
        channel.basic_publish(
            exchange='vitals.topic.measurements',
            routing_key='topic.pulse',
            body=safe_serialize(pulse_data)
        )
        
        # SpO2 mit Float-Konvertierung
        spo_value = random.uniform(max(95.0, spo_value - 0.1), min(100.0, spo_value + 0.1))
        spo_data = {
            "clientId": 1,
            "value": round(spo_value, 1),
            "unixTime": start_time_ms
        }
        channel.basic_publish(
            exchange='vitals.topic.measurements',
            routing_key='topic.spo',
            body=safe_serialize(spo_data)
        )
        
        # Temperatur mit Float-Konvertierung
        temp_value = random.uniform(max(36.0, temp_value - 0.1), min(37.5, temp_value + 0.1))
        temp_data = {
            "clientId": 1,
            "value": round(temp_value, 1),
            "unixTime": start_time_ms
        }
        channel.basic_publish(
            exchange='vitals.topic.measurements',
            routing_key='topic.temperature',
            body=safe_serialize(temp_data)
        )
        
        # ECG-Werte mit expliziter Float-Konvertierung
        ecg_values = []
        for i in range(250):
            offset_ms = i * 4
            # Sicherstellen, dass Werte als Float behandelt werden
            ecg_value = generate_ecg_value(offset_ms)
            ecg_values.append(float(round(ecg_value, 3)))  # Explizite Float-Konvertierung
        
        ecg_data = {
            "clientId": 1,
            "ecgValues": ecg_values,
            "unixTime": start_time_ms
        }
        channel.basic_publish(
            exchange='vitals.topic.measurements',
            routing_key='topic.ecg',
            body=safe_serialize(ecg_data)  # Verwende safe_serialize
        )
        
        elapsed = time.time() - cycle_start
        if elapsed < 1.0:
            time.sleep(1.0 - elapsed)

except KeyboardInterrupt:
    print("\nStopping sender...")
    connection.close()