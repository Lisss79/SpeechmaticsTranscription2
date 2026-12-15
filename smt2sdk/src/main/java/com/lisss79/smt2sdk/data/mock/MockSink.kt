package com.lisss79.smt2sdk.data.mock

import okio.Buffer
import okio.Sink
import okio.blackholeSink

class MockSink(val emptySink: Sink = blackholeSink(), val delay: Long = 100) : Sink by emptySink {
    override fun write(source: Buffer, byteCount: Long) {
        Thread.sleep(delay)
        emptySink.write(source, byteCount)
    }
}