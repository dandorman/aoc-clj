(ns aoc.y2026.d01
  (:require [clojure.string :as str]))

(defn parse-input [input]
  (->> input
       str/split-lines
       (map ^[String] Long/parseLong)))

(defn- builder [sort-fn]
  (fn [input]
    (->> input
         parse-input
         frequencies
         (reduce-kv (fn [m v k]
                      (update m k (fnil conj []) v))
                    (sorted-map-by sort-fn))
         vals
         (mapcat identity)
         (take 3)
         (reduce *))))

(def part-1 (builder >))

(def part-2 (builder <))
