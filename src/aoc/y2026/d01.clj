(ns aoc.y2026.d01
  (:require [clojure.string :as str]
            [net.cgrand.xforms :as x]))

(defn parse-input [input]
  (->> input
       str/split-lines
       (map ^[String] Long/parseLong)))

(defn- builder [sort-fn]
  (fn [input]
    (->> input
         parse-input
         (into {} (x/by-key identity x/count))
         (into (sorted-map-by sort-fn) (x/by-key second first (x/into [])))
         vals
         (transduce
           (comp
             (mapcat identity)
             (take 3))
           *))))

(def part-1 (builder >))

(def part-2 (builder <))
