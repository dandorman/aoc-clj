(ns aoc.y2026.d04-test
  (:require [aoc.util :as u]
            [aoc.y2026.d04 :refer [part-1 part-2]]
            [clojure.test :refer [are deftest]]))

(def example-1 (u/input 2026 4 "example1"))
(def example-2 (u/input 2026 4 "example2"))

(def input (u/input 2026 4))

(deftest part-1-test
  (are [input output] (= output (part-1 input))
                      example-1 16
                      input 8132))

(deftest part-2-test
  (are [input output] (= output (part-2 input))
                      example-2 16
                      input 1642))
