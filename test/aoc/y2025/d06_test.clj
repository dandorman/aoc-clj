(ns aoc.y2025.d06-test
  (:require [aoc.util :as u]
            [aoc.y2025.d06 :refer [part-1 part-2]]
            [clojure.test :refer [are deftest]]))

(def example-input (u/input 2025 6 "example"))

(def input (u/input 2025 6))

(deftest part-1-test
  (are [input output] (= output (part-1 input))
                      example-input 4277556
                      input 6100348226985))

(deftest part-2-test
  (are [input output] (= output (part-2 input))
                      example-input 3263827
                      input 12377473011151))
