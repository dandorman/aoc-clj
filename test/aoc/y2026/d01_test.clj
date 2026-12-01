(ns aoc.y2026.d01-test
  (:require [aoc.util :as u]
            [aoc.y2026.d01 :refer [part-1 part-2]]
            [clojure.test :refer [are deftest]]))

(def example-input (u/input 2026 1 "example"))

(def input (u/input 2026 1))

(deftest part-1-test
  (are [input output] (= output (part-1 input))
                      example-input 186276
                      input 239018234))

(deftest part-2-test
  (are [input output] (= output (part-2 input))
                      example-input 193050
                      input 136246968))
