❌ A StackOverflowError thrown inside `clojure.lang.MultiFn.findAndCacheBestMethod` (between `readLock().lock()` and its `finally unlock()`) leaks a read hold on that multimethod's `ReentrantReadWriteLock` (`MultiFn.rw`). A read hold cannot be upgraded. So the next time that thread looks up a method for an uncached dispatch type, or triggers a cache reset, it parks forever on its own write lock: 0% CPU, no output.

For `print-method`, any later print of a new type hangs. One example is `ExceptionInfo.toString`, which prints its whole ex-data.

How to spot it: a thread dump shows `ReentrantReadWriteLock$WriteLock.lock` ← `MultiFn.findAndCacheBestMethod` ← `print-method`/`pr-on`. Earlier in the same JVM, there was a deep or recursive print that overflowed.

How to detect it: reflectively read `MultiFn.rw` and call `.getReadHoldCount`. A value > 0 when observed from ordinary code means a leak.

Mitigation, since it can't be fixed from user code: never print user values without `*print-length*`/`*print-level*`, catch Throwable around rendering, and skip printing when the current thread holds the leaked lock (`scry.capture/print-lock-poisoned?`). This is probabilistic: about 7 of 12 overflow reproductions hang.

(task 027)
