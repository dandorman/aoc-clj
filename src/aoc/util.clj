(ns aoc.util
  (:require [clojure.java.io :as io]
            [clojure.string :as str]))

(defn input
  ([year day]
   (input year day "input"))
  ([year day name]
   (slurp (io/resource (format "%4d/%02d/%s" year day name)))))
