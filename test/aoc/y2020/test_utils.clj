(ns aoc.y2020.test-utils
  (:require [clojure.java.io :as io])
  (:import (java.io StringReader)))

(defn slurp-resource [s]
  (slurp (io/resource (str "2020/" s))))

(defn day [n]
  (str "day-" n ".txt"))

(defn day-resource [n]
  (io/resource (str "2020/" (day n))))

(defn slurp-day [n]
  (slurp (day-resource n)))

(defn resource-lines [filename]
  (-> (str "2020/" filename) io/resource io/reader line-seq))

(defn day-lines [n]
  (-> n day resource-lines))

(defn string-reader [string]
  (StringReader. string))
