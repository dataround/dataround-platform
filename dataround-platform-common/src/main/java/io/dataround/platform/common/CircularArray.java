/*
 * Copyright (C) 2025 yuehan124@gmail.com
 *
 * This repository is licensed under the Dataround Open Source License
 */

package io.dataround.platform.common;

import java.util.Arrays;
import java.util.Iterator;
import java.util.List;

/**
 * Circular array class for efficient log storage with fixed size
 * 
 * @author yuehan124@gmail.com
 * @since 2025-09-18
 */
public class CircularArray<T> {
    private int idx = 0;
    private T[] array = null;

    @SuppressWarnings("unchecked")
    public CircularArray(int size) {
        array = (T[]) new Object[size];
    }

    public void add(T t) {
        if (idx > array.length - 1) {
            idx = 0;
        }
        array[idx++] = t;
    }

    public List<T> getAll() {
        return Arrays.stream(array).toList();
    }

    public Iterator<T> iterator() {
        return Arrays.stream(array).iterator();
    }

}
