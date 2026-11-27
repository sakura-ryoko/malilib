package fi.dy.masa.malilib.util.data.tag.util;

public class SizeTracker
{
    public static final long DEFAULT_MAX_BYTES  = 4096L * 1024L * 1024L; // 4 GB
    public static final long FILE_MAX_BYTES     = 2048L * 1024L * 1024L; // 2 GB
    public static final long NETWORK_MAX_BYTES  =  128L * 1024L * 1024L; // 128 MB

    private final long maxBytes;
    private long currentBytes;

    public SizeTracker(long maxBytes)
    {
        long effectiveMax = (maxBytes <= 0) ? DEFAULT_MAX_BYTES : maxBytes;
        this.maxBytes = Math.min(effectiveMax, DEFAULT_MAX_BYTES);
    }

    public void increment(long numBytes) throws SizeTrackerException
    {
        this.currentBytes += numBytes;

        if (this.maxBytes > 0 && this.currentBytes > this.maxBytes)
        {
            throw new SizeTrackerException(this.maxBytes, this.currentBytes);
        }
    }
}
