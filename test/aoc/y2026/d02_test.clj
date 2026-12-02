(ns aoc.y2026.d02-test
  (:require [aoc.util :as u]
            [aoc.y2026.d02 :refer [part-1 part-2]]
            [clojure.test :refer [are deftest]]))

(def input (u/input 2026 2))

(deftest part-1-test
  (are [input output] (= output (part-1 input))
                      "obbvb" 16
                      "roygbv" 11
                      "vbgyor" 30
                      "vvvvvv" 35
                      input 3228))

(deftest part-2-test
  (are [input output] (= output (part-2 input))
                      "rybryb" 32
                      "vrvbvg" 33
                      "groovyyoyo" 55
                      "roygbvroygbvroygbv" 103
                      input 5443))
