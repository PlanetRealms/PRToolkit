package gg.mylittleplanet.toolkit.date;

public enum CustomTimeUnit {
    SECONDS {
        @Override
        public long toTicks(long time) {
            return time * 20;
        }

        @Override
        public long fromMillis(long milliseconds) {
            return milliseconds / 1000;
        }
    },
    MINUTES {
        @Override
        public long toTicks(long time) {
            return time * 20 * 60;
        }

        @Override
        public long fromMillis(long milliseconds) {
            return milliseconds / (1000 * 60);
        }
    },
    HOURS {
        @Override
        public long toTicks(long time) {
            return time * 20 * 60 * 60;
        }

        @Override
        public long fromMillis(long milliseconds) {
            return milliseconds / (1000 * 60 * 60);
        }
    },
    TICKS {
        @Override
        public long toTicks(long time) {
            return time;
        }

        @Override
        public long fromMillis(long milliseconds) {
            return milliseconds / 50;
        }
    };

    public abstract long toTicks(long time);

    public abstract long fromMillis(long milliseconds);
}
