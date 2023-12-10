(ns aoc.y2023.d04-test
  (:require [aoc.util :as u]
            [aoc.y2023.d04 :refer [part-1 part-2]]
            [clojure.test :refer [are deftest]]))

(def example-input (u/input 2023 4 "example"))

(def input (u/input 2023 4))

(deftest part-1-test
  (are [input output] (= output (part-1 input))
                      example-input 13
                      input 21558))

(deftest part-2-test
  (are [input output] (= output (part-2 input))
                      example-input 30
                      input 10425665))
